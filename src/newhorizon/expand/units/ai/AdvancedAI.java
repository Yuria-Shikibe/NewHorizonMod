package newhorizon.expand.units.ai;

import arc.math.Mathf;
import arc.math.geom.Position;
import arc.math.geom.Vec2;
import mindustry.Vars;
import mindustry.ai.UnitCommand;
import mindustry.ai.types.CommandAI;
import mindustry.entities.Units;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import mindustry.world.Tile;
import mindustry.world.meta.BlockFlag;
import newhorizon.expand.units.advanced.AdvancedAIMode;
import newhorizon.expand.units.advanced.AncientAdvancedAttackFramework;
import newhorizon.expand.units.advanced.SynapticNetworkState;
import newhorizon.expand.units.probe.ProbeColonyManager;
import newhorizon.expand.units.unitEntity.SynapticClusterEntity;

public class AdvancedAI extends CommandAI {
    private static final float RETREAT_HEALTH = 0.5f;
    private static final float RETURN_HEALTH = 0.75f;
    private static final float MOVEMENT_MARGIN = 24f;
    private static final float DEFENSE_SEARCH_RADIUS = AncientAdvancedAttackFramework.NODE_OPERATION_RADIUS_TILES * Vars.tilesize;
    private static final float DEFENSE_RETARGET_INTERVAL = 45f;
    private final Vec2 anchorPosition = new Vec2();
    private final Vec2 destination = new Vec2();

    public AdvancedAI() {
        command = UnitCommand.moveCommand;
    }

    @Override
    public boolean hasCommand() {
        return true;
    }

    @Override
    public boolean isLogicControllable() {
        return unit != null && unit.type.logicControllable;
    }

    public boolean hasManualOrder() {
        return targetPos != null || attackTarget != null || !commandQueue.isEmpty() || command != UnitCommand.moveCommand;
    }

    @Override
    public void updateUnit() {
        if (hasManualOrder()) {
            AncientAdvancedAttackFramework.onManualCommand(unit);
            super.updateUnit();
        } else {
            defaultBehavior();
        }
    }

    @Override
    public boolean retarget() {
        return activeDefenseAttack() == null && activeLossAttack() == null
                ? super.retarget() : timer.get(timerTarget, DEFENSE_RETARGET_INTERVAL);
    }

    @Override
    public Teamc findMainTarget(float x, float y, float range, boolean air, boolean ground) {
        SynapticNetworkState.NodeLoss loss = activeLossAttack();
        if (loss != null) return nearestLossThreat(loss.x, loss.y, air, ground);
        SynapticClusterEntity defense = activeDefenseAttack();
        return defense == null ? super.findMainTarget(x, y, range, air, ground)
                : nearestDefenseThreat(defense, x, y, Float.POSITIVE_INFINITY, air, ground);
    }

    @Override
    public Teamc findTarget(float x, float y, float range, boolean air, boolean ground) {
        if (hasManualOrder()) return super.findTarget(x, y, range, air, ground);
        SynapticNetworkState.CombatGroup group = AncientAdvancedAttackFramework.group(unit);
        if (group == null) return null;
        SynapticNetworkState.NodeLoss loss = AncientAdvancedAttackFramework.lossTarget(group);
        if (loss != null) {
            SynapticNetworkState.UnitBinding binding = AncientAdvancedAttackFramework.binding(unit);
            return binding != null && binding.defenseAttackNodeId == loss.id
                    ? nearestLossThreat(loss.x, loss.y, air, ground) : null;
        }
        SynapticClusterEntity defense = AncientAdvancedAttackFramework.defenseNode(group);
        if (defense != null) {
            SynapticNetworkState.UnitBinding binding = AncientAdvancedAttackFramework.binding(unit);
            return binding != null && binding.defenseAttackNodeId == defense.id() && !binding.retreating
                    ? nearestDefenseThreat(defense, x, y, range, air, ground) : null;
        }
        if (group.status != SynapticNetworkState.GROUP_ACTIVE) return null;
        AdvancedAIMode mode = AdvancedAIMode.byId(group.aiMode);
        if (mode == AdvancedAIMode.CORE_ASSAULT) return ground ? assaultTarget(group) : null;
        if (group.patrolSlot) {
            return Units.closestTarget(unit.team, x, y, range,
                    target -> validTarget(target) && target.checkTarget(air, ground) && insideNetwork(group, target),
                    target -> ground && validBuilding(target) && insideNetwork(group, target));
        }
        Building objective = assaultTarget(group);
        if (ground && objective != null && objective.within(x, y, range)) return objective;
        return super.findTarget(x, y, range, air, ground);
    }

