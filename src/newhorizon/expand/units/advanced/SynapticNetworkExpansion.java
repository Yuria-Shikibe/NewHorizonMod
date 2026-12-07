package newhorizon.expand.units.advanced;

import arc.math.Mathf;
import arc.struct.IntMap;
import arc.struct.IntSeq;
import arc.struct.IntSet;
import arc.struct.LongMap;
import arc.struct.Seq;
import mindustry.core.World;
import mindustry.gen.Groups;
import mindustry.gen.Unit;
import mindustry.world.Tile;
import newhorizon.content.units.AncientUnitTypes;
import newhorizon.expand.units.advanced.SynapticNetworkState.Network;
import newhorizon.expand.units.advanced.SynapticNetworkState.NodeLoss;
import newhorizon.expand.units.unitEntity.SynapticClusterEntity;

import java.util.BitSet;

import static mindustry.Vars.tilesize;
import static mindustry.Vars.world;
import static newhorizon.expand.units.advanced.AncientAdvancedAttackFramework.NODE_SPACING_TILES;

final class SynapticNetworkExpansion {
    private static final float coverageGoal = 0.8f;
    private static final float minSeparatedLandFraction = 0.05f;
    private static final int minSeparatedTiles = NODE_SPACING_TILES * NODE_SPACING_TILES;
    private static final int impassable = 0, mountain = -1, open = -2;
    private static final float spacing = NODE_SPACING_TILES * tilesize;
    private static final float rowStep = spacing * Mathf.sqrt3 / 2f;
    private static Terrain terrain;

    private SynapticNetworkExpansion() {
    }

    static void clear() {
        terrain = null;
    }

    static void terrainChanged(Tile tile) {
        if (terrain == null || tile == null || terrain.type(tile.x, tile.y) == terrainType(tile)) return;
        clear();
        for (Network network : AncientAdvancedAttackFramework.state().networks.values()) network.coverage = null;
    }

    static boolean openSite(float x, float y, float margin) {
        Tile tile = world.tileWorld(x, y);
        return AncientAdvancedAttackFramework.insideWorld(x, y, margin) && terrainType(tile) == open && !tile.solid();
    }

    static Tile nearbyCoreSite(float x, float y, float margin, SynapticNodeIndex index) {
        float bestDistance = spacing * spacing;
        Tile best = null;
        int tileX = World.toTile(x), tileY = World.toTile(y);
        for (int dy = -NODE_SPACING_TILES; dy <= NODE_SPACING_TILES; dy++) {
            for (int dx = -NODE_SPACING_TILES; dx <= NODE_SPACING_TILES; dx++) {
                Tile tile = world.tile(tileX + dx, tileY + dy);
                if (tile == null) continue;
                float distance = Mathf.dst2(x, y, tile.worldx(), tile.worldy());
                if (distance >= bestDistance || !openSite(tile.worldx(), tile.worldy(), margin)
                        || !index.canPlace(tile.worldx(), tile.worldy())) continue;
                bestDistance = distance;
                best = tile;
            }
        }
        return best;
    }

    static boolean reachable(Network network, SynapticClusterEntity core, float x, float y) {
        Coverage area = coverage(network, core);
        return area.occupiedRegions.get(area.terrain.regionAt(x, y));
    }

