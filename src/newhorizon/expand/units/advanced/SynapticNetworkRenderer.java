package newhorizon.expand.units.advanced;

import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.struct.IntMap;
import arc.struct.LongMap;
import arc.util.Time;
import mindustry.Vars;
import mindustry.gen.Groups;
import mindustry.gen.Unit;
import mindustry.graphics.Layer;
import newhorizon.content.NHColor;
import newhorizon.expand.units.unitEntity.SynapticClusterEntity;

public final class SynapticNetworkRenderer {
    private static final IntMap<LongMap<Integer>> nodesByNetwork = new IntMap<>();

    private SynapticNetworkRenderer() {
    }

    public static void drawNode(SynapticClusterEntity node) {
        if (Vars.headless || node == null || !node.isValid()) return;
        if (Vars.player != null && node.inFogTo(Vars.player.team())) return;

        float z = Draw.z();
        Draw.z(Layer.effect);
        drawConnections(node);

        float phase = node.id() * 17f;
        float rotation = (Time.time * 0.24f + phase) % 360f;
        float pulse = Mathf.absin(Time.time + phase, 90f, 2.2f);
        float radius = node.hitSize * 0.48f;
        Draw.color(NHColor.ancientLightMid);
        Lines.stroke(1.1f);
        Lines.poly(node.x, node.y, 6, radius + pulse, rotation);
        Lines.poly(node.x, node.y, 6, radius * 0.72f, -rotation * 0.7f);

        if (node.isCore()) {
            Lines.stroke(1.15f);
            Lines.poly(node.x, node.y, 6, radius * 1.52f + pulse * 1.7f, -rotation * 0.55f);
            Lines.circle(node.x, node.y, radius * 1.9f + Mathf.absin(Time.time + phase, 240f, 4f));
            Fill.circle(node.x, node.y, 2.7f);
        } else {
            float orbit = Time.time * 0.7f + phase;
            for (int i = 0; i < 3; i++) {
                float angle = orbit + i * 120f;
                Fill.circle(node.x + Mathf.cosDeg(angle) * radius * 0.82f,
                        node.y + Mathf.sinDeg(angle) * radius * 0.82f, 1.25f);
            }
        }

        Draw.reset();
        Draw.z(z);
    }

    private static void drawConnections(SynapticClusterEntity node) {
        Draw.color(NHColor.ancientLightMid);
        SynapticClusterEntity source = node.bridgeSource();
        if (source != null && (Vars.player == null || !source.inFogTo(Vars.player.team()))
                && SynapticNetworkExpansion.validBridge(source, node)) {
            drawLink(source, node, 1.2f);
        }

        LongMap<Integer> index = nodesByNetwork.get(node.networkId);
        if (index != null) {
            Unit coreUnit = Groups.unit.getByID(node.coreUnitId);
            SynapticClusterEntity core = coreUnit instanceof SynapticClusterEntity root ? root : null;
            for (int i = 0; i < SynapticNodeIndex.NEIGHBORS.length; i++) {
                drawNeighbor(node, core, index, SynapticNodeIndex.NEIGHBORS[i], -1);
                drawNeighbor(node, core, index, SynapticNodeIndex.PASSAGE_NEIGHBORS[i], i);
            }
        }
        Draw.alpha(1f);
    }

    private static void drawNeighbor(SynapticClusterEntity node, SynapticClusterEntity core, LongMap<Integer> index,
                                     int[] offset, int passage) {
        int neighborId = index.get(SynapticNodeIndex.key(node.gridQ + offset[0], node.gridR + offset[1]), -1);
        if (neighborId <= node.id()) return;
        Unit candidate = Groups.unit.getByID(neighborId);
        if (!(candidate instanceof SynapticClusterEntity neighbor) || !neighbor.isValid()
                || neighbor.networkId != node.networkId || neighbor.team != node.team) return;
        if (Vars.player != null && neighbor.inFogTo(Vars.player.team())) return;
        if (SynapticNetworkExpansion.clearLocalLink(core, node, neighbor.x, neighbor.y, passage)) {
            drawLink(node, neighbor, 0.85f);
        }
    }

    private static void drawLink(SynapticClusterEntity from, SynapticClusterEntity to, float stroke) {
        float pulse = 0.35f + Mathf.absin(Time.time + from.id() * 5f + to.id(), 24f, 0.25f);
        Draw.alpha(pulse);
        Lines.stroke(stroke);
        Lines.line(from.x, from.y, to.x, to.y);
        float point = (Time.time * 0.012f + from.id() * 0.19f) % 1f;
        Fill.circle(Mathf.lerp(from.x, to.x, point), Mathf.lerp(from.y, to.y, point), 1.1f);
    }

    public static void index(SynapticClusterEntity node) {
        if (node == null || node.networkId <= 0) return;
        LongMap<Integer> index = nodesByNetwork.get(node.networkId);
        if (index == null) {
            index = new LongMap<>();
            nodesByNetwork.put(node.networkId, index);
        }
        index.put(SynapticNodeIndex.key(node.gridQ, node.gridR), node.id());
    }

    public static void remove(SynapticClusterEntity node) {
        if (node == null || node.networkId <= 0) return;
        LongMap<Integer> index = nodesByNetwork.get(node.networkId);
        if (index == null) return;
        long key = SynapticNodeIndex.key(node.gridQ, node.gridR);
        if (index.get(key, -1) == node.id()) index.remove(key);
        if (index.isEmpty()) nodesByNetwork.remove(node.networkId);
    }

    public static void clear() {
        nodesByNetwork.clear();
    }
}