    @Override
    public void defaultBehavior() {
        if (hasManualOrder()) {
            super.defaultBehavior();
            return;
        }
        SynapticNetworkState.UnitBinding binding = AncientAdvancedAttackFramework.binding(unit);
        SynapticNetworkState.CombatGroup group = AncientAdvancedAttackFramework.group(unit);
        if (group == null || binding == null) {
            if (binding != null) binding.defenseAttackNodeId = -1;
            holdPosition();
            return;
        }

        SynapticNetworkState.NodeLoss loss = AncientAdvancedAttackFramework.lossTarget(group);
        if (loss != null) {
            updateLossAttack(loss);
            return;
        }
        if (group.status == SynapticNetworkState.GROUP_WAITING) {
            binding.defenseAttackNodeId = -1;
            holdPosition();
            return;
        }

        SynapticClusterEntity defense = AncientAdvancedAttackFramework.defenseNode(group);
        if (defense == null && binding.defenseAttackNodeId >= 0) {
            binding.defenseAttackNodeId = -1;
            clearTarget();
        }
        if (group.status == SynapticNetworkState.GROUP_RETURNING
                || (group.status == SynapticNetworkState.GROUP_READY && defense == null)) {
            moveToAnchor(group, null);
            return;
        }

        AdvancedAIMode mode = AdvancedAIMode.byId(group.aiMode);
        if (mode == AdvancedAIMode.RANGED_DEFENSE) {
            updateRetreatState(binding);
            if (binding.retreating) {
                binding.defenseAttackNodeId = -1;
                clearTarget();
                Unit core = AncientAdvancedAttackFramework.coreNode(group.networkId);
                moveToDestination(core == null ? anchor(group, defense) : destination.set(core), 48f);
                return;
            }
        }

        if (defense != null) {
            updateDefenseAttack(group, binding, defense);
            return;
        }

        Building objective = group.patrolSlot ? null : assaultTarget(group);
        updateVisuals();
        updateTargeting();
        Teamc enemy = mode == AdvancedAIMode.CORE_ASSAULT ? objective : target == null ? objective : target;
        if (enemy != null && (!group.patrolSlot || insideNetwork(group, enemy))) {
            engage(enemy, mode == AdvancedAIMode.RANGED_DEFENSE, group.patrolSlot ? group : null);
        } else {
            moveToDestination(anchor(group, null), 48f);
        }
    }

    private void updateDefenseAttack(SynapticNetworkState.CombatGroup group, SynapticNetworkState.UnitBinding binding,
                                     SynapticClusterEntity defense) {
        if (binding.defenseAttackNodeId != defense.id()) {
            binding.defenseAttackNodeId = -1;
            if (!unit.within(defense, AncientAdvancedAttackFramework.DEFENSE_RALLY_RADIUS)) {
                moveToAnchor(group, defense);
                return;
            }
            binding.defenseAttackNodeId = defense.id();
            clearTarget();
            timer.reset(timerTarget, DEFENSE_RETARGET_INTERVAL);
        }
        if (target != null && !validDefenseThreat(defense, target, unit.type.targetAir, unit.type.targetGround)) {
            target = null;
            timer.reset(timerTarget, DEFENSE_RETARGET_INTERVAL);
        }

        updateVisuals();
        updateTargeting();
        if (target == null) moveToDestination(anchor(group, defense), 48f);
        else engage(target, false, null);
    }

