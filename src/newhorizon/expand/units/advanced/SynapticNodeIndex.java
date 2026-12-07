package newhorizon.expand.units.advanced;

import arc.struct.LongMap;
import arc.struct.Seq;
import mindustry.game.Team;
import newhorizon.expand.units.unitEntity.SynapticClusterEntity;

import static mindustry.Vars.tilesize;
import static newhorizon.expand.units.advanced.AncientAdvancedAttackFramework.NODE_OPERATION_RADIUS_TILES;
import static newhorizon.expand.units.advanced.AncientAdvancedAttackFramework.NODE_SPACING_TILES;

final class SynapticNodeIndex {
    static final int[][] NEIGHBORS = {{1, 0}, {0, 1}, {-1, 1}, {-1, 0}, {0, -1}, {1, -1}};
    // Each passage offset combines two consecutive neighbor steps.
    static final int[][] PASSAGE_NEIGHBORS = {{1, 1}, {-1, 2}, {-2, 1}, {-1, -1}, {1, -2}, {2, -1}};
    private static final float BUCKET_SIZE = NODE_OPERATION_RADIUS_TILES * tilesize;

    private final LongMap<Seq<SynapticClusterEntity>> buckets = new LongMap<>();

    static long key(int x, int y) {
        return ((long) x << 32) | (y & 0xffffffffL);
    }

    void add(SynapticClusterEntity node) {
        long key = key(bucket(node.x), bucket(node.y));
        Seq<SynapticClusterEntity> nodes = buckets.get(key);
        if (nodes == null) {
            nodes = new Seq<>();
            buckets.put(key, nodes);
        }
        if (!nodes.contains(node, true)) nodes.add(node);
    }

    void remove(SynapticClusterEntity node) {
        long key = key(bucket(node.x), bucket(node.y));
        Seq<SynapticClusterEntity> nodes = buckets.get(key);
        if (nodes == null) return;
        nodes.remove(node, true);
        if (nodes.isEmpty()) buckets.remove(key);
    }

    void clear() {
        buckets.clear();
    }

    boolean canPlace(float x, float y) {
        // Lattice sites are stored as floats, whose rounding error increases on larger maps.
        float tolerance = Math.max(0.001f, 2f * Math.ulp(Math.max(Math.abs(x), Math.abs(y))));
        return find(null, 0, x, y, NODE_SPACING_TILES * tilesize - tolerance, false) == null;
    }

    SynapticClusterEntity find(Team team, int networkId, float x, float y, float range, boolean nearest) {
        SynapticClusterEntity best = null;
        float distance = range * range;
        int endX = bucket(x + range), endY = bucket(y + range);
        for (int bx = bucket(x - range); bx <= endX; bx++) {
            for (int by = bucket(y - range); by <= endY; by++) {
                Seq<SynapticClusterEntity> nodes = buckets.get(key(bx, by));
                if (nodes == null) continue;
                for (int i = 0; i < nodes.size; i++) {
                    SynapticClusterEntity node = nodes.get(i);
                    if (!node.isValid() || (team != null && node.team != team)
                            || (networkId > 0 && node.networkId != networkId)) continue;
                    float candidateDistance = node.dst2(x, y);
                    if (candidateDistance > distance) continue;
                    if (!nearest) return node;
                    if (best == null || candidateDistance < distance || node.id() < best.id()) {
                        best = node;
                        distance = candidateDistance;
                    }
                }
            }
        }
        return best;
    }

    private static int bucket(float coord) {
        return (int) Math.floor(coord / BUCKET_SIZE);
    }
}