    static Slot findSlot(Network network, SynapticClusterEntity core, float x, float y,
                         boolean growing, SynapticNodeIndex index) {
        Coverage area = coverage(network, core);
        if (area.occupiedRegions.isEmpty() || (growing && area.coveredTiles >= area.targetTiles
                && network.nodeLosses.isEmpty() && network.recoveryTargetNodeCount <= network.nodeIds.size)) return null;

        boolean recovering = growing && (!network.nodeLosses.isEmpty()
                || network.recoveryTargetNodeCount > network.nodeIds.size);
        Search search = new Search(network, core, area, index, x, y, growing,
                recovering ? preferredLoss(network, core) : null, recovering);
        for (SynapticClusterEntity node : area.connectedNodes) {
            for (int[] offset : SynapticNodeIndex.NEIGHBORS) {
                int q = node.gridQ + offset[0], r = node.gridR + offset[1];
                search.consider(q, r, node, -1);
            }
        }
        if (search.best != null) return search.best;

        for (SynapticClusterEntity node : area.connectedNodes) {
            for (int i = 0; i < SynapticNodeIndex.PASSAGE_NEIGHBORS.length; i++) {
                int[] offset = SynapticNodeIndex.PASSAGE_NEIGHBORS[i];
                search.consider(node.gridQ + offset[0], node.gridR + offset[1], node, i);
            }
        }
        if (search.best != null || !growing) return search.best;
        if (area.occupiedRegions.cardinality() == area.eligibleRegions.cardinality()) return null;

        // Scan other land only after the local front has stopped growing.
        int firstRow = Mathf.ceil((search.margin - core.y) / rowStep);
        int lastRow = Mathf.floor((world.unitHeight() - search.margin - core.y) / rowStep);
        for (int r = firstRow; r <= lastRow; r++) {
            float rowX = core.x + r * spacing * 0.5f;
            int firstCol = Mathf.ceil((search.margin - rowX) / spacing);
            int lastCol = Mathf.floor((world.unitWidth() - search.margin - rowX) / spacing);
            for (int q = firstCol; q <= lastCol; q++) {
                search.considerBridge(q, r);
            }
        }
        return search.best;
    }

    private static NodeLoss preferredLoss(Network network, SynapticClusterEntity core) {
        if (network.nodeLosses.isEmpty()) return null;
        int[] lossesByFront = new int[SynapticNodeIndex.NEIGHBORS.length];
        for (NodeLoss loss : network.nodeLosses.values()) lossesByFront[loss.frontId]++;
        int preferredFront = -1;
        for (int front = 0; front < lossesByFront.length; front++) {
            if (preferredFront < 0 || lossesByFront[front] > lossesByFront[preferredFront]) preferredFront = front;
        }

        NodeLoss selected = null;
        float farthest = Float.NEGATIVE_INFINITY;
        for (NodeLoss loss : network.nodeLosses.values()) {
            if (loss.frontId != preferredFront) continue;
            float distance = Mathf.dst2(core.x, core.y, loss.x, loss.y);
            if (distance > farthest || distance == farthest && (selected == null || loss.id < selected.id)) {
                selected = loss;
                farthest = distance;
            }
        }
        return selected;
    }

    static int frontId(int q, int r) {
        float x = q + r * 0.5f;
        float y = r * Mathf.sqrt3 * 0.5f;
        int selected = 0;
        float best = Float.NEGATIVE_INFINITY;
        for (int i = 0; i < SynapticNodeIndex.NEIGHBORS.length; i++) {
            int[] direction = SynapticNodeIndex.NEIGHBORS[i];
            float dx = direction[0] + direction[1] * 0.5f;
            float dy = direction[1] * Mathf.sqrt3 * 0.5f;
            float dot = x * dx + y * dy;
            if (dot > best) {
                selected = i;
                best = dot;
            }
        }
        return selected;
    }

    private static Coverage coverage(Network network, SynapticClusterEntity core) {
        if (network.coverage != null) return network.coverage;
        Coverage area = new Coverage(mapTerrain());
        IntMap<Seq<SynapticClusterEntity>> bridges = new IntMap<>();
        network.nodeIds.each(id -> {
            SynapticClusterEntity node = liveNode(network, id);
            if (node == null || node.bridgeSourceId < 0) return;
            SynapticClusterEntity source = node.bridgeSource();
            if (source == null || !validBridge(source, node)) return;
            bridges.get(source.id(), Seq::new).add(node);
            bridges.get(id, Seq::new).add(source);
        });

        // A detached part of an old network can rejoin when new growth reaches it.
        IntSet connected = new IntSet();
        connected.add(core.id());
        area.connectedNodes.add(core);
        for (int cursor = 0; cursor < area.connectedNodes.size; cursor++) {
            SynapticClusterEntity node = area.connectedNodes.get(cursor);
            area.add(node.x, node.y);
            for (int i = 0; i < SynapticNodeIndex.NEIGHBORS.length; i++) {
                int[] neighbor = SynapticNodeIndex.NEIGHBORS[i], passage = SynapticNodeIndex.PASSAGE_NEIGHBORS[i];
                connectNeighbor(area, network, core, node, connected, neighbor, -1);
                connectNeighbor(area, network, core, node, connected, passage, i);
            }
            Seq<SynapticClusterEntity> linked = bridges.get(node.id());
            if (linked != null) {
                for (SynapticClusterEntity neighbor : linked) {
                    if (connected.add(neighbor.id())) area.connectedNodes.add(neighbor);
                }
            }
        }
        network.coverage = area;
        return area;
    }