    private void updateLossAttack(SynapticNetworkState.NodeLoss loss) {
        SynapticNetworkState.UnitBinding binding = AncientAdvancedAttackFramework.binding(unit);
        if (binding == null) return;
        if (!unit.within(loss.x, loss.y, AncientAdvancedAttackFramework.DEFENSE_RALLY_RADIUS)) {
            binding.defenseAttackNodeId = -1;
            clearTarget();
            moveToDestination(anchorPosition.set(loss.x, loss.y), 48f);
            return;
        }
        if (binding.defenseAttackNodeId != loss.id) {
            binding.defenseAttackNodeId = loss.id;
            clearTarget();
            timer.reset(timerTarget, DEFENSE_RETARGET_INTERVAL);
        }
        if (target != null && !validLossThreat(target, unit.type.targetAir, unit.type.targetGround)) target = null;
        updateVisuals();
        updateTargeting();
        if (target == null) moveToDestination(anchorPosition.set(loss.x, loss.y), 48f);
        else engage(target, false, null);
    }

    private SynapticNetworkState.NodeLoss activeLossAttack() {
        if (unit == null || hasManualOrder()) return null;
        SynapticNetworkState.UnitBinding binding = AncientAdvancedAttackFramework.binding(unit);
        if (binding == null || binding.defenseAttackNodeId < 0 || binding.retreating) return null;
        SynapticNetworkState.CombatGroup group = AncientAdvancedAttackFramework.group(unit);
        SynapticNetworkState.NodeLoss loss = AncientAdvancedAttackFramework.lossTarget(group);
        return loss != null && loss.id == binding.defenseAttackNodeId ? loss : null;
    }

    private Teamc nearestLossThreat(float x, float y, boolean air, boolean ground) {
        ClosestThreat nearest = new ClosestThreat(x, y, DEFENSE_SEARCH_RADIUS);
        Units.nearbyEnemies(unit.team, x, y, DEFENSE_SEARCH_RADIUS, enemy -> {
            if (validLossThreat(enemy, air, ground)) nearest.consider(enemy);
        });
        if (ground) {
            Vars.indexer.allBuildings(x, y, DEFENSE_SEARCH_RADIUS, building -> {
                if (validLossThreat(building, air, true)) nearest.consider(building);
            });
        }
        return nearest.target;
    }

    private boolean validLossThreat(Teamc enemy, boolean air, boolean ground) {
        if (enemy == null || enemy.team() == unit.team || enemy.team() == Team.derelict) return false;
        if (enemy instanceof Unit other) {
            return validTarget(other) && other.checkTarget(air, ground) && other.targetable(unit.team)
                    && !other.inFogTo(unit.team);
        }
        return ground && enemy instanceof Building building && validBuilding(building) && building.block.targetable
                && building.block.flags.contains(BlockFlag.turret) && !building.inFogTo(unit.team);
    }

    private SynapticClusterEntity activeDefenseAttack() {
        if (unit == null || hasManualOrder()) return null;
        SynapticNetworkState.UnitBinding binding = AncientAdvancedAttackFramework.binding(unit);
        if (binding == null || binding.defenseAttackNodeId < 0 || binding.retreating) return null;
        SynapticNetworkState.CombatGroup group = AncientAdvancedAttackFramework.group(unit);
        SynapticClusterEntity defense = group == null ? null : AncientAdvancedAttackFramework.defenseNode(group);
        return defense != null && defense.id() == binding.defenseAttackNodeId ? defense : null;
    }

    private Teamc nearestDefenseThreat(SynapticClusterEntity defense, float x, float y, float range,
                                       boolean air, boolean ground) {
        boolean aroundNode = range > DEFENSE_SEARCH_RADIUS;
        float searchX = aroundNode ? defense.x : x;
        float searchY = aroundNode ? defense.y : y;
        float searchRange = Math.min(range, DEFENSE_SEARCH_RADIUS);
        ClosestThreat nearest = new ClosestThreat(x, y, range);
        Units.nearbyEnemies(unit.team, searchX, searchY, searchRange, enemy -> {
            if (validDefenseThreat(defense, enemy, air, ground)) nearest.consider(enemy);
        });
        if (ground) {
            Vars.indexer.allBuildings(searchX, searchY, searchRange, building -> {
                if (validDefenseThreat(defense, building, air, true)) nearest.consider(building);
            });
        }
        return nearest.target;
    }

