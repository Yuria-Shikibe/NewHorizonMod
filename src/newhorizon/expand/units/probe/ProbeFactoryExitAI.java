package newhorizon.expand.units.probe;

import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import mindustry.ai.UnitCommand;
import mindustry.ai.types.CommandAI;
import mindustry.gen.Groups;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import newhorizon.expand.units.advanced.AncientAdvancedAttackFramework;
import newhorizon.expand.units.unitEntity.ProbeEntity;

import static mindustry.Vars.tilesize;
import static mindustry.Vars.world;

public final class ProbeFactoryExitAI extends CommandAI {
    private static final float[] exitClearances = {8f * tilesize, 2f * tilesize};
    private static final Vec2 exitPosition = new Vec2();
    private final int factoryId;
    private float anchorX;
    private float anchorY;
    private float extent;
    private int exitAttempt;
    private float nextRetry;

    public ProbeFactoryExitAI(ProbeEntity factory) {
        factoryId = factory.id();
        anchorX = factory.x;
        anchorY = factory.y;
        extent = factory.factoryRadius * 2f;
        command = UnitCommand.moveCommand;
    }

    @Override
    public boolean hasCommand() {
        return true;
    }

    @Override
    public Teamc findTarget(float x, float y, float range, boolean air, boolean ground) {
        return null;
    }

    @Override
    public void removed(Unit unit) {
        super.removed(unit);
        AncientAdvancedAttackFramework.onFactoryExitLost(unit);
    }

    @Override
    public void updateUnit() {
        Unit owner = Groups.unit.getByID(factoryId);
        if (!(owner instanceof ProbeEntity factory) || !factory.isValid() || !factory.factory || factory.team != unit.team) {
            ProbeColonyManager.finishFactoryExit(unit, factoryId);
            return;
        }
        if (!ProbeFactoryLayout.moving(factory)
                && (anchorX != factory.x || anchorY != factory.y || extent != factory.factoryRadius * 2f)) {
            anchorX = factory.x;
            anchorY = factory.y;
            extent = factory.factoryRadius * 2f;
            clearCommands();
            nextRetry = 0f;
        }
        float margin = unit.hitSize / 2f + tilesize;
        if ((unit.x < anchorX - margin || unit.x > anchorX + extent + margin
                || unit.y < anchorY - margin || unit.y > anchorY + extent + margin)
                && ProbeColonyManager.canExitAt(unit, unit.x, unit.y, factoryId)) {
            ProbeColonyManager.finishFactoryExit(unit, factoryId);
            return;
        }
        command = UnitCommand.moveCommand;
        if (targetPos != null && !ProbeColonyManager.canExitAt(unit, targetPos.x, targetPos.y, factoryId)) {
            clearCommands();
            nextRetry = 0f;
        }
        if (targetPos == null && Time.time >= nextRetry) {
            chooseExit();
            nextRetry = Time.time + 120f;
        }
        if (targetPos != null) super.updateUnit();
        else unit.vel.setZero();
    }

    private void chooseExit() {
        if (findExit(unit.type, unit.team.id, anchorX, anchorY, extent, unit.id() + exitAttempt++,
                (x, y, margin) -> ProbeColonyManager.canExitAt(unit, x, y, factoryId))) {
            commandPosition(exitPosition);
        }
    }

    static boolean hasExit(ProbeEntity factory, UnitType type) {
        return findExit(type, factory.team.id, factory.x, factory.y, factory.factoryRadius * 2f, 0,
                (x, y, margin) -> ProbeColonyManager.canExitAt(type, x, y, factory.id()));
    }

    static boolean hasExit(ProbeEntity factory, float radius, float x, float y, ExitClearance clearance) {
        int networkId = AncientAdvancedAttackFramework.networkId(factory);
        return findExit(factory.selectedProduction, factory.team.id, x, y, radius * 2f, 0,
                (exitX, exitY, margin) -> (networkId == 0
                        || AncientAdvancedAttackFramework.containsPoint(networkId, exitX, exitY, margin))
                        && clearance.clear(exitX, exitY, margin));
    }

    private static boolean findExit(UnitType type, int teamId, float x, float y, float extent, int offset,
                                    ExitClearance clearanceCheck) {
        float margin = type.hitSize / 2f + tilesize;
        float centerX = x + extent / 2f;
        float centerY = y + extent / 2f;
        Tile center = world.tileWorld(centerX, centerY);
        if (!canPass(type, teamId, center)) return false;
        for (float clearance : exitClearances) {
            for (int attempt = 0; attempt < 8; attempt++) {
                float angle = ((offset + attempt) & 7) * 45f;
                float directionX = Mathf.cosDeg(angle);
                float directionY = Mathf.sinDeg(angle);
                float distance = (extent / 2f + margin + clearance) / Math.max(Math.abs(directionX), Math.abs(directionY));
                float targetX = centerX + directionX * distance;
                float targetY = centerY + directionY * distance;
                if (targetX < margin || targetY < margin || targetX > world.unitWidth() - margin || targetY > world.unitHeight() - margin) continue;
                if (!canPass(type, teamId, world.tileWorld(targetX, targetY))
                        || !clearanceCheck.clear(targetX, targetY, margin)) continue;
                exitPosition.set(targetX, targetY);
                return true;
            }
        }
        return false;
    }

    private static boolean canPass(UnitType type, int teamId, Tile tile) {
        return tile != null && (type.flying || type.pathCost.getCost(teamId, mindustry.Vars.pathfinder.get(tile.x, tile.y)) != -1);
    }

    interface ExitClearance {
        boolean clear(float x, float y, float margin);
    }
}
