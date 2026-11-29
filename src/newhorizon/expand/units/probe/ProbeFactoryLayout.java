package newhorizon.expand.units.probe;

import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import mindustry.core.World;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import newhorizon.expand.units.advanced.AncientAdvancedAttackFramework;
import newhorizon.expand.units.unitEntity.ProbeEntity;

import static mindustry.Vars.pathfinder;
import static mindustry.Vars.tilesize;
import static mindustry.Vars.world;

public final class ProbeFactoryLayout {
    private static final float RESOURCE_DISTANCE = 10f * tilesize;
    private static final int LOCAL_SEARCH_RINGS = 8;
    public static final float GAP = 48f;

    private ProbeFactoryLayout() {
    }

    public static boolean moving(ProbeEntity factory) {
        return factory.factory && factory.miningTargetTile != -1;
    }

    private static float assistantClearance(ProbeEntity assistant, ProbeEntity factory) {
        float spacing = assistant.productionAssistCount * (assistant.hitSize + tilesize);
        return Math.max(assistant.hitSize * 0.5f + tilesize * 2f,
                (spacing - factory.factoryRadius * 8f) / (Mathf.pi * 2f));
    }

    public static Vec2 assistantOrbitPosition(ProbeEntity assistant, ProbeEntity factory, float time, Vec2 result) {
        return assistantOrbitPosition(assistant, factory, time, result, null);
    }

    public static Vec2 assistantOrbitPosition(ProbeEntity assistant, ProbeEntity factory, float time, Vec2 result, Vec2 velocity) {
        float radius = factory.factoryRadius;
        float clearance = assistantClearance(assistant, factory);
        float segment = radius * 2f + Mathf.pi * clearance * 0.5f;
        float perimeter = segment * 4f;
        float speed = Math.min(1.2f, factory.type.speed * 0.4f);
        float distance = Mathf.mod(time * speed + factory.id() * 17f
                + perimeter * assistant.productionAssistIndex / Math.max(1, assistant.productionAssistCount), perimeter);
        int side = (int) (distance / segment);
        float offset = distance - side * segment;
        if (offset < radius * 2f) {
            result.set(radius + clearance, offset - radius);
            if (velocity != null) velocity.set(0f, speed);
        } else {
            float angle = (offset - radius * 2f) / clearance * Mathf.radDeg;
            result.trns(angle, clearance).add(radius, radius);
            if (velocity != null) velocity.trns(angle + 90f, speed);
        }
        if (velocity != null) velocity.rotate(side * 90f);
        result.rotate(side * 90f).add(factory.x + radius, factory.y + radius);
        int networkId = AncientAdvancedAttackFramework.networkId(factory);
        if (networkId > 0) {
            float x = result.x;
            float y = result.y;
            AncientAdvancedAttackFramework.clampPoint(networkId, x, y,
                    assistant.hitSize * 0.5f + tilesize, result);
            if (velocity != null && (result.x != x || result.y != y)) velocity.setZero();
        }
        return result;
    }

    public static boolean inAssistantOrbit(ProbeEntity assistant, ProbeEntity factory) {
        int networkId = AncientAdvancedAttackFramework.networkId(factory);
        if (networkId > 0 && !AncientAdvancedAttackFramework.containsPoint(networkId, assistant.x, assistant.y,
                assistant.hitSize * 0.5f + tilesize)) return false;
        float extent = factory.factoryRadius * 2f;
        float nearestX = Mathf.clamp(assistant.x, factory.x, factory.x + extent);
        float nearestY = Mathf.clamp(assistant.y, factory.y, factory.y + extent);
        float distance = assistant.dst2(nearestX, nearestY);
        float minimum = assistant.hitSize * 0.5f + tilesize * 0.5f;
        float maximum = assistantClearance(assistant, factory) + tilesize * 2f;
        return distance >= minimum * minimum && distance <= maximum * maximum;
    }