    private static void connectNeighbor(Coverage area, Network network, SynapticClusterEntity core,
                                        SynapticClusterEntity source, IntSet connected, int[] offset, int passage) {
        int id = AncientAdvancedAttackFramework.nodeAt(network, source.gridQ + offset[0], source.gridR + offset[1]);
        if (id < 0 || connected.contains(id)) return;
        SynapticClusterEntity neighbor = liveNode(network, id);
        if (neighbor == null || !clearLocalLink(core, source, neighbor.x, neighbor.y, passage)) return;
        connected.add(id);
        area.connectedNodes.add(neighbor);
    }

    private static SynapticClusterEntity liveNode(Network network, int id) {
        Unit unit = Groups.unit.getByID(id);
        return unit instanceof SynapticClusterEntity node && node.isValid() && node.team == network.team
                && node.networkId == network.id ? node : null;
    }

    private static Terrain mapTerrain() {
        if (terrain == null) terrain = new Terrain();
        return terrain;
    }

    private static int terrainType(Tile tile) {
        if (tile == null || tile.floor().isDeep()) return impassable;
        if (!tile.synthetic() && (tile.block().solid || tile.block().solidifes)) return mountain;
        return tile.floor().solid || tile.overlay().solid ? impassable : open;
    }

    static boolean clearTerrainLink(float fromX, float fromY, float toX, float toY) {
        return mountainThickness(fromX, fromY, toX, toY, 0f) == 0f;
    }

    static boolean clearLocalLink(SynapticClusterEntity core, SynapticClusterEntity source, float x, float y, int passage) {
        if (passage >= 0) {
            if (core == null || source.dst2(x, y) > 4f * spacing * spacing) return false;
            int[] first = SynapticNodeIndex.NEIGHBORS[passage];
            int[] second = SynapticNodeIndex.NEIGHBORS[(passage + 1) % SynapticNodeIndex.NEIGHBORS.length];
            // A narrow passage can run between two lattice sites with no place for an intermediate node.
            if (clearThroughNeighbor(core, source, x, y, first) || clearThroughNeighbor(core, source, x, y, second)) return false;
        }
        return clearTerrainLink(source.x, source.y, x, y);
    }

    private static boolean clearThroughNeighbor(SynapticClusterEntity core, SynapticClusterEntity source,
                                                float x, float y, int[] offset) {
        float middleX = latticeX(core, source.gridQ + offset[0], source.gridR + offset[1]);
        float middleY = latticeY(core, source.gridR + offset[1]);
        return clearTerrainLink(source.x, source.y, middleX, middleY) && clearTerrainLink(middleX, middleY, x, y);
    }

    private static float latticeX(SynapticClusterEntity core, int q, int r) {
        return core.x + spacing * (q + r * 0.5f);
    }

    private static float latticeY(SynapticClusterEntity core, int r) {
        return core.y + rowStep * r;
    }

    static boolean validBridge(SynapticClusterEntity source, SynapticClusterEntity landing) {
        Terrain terrain = mapTerrain();
        int from = terrain.regionAt(source.x, source.y), to = terrain.regionAt(landing.x, landing.y);
        if (from == 0 || to == 0 || from == to) return false;
        float thickness = mountainThickness(source.x, source.y, landing.x, landing.y, Float.POSITIVE_INFINITY);
        return thickness > 0f && Float.isFinite(thickness);
    }

    private static int linkTerrain(int x, int y) {
        return terrain == null ? terrainType(world.tile(x, y)) : terrain.type(x, y);
    }