    private boolean validDefenseThreat(SynapticClusterEntity defense, Teamc enemy, boolean air, boolean ground) {
        if (enemy.team() == Team.derelict || !defense.within(enemy, DEFENSE_SEARCH_RADIUS)) return false;
        if (enemy instanceof Unit other) {
            return validTarget(other) && other.checkTarget(air, ground) && other.targetable(unit.team) && !other.inFogTo(unit.team);
        }
        return ground && enemy instanceof Building building && validBuilding(building) && building.block.targetable
                && building.block.flags.contains(BlockFlag.turret) && !building.inFogTo(unit.team);
    }

    private void engage(Teamc enemy, boolean keepRange, SynapticNetworkState.CombatGroup patrol) {
        float gap = Math.min(MOVEMENT_MARGIN, unit.range() * 0.15f);
        float range = Math.max(0f, unit.range() - gap);
        if (unit.within(enemy, range) && !keepRange) {
            unit.vel.setZero();
        } else {
            destination.set(unit).sub(enemy).setLength(range).add(enemy);
            if (patrol != null) clampToNetwork(patrol);
            moveToDestination(destination, Math.min(10f, Math.max(3f, gap * 0.5f)));
        }
        if (unit.within(enemy, unit.range())) unit.lookAt(enemy);
    }

    private void holdPosition() {
        unit.vel.setZero();
        clearTarget();
    }

    private void clearTarget() {
        target = attackTarget = null;
        clearCommands();
        stopShooting();
        unit.isShooting = false;
    }

    private void moveToAnchor(SynapticNetworkState.CombatGroup group, SynapticClusterEntity defense) {
        clearTarget();
        moveToDestination(anchor(group, defense), 48f);
    }

    private void moveToDestination(Vec2 point, float arrival) {
        if (unit.within(point, arrival)) {
            unit.vel.setZero();
        } else if (unit.isFlying()) {
            moveTo(point, arrival * 0.5f, 24f);
        } else {
            var path = Vars.controlPath.getPathPosition(unit, point);
            if (path.move) {
                moveTo(path.dest, 0f, 32f, false, null, path.dest.within(point, arrival));
                faceMovement();
            } else {
                unit.vel.setZero();
            }
        }
    }

    private void clampToNetwork(SynapticNetworkState.CombatGroup group) {
        AncientAdvancedAttackFramework.clampPoint(group.networkId, destination.x, destination.y,
                unit.hitSize * 0.5f + Vars.tilesize, destination);
    }

    private boolean insideNetwork(SynapticNetworkState.CombatGroup group, Position point) {
        return AncientAdvancedAttackFramework.containsPoint(group.networkId, point.getX(), point.getY(), 0f);
    }

    private void updateRetreatState(SynapticNetworkState.UnitBinding binding) {
        if (!binding.retreating && unit.healthf() < RETREAT_HEALTH) binding.retreating = true;
        if (binding.retreating && unit.healthf() >= RETURN_HEALTH) binding.retreating = false;
    }

    private Building assaultTarget(SynapticNetworkState.CombatGroup group) {
        Tile tile = ProbeColonyManager.targetTile(group.targetTile);
        Building building = tile == null ? null : tile.build;
        return validBuilding(building) ? building : null;
    }

    private boolean validTarget(Unit target) {
        return target != null && target.isValid() && target.team != unit.team && unit.canTarget(target);
    }

    private boolean validBuilding(Building target) {
        return target != null && target.isValid() && target.team != unit.team && unit.canTarget(target);
    }

    private Vec2 anchor(SynapticNetworkState.CombatGroup group, SynapticClusterEntity defense) {
        return defense == null ? anchorPosition.set(group.anchorX, group.anchorY) : anchorPosition.set(defense);
    }

    private static final class ClosestThreat {
        final float x, y;
        float distance;
        Teamc target;

        private ClosestThreat(float x, float y, float range) {
            this.x = x;
            this.y = y;
            distance = range * range;
        }

        private void consider(Teamc candidate) {
            float candidateDistance = candidate.dst2(x, y);
            if (candidateDistance < distance) {
                target = candidate;
                distance = candidateDistance;
            }
        }
    }
}