    public static boolean canStay(ProbeEntity factory, Seq<ProbeEntity> probes) {
        if (!canBuildAt(factory, factory.factoryRadius, factory.x, factory.y)) return false;
        for (ProbeEntity other : probes) {
            if (other == factory || !other.isValid() || !other.factory || other.id() > factory.id()) continue;
            Tile destination = moving(other) ? ProbeColonyManager.targetTile(other.miningTargetTile) : null;
            if (moving(other) && destination == null) continue;
            float anchorX = destination == null ? other.x : destination.worldx();
            float anchorY = destination == null ? other.y : destination.worldy();
            if (overlaps(factory.factoryRadius, factory.x, factory.y, other.factoryRadius, anchorX, anchorY)) return false;
        }
        return true;
    }

    public static boolean canPlace(ProbeEntity factory, float x, float y, Seq<ProbeEntity> probes) {
        return canPlace(factory, x, y, factory.factoryRadius, probes);
    }

    public static boolean canPlace(ProbeEntity factory, float x, float y, float radius, Seq<ProbeEntity> probes) {
        return canPlace(factory, factory.selectedProduction, x, y, radius, probes);
    }

    static boolean canPlace(ProbeEntity factory, UnitType type, float x, float y, float radius, Seq<ProbeEntity> probes) {
        if (!insideBounds(factory, radius, x, y)) return false;
        for (ProbeEntity other : probes) {
            if (other == factory || !other.isValid() || (!other.factory && !other.factoryCandidate)) continue;
            Tile destination = ProbeColonyManager.targetTile(other.miningTargetTile);
            if ((!other.factory || moving(other)) && destination == null) continue;
            float anchorX = destination == null ? other.x : destination.worldx();
            float anchorY = destination == null ? other.y : destination.worldy();
            if (overlaps(radius, x, y, other.factoryRadius, anchorX, anchorY)) return false;
        }
        if (type == null) return clearProductionArea(null, factory.team.id, x + radius, y + radius);
        return ProbeFactoryExitAI.hasExit(factory, type, radius, x, y,
                (exitX, exitY, margin) -> clearOfReservedFactories(factory, exitX, exitY, margin, probes));
    }

    private static boolean clearOfReservedFactories(ProbeEntity factory, float x, float y, float margin,
                                                    Seq<ProbeEntity> probes) {
        for (ProbeEntity other : probes) {
            if (other == factory || !other.isValid() || (!other.factory && !other.factoryCandidate)) continue;
            Tile destination = other.miningTarget();
            if ((!other.factory || moving(other)) && destination == null) continue;
            float anchorX = destination == null ? other.x : destination.worldx();
            float anchorY = destination == null ? other.y : destination.worldy();
            if (blocksExit(x, y, margin, other.factoryRadius, anchorX, anchorY)) return false;
        }
        return true;
    }

    static boolean canUnfoldAt(ProbeEntity factory, Tile tile, Seq<ProbeEntity> probes) {
        for (ProbeEntity other : probes) {
            if (other == factory || !other.isValid() || !moving(other) || ProbeFactoryParts.retracted(other)) continue;
            if (overlaps(factory.factoryRadius, tile.worldx(), tile.worldy(), other.factoryRadius, other.x, other.y)) return false;
        }
        return true;
    }

    public static Tile findAnchor(ProbeEntity factory, Tile resource, Seq<ProbeEntity> probes) {
        for (int ring = 0; ring < 2; ring++) {
            float distance = RESOURCE_DISTANCE + ring * tilesize * 2f;
            for (int attempt = 0; attempt < 16; attempt++) {
                float angle = attempt * 22.5f;
                float x = Mathf.round((resource.worldx() + Mathf.cosDeg(angle) * distance) / tilesize) * tilesize;
                float y = Mathf.round((resource.worldy() + Mathf.sinDeg(angle) * distance) / tilesize) * tilesize;
                Tile anchor = world.tileWorld(x, y);
                if (anchor == null || Mathf.dst(x, y, resource.worldx(), resource.worldy()) < RESOURCE_DISTANCE) continue;
                float nearX = Mathf.clamp(resource.worldx(), x, x + factory.factoryRadius * 2f);
                float nearY = Mathf.clamp(resource.worldy(), y, y + factory.factoryRadius * 2f);
                if (Mathf.dst(nearX, nearY, resource.worldx(), resource.worldy()) < tilesize * 3f) continue;
                if (canPlace(factory, x, y, probes)) return anchor;
            }
        }
        return null;
    }