    private static float mountainThickness(float fromX, float fromY, float toX, float toY, float maxThickness) {
        int x = World.toTile(fromX), y = World.toTile(fromY);
        int endX = World.toTile(toX), endY = World.toTile(toY);
        int stepX = Integer.compare(endX, x), stepY = Integer.compare(endY, y);
        double dx = (double) toX - fromX, dy = (double) toY - fromY;
        boolean bridge = maxThickness > 0f;
        double length = bridge ? Math.hypot(dx, dy) : 0d;
        double entry = 0d, thickness = 0d;
        boolean crossedMountain = false;

        // Each grid step contributes the portion of the actual line inside that tile.
        while (true) {
            int type = linkTerrain(x, y);
            if (type == impassable || (!bridge && type == mountain)) return Float.POSITIVE_INFINITY;
            boolean arrived = x == endX && y == endY;
            double edgeX = x == endX ? Double.POSITIVE_INFINITY : ((x + stepX * 0.5d) * tilesize - fromX) / dx;
            double edgeY = y == endY ? Double.POSITIVE_INFINITY : ((y + stepY * 0.5d) * tilesize - fromY) / dy;
            double exit = arrived ? 1d : Math.min(edgeX, edgeY);
            if (type == mountain) {
                if (crossedMountain) return Float.POSITIVE_INFINITY;
                thickness += (exit - entry) * length;
                if ((float) thickness > maxThickness) return Float.POSITIVE_INFINITY;
            } else if (thickness > 0d) {
                crossedMountain = true;
            }
            if (arrived) return (float) thickness;
            if (edgeX == edgeY) {
                int sideX = linkTerrain(x + stepX, y), sideY = linkTerrain(x, y + stepY);
                boolean clearCorner = bridge ? sideX != impassable || sideY != impassable : sideX == open || sideY == open;
                if (!clearCorner) return Float.POSITIVE_INFINITY;
            }
            if (edgeX <= edgeY) x += stepX;
            if (edgeY <= edgeX) y += stepY;
            entry = exit;
        }
    }

    record Slot(int q, int r, float x, float y, int bridgeSourceId) {
    }

    private static final class Search {
        final Network network;
        final SynapticClusterEntity core;
        final Coverage area;
        final SynapticNodeIndex index;
        final float requestX, requestY;
        final int requestRegion;
        final float margin = AncientUnitTypes.synapticCluster.hitSize * 0.5f + tilesize;
        final boolean growing;
        final NodeLoss preferredLoss;
        final boolean recovering;
        final LongMap<Boolean> evaluated = new LongMap<>();
        Slot best;
        int bestScore = -1;
        float bestDistance = Float.POSITIVE_INFINITY;
        float bestThickness = Float.POSITIVE_INFINITY;
        float bestLossDistance = Float.POSITIVE_INFINITY;

        Search(Network network, SynapticClusterEntity core, Coverage area, SynapticNodeIndex index,
               float x, float y, boolean growing, NodeLoss preferredLoss, boolean recovering) {
            this.network = network;
            this.core = core;
            this.area = area;
            this.index = index;
            requestX = x;
            requestY = y;
            requestRegion = area.terrain.regionAt(x, y);
            this.growing = growing;
            this.preferredLoss = preferredLoss;
            this.recovering = recovering;
        }

        void consider(int q, int r, SynapticClusterEntity source, int passage) {
            long key = SynapticNodeIndex.key(q, r);
            if (network.grid.containsKey(key) || evaluated.containsKey(key)) return;
            float x = latticeX(core, q, r), y = latticeY(core, r);
            int tileX = World.toTile(x), tileY = World.toTile(y);
            int region = area.terrain.region(tileX, tileY);
            if (region == 0 || (!growing && region != requestRegion) || !openSite(x, y, margin)
                    || !index.canPlace(x, y)) return;
            if (!clearLocalLink(core, source, x, y, passage)) return;
            evaluated.put(key, Boolean.TRUE);

            int gain = growing ? area.cover(x, y, region, false) : 0;
            boolean restoresLoss = preferredLoss != null && q == preferredLoss.gridQ && r == preferredLoss.gridR;
            boolean followsLossFront = preferredLoss != null && frontId(q, r) == preferredLoss.frontId;
            if (growing && gain == 0 && !restoresLoss && !followsLossFront && !recovering) return;
            int openness = 0;
            for (int dy = -2; dy <= 2; dy++) {
                for (int dx = -2; dx <= 2; dx++) {
                    Tile tile = world.tile(tileX + dx, tileY + dy);
                    if (tile != null && !tile.solid() && area.terrain.region(tile.x, tile.y) == region) openness++;
                }
            }
            int score = gain * 4 + openness;
            if (growing && preferredLoss != null) {
                if (restoresLoss) {
                    score += 1_000_000;
                } else if (frontId(q, r) == preferredLoss.frontId) {
                    float steps = Mathf.dst2(x, y, preferredLoss.x, preferredLoss.y) / (spacing * spacing);
                    score += Math.max(0, 50_000 - Mathf.floor(steps * 1_000f));
                }
            }
            float distance = Mathf.dst2(requestX, requestY, x, y);
            int byScore = Integer.compare(score, bestScore);
            int byDistance = Float.compare(bestDistance, distance);
            int order = growing ? (byScore == 0 ? byDistance : byScore) : (byDistance == 0 ? byScore : byDistance);
            if (best != null && (order < 0 || (order == 0 && (q > best.q || (q == best.q && r >= best.r))))) return;
            best = new Slot(q, r, x, y, -1);
            bestScore = score;
            bestDistance = distance;
        }

        void considerBridge(int q, int r) {
            if (network.grid.containsKey(SynapticNodeIndex.key(q, r))) return;
            float x = latticeX(core, q, r), y = latticeY(core, r);
            int region = area.terrain.regionAt(x, y);
            if (!area.eligibleRegions.get(region) || area.occupiedRegions.get(region)
                    || !openSite(x, y, margin) || !index.canPlace(x, y)) return;

            int land = area.terrain.landByRegion[region];
            for (SynapticClusterEntity source : area.connectedNodes) {
                int sourceRegion = area.terrain.regionAt(source.x, source.y);
                if (sourceRegion == 0 || area.terrain.landByRegion[sourceRegion] != land) continue;
                float thickness = mountainThickness(source.x, source.y, x, y,
                        preferredLoss == null ? bestThickness : Float.POSITIVE_INFINITY);
                if (!(thickness > 0f) || !Float.isFinite(thickness)) continue;
                float distance = source.dst2(x, y);
                float lossDistance = preferredLoss == null ? 0f : Mathf.dst2(preferredLoss.x, preferredLoss.y, x, y);
                if (best != null) {
                    if (preferredLoss != null) {
                        boolean followsPreferredFront = frontId(q, r) == preferredLoss.frontId;
                        boolean bestFollowsPreferredFront = frontId(best.q, best.r) == preferredLoss.frontId;
                        if (followsPreferredFront != bestFollowsPreferredFront) {
                            if (!followsPreferredFront) continue;
                        } else if (lossDistance > bestLossDistance || lossDistance == bestLossDistance
                                && (thickness > bestThickness || thickness == bestThickness
                                && (distance > bestDistance || distance == bestDistance && source.id() >= best.bridgeSourceId))) {
                            continue;
                        }
                    } else if (thickness == bestThickness && (distance > bestDistance
                            || (distance == bestDistance && source.id() >= best.bridgeSourceId))) continue;
                }
                best = new Slot(q, r, x, y, source.id());
                bestThickness = thickness;
                bestDistance = distance;
                bestLossDistance = lossDistance;
            }
        }
    }

    static final class Coverage {
        final Terrain terrain;
        final Seq<SynapticClusterEntity> connectedNodes = new Seq<>();
        final BitSet occupiedRegions = new BitSet();
        final BitSet eligibleRegions = new BitSet();
        final BitSet covered = new BitSet();
        private final BitSet occupiedLand = new BitSet();
        private int eligibleTiles;
        int coveredTiles, targetTiles;

        Coverage(Terrain terrain) {
            this.terrain = terrain;
        }

        void add(float x, float y) {
            int region = terrain.regionAt(x, y);
            if (region == 0) return;
            occupy(region);
            coveredTiles += cover(x, y, region, true);
        }