    static Tile findNearbyAnchor(ProbeEntity factory, Seq<ProbeEntity> probes) {
        Tile origin = factory.tileOn();
        if (origin == null) return null;
        int stride = Mathf.ceil((factory.factoryRadius + GAP / 2f) / tilesize);
        for (int ring = 0; ring <= LOCAL_SEARCH_RINGS; ring++) {
            Tile nearest = null;
            int nearestDistance = Integer.MAX_VALUE;
            for (int dx = -ring; dx <= ring; dx++) {
                for (int dy = -ring; dy <= ring; dy++) {
                    if (Math.max(Math.abs(dx), Math.abs(dy)) != ring) continue;
                    int distance = dx * dx + dy * dy;
                    if (distance >= nearestDistance) continue;
                    Tile tile = world.tile(origin.x + dx * stride, origin.y + dy * stride);
                    if (tile != null && canPlace(factory, tile.worldx(), tile.worldy(), probes)) {
                        nearest = tile;
                        nearestDistance = distance;
                    }
                }
            }
            if (nearest != null) return nearest;
        }
        return null;
    }

    static boolean canBuildAt(ProbeEntity factory, float radius, float x, float y) {
        return insideBounds(factory, radius, x, y)
                && clearProductionArea(factory.selectedProduction, factory.team.id, x + radius, y + radius);
    }

    static boolean clearProductionArea(UnitType type, int teamId, float x, float y) {
        float halfSize = type == null ? 0f : type.hitSize * 0.5f;
        int minX = World.toTile(x - halfSize), maxX = World.toTile(x + halfSize);
        int minY = World.toTile(y - halfSize), maxY = World.toTile(y + halfSize);
        for (int tx = minX; tx <= maxX; tx++) {
            for (int ty = minY; ty <= maxY; ty++) {
                Tile tile = world.tile(tx, ty);
                if (tile == null || tile.solid() || tile.overlay().solid) return false;
            }
        }
        return type == null || type.flying
                || type.pathCost.getCost(teamId, pathfinder.get(World.toTile(x), World.toTile(y))) != -1;
    }

    private static boolean insideBounds(ProbeEntity factory, float radius, float x, float y) {
        return insideWorld(radius, x, y) && insideNetwork(factory, radius, x, y);
    }

    private static boolean insideWorld(float radius, float x, float y) {
        float extent = radius * 2f;
        return x >= tilesize && y >= tilesize
                && x + extent <= world.unitWidth() - tilesize
                && y + extent <= world.unitHeight() - tilesize;
    }

    private static boolean insideNetwork(ProbeEntity factory, float radius, float x, float y) {
        int networkId = AncientAdvancedAttackFramework.networkId(factory);
        if (networkId <= 0) return true;
        float extent = radius * 2f;
        float margin = GAP + tilesize * 8f + factory.hitSize * 0.5f;
        return AncientAdvancedAttackFramework.containsPoint(networkId, x, y, margin)
                && AncientAdvancedAttackFramework.containsPoint(networkId, x + extent, y, margin)
                && AncientAdvancedAttackFramework.containsPoint(networkId, x, y + extent, margin)
                && AncientAdvancedAttackFramework.containsPoint(networkId, x + extent, y + extent, margin);
    }

    static boolean overlaps(float radius, float x, float y, float otherRadius, float otherX, float otherY) {
        float extent = radius * 2f;
        float otherExtent = otherRadius * 2f;
        return x < otherX + otherExtent + GAP && x + extent + GAP > otherX
                && y < otherY + otherExtent + GAP && y + extent + GAP > otherY;
    }

    static boolean blocksExit(float x, float y, float margin, float radius, float anchorX, float anchorY) {
        float extent = radius * 2f;
        return x >= anchorX - margin && x <= anchorX + extent + margin
                && y >= anchorY - margin && y <= anchorY + extent + margin;
    }
}