        private void occupy(int region) {
            if (region == 0 || occupiedRegions.get(region)) return;
            occupiedRegions.set(region);
            include(region);

            // Mountains can join neighboring regions of one landmass. Deep water keeps landmasses separate.
            int land = terrain.landByRegion[region];
            if (!occupiedLand.get(land)) {
                occupiedLand.set(land);
                int minimum = Math.max(minSeparatedTiles, Mathf.ceil(terrain.landSizes[land] * minSeparatedLandFraction));
                for (int other = 1; other < terrain.sizes.size; other++) {
                    if (terrain.landByRegion[other] == land && terrain.sizes.get(other) >= minimum) include(other);
                }
            }
            targetTiles = Mathf.ceil(eligibleTiles * coverageGoal);
        }

        private void include(int region) {
            if (eligibleRegions.get(region)) return;
            eligibleRegions.set(region);
            eligibleTiles += terrain.sizes.get(region);
        }

        int cover(float x, float y, int region, boolean mark) {
            int count = 0;
            int startY = Math.max(0, Mathf.ceil((y - spacing) / tilesize));
            int endY = Math.min(terrain.height - 1, Mathf.floor((y + spacing) / tilesize));
            for (int ty = startY; ty <= endY; ty++) {
                float dy = ty * tilesize - y;
                float reach = Mathf.sqrt(Math.max(0f, spacing * spacing - dy * dy));
                int startX = Math.max(0, Mathf.ceil((x - reach) / tilesize));
                int endX = Math.min(terrain.width - 1, Mathf.floor((x + reach) / tilesize));
                int start = ty * terrain.width + startX, end = ty * terrain.width + endX;
                for (int i = start; i <= end; i++) {
                    if (terrain.regions[i] != region || covered.get(i)) continue;
                    count++;
                    if (mark) covered.set(i);
                }
            }
            return count;
        }
    }

    private static final class Terrain {
        final int width = world.width(), height = world.height();
        final int[] regions = new int[width * height];
        final IntSeq sizes;
        final int[] landByRegion, landSizes;

        Terrain() {
            int[] landmasses = new int[regions.length];
            for (int i = 0; i < regions.length; i++) {
                int type = terrainType(world.tiles.geti(i));
                regions[i] = type;
                if (type != impassable) landmasses[i] = open;
            }
            int[] queue = new int[regions.length];
            sizes = labelRegions(regions, queue);
            landSizes = new int[labelRegions(landmasses, queue).size];
            landByRegion = new int[sizes.size];
            for (int i = 0; i < regions.length; i++) {
                int region = regions[i];
                if (region <= 0 || landByRegion[region] != 0) continue;
                landByRegion[region] = landmasses[i];
                landSizes[landmasses[i]] += sizes.get(region);
            }
        }

        private IntSeq labelRegions(int[] labels, int[] queue) {
            IntSeq sizes = new IntSeq();
            sizes.add(0);
            for (int start = 0; start < labels.length; start++) {
                if (labels[start] != open) continue;
                int region = sizes.size;
                int end = visit(labels, start, region, queue, 0);
                for (int cursor = 0; cursor < end; cursor++) {
                    int position = queue[cursor];
                    int x = position % width, y = position / width;
                    if (x > 0) end = visit(labels, position - 1, region, queue, end);
                    if (x < width - 1) end = visit(labels, position + 1, region, queue, end);
                    if (y > 0) end = visit(labels, position - width, region, queue, end);
                    if (y < height - 1) end = visit(labels, position + width, region, queue, end);
                }
                sizes.add(end);
            }
            return sizes;
        }

        private int label(int x, int y) {
            return x < 0 || y < 0 || x >= width || y >= height ? 0 : regions[y * width + x];
        }

        int type(int x, int y) {
            int label = label(x, y);
            return label > 0 ? open : label;
        }

        int region(int x, int y) {
            return Math.max(0, label(x, y));
        }

        int regionAt(float x, float y) {
            return region(World.toTile(x), World.toTile(y));
        }

        private int visit(int[] labels, int tile, int region, int[] queue, int end) {
            if (labels[tile] != open) return end;
            labels[tile] = region;
            queue[end] = tile;
            return end + 1;
        }
    }
}
