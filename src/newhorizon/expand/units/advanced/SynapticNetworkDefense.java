package newhorizon.expand.units.advanced;

import arc.math.Mathf;
import arc.struct.IntMap;
import arc.struct.Seq;
import arc.util.Time;
import mindustry.gen.Groups;
import mindustry.gen.Unit;
import newhorizon.expand.units.advanced.SynapticNetworkState.CombatGroup;
import newhorizon.expand.units.advanced.SynapticNetworkState.DefenseRequest;
import newhorizon.expand.units.advanced.SynapticNetworkState.Network;
import newhorizon.expand.units.unitEntity.SynapticClusterEntity;

import java.util.Comparator;

final class SynapticNetworkDefense {
    private static final float DAMAGE_PER_EXTRA_GROUP = 0.2f;
    private static final int GROUP_MULTIPLIER = 2;
    private static final float REINFORCEMENT_INTERVAL = 10f * Time.toSeconds;
    private static final float DEFENSE_DURATION = 60f * Time.toSeconds;

    private SynapticNetworkDefense() {
    }

    static float pressure(SynapticClusterEntity node) {
        return node.recentDamage / Math.max(1f, node.maxHealth);
    }

    static void recordHit(Network network, SynapticClusterEntity node) {
        DefenseRequest request = network.defenseRequests.get(node.id(), DefenseRequest::new);
        if (request.remainingTicks > 0f) {
            // A new hit confirms the attack is continuing. Silence alone never increases demand.
            float gap = Math.max(0f, DEFENSE_DURATION - request.remainingTicks);
            request.sustainedTicks += Math.min(gap, REINFORCEMENT_INTERVAL);
        }
        request.peakPressure = Math.max(request.peakPressure, pressure(node));
        request.remainingTicks = DEFENSE_DURATION;
    }

    static boolean advance(Network network, float elapsed) {
        if (network.defenseRequests.isEmpty()) return false;
        boolean expired = false;
        var entries = network.defenseRequests.entries();
        while (entries.hasNext()) {
            DefenseRequest request = entries.next().value;
            request.remainingTicks -= elapsed;
            if (request.remainingTicks <= 0f) {
                entries.remove();
                expired = true;
            }
        }
        return expired;
    }

    static void restore(Network network, float legacyTicks) {
        var entries = network.defenseRequests.entries();
        while (entries.hasNext()) {
            var entry = entries.next();
            if (!network.nodeIds.contains(entry.key) || liveNode(network, entry.key) == null) entries.remove();
        }
        if (legacyTicks <= 0f) return;
        network.nodeIds.each(id -> {
            SynapticClusterEntity node = liveNode(network, id);
            if (node == null || node.recentDamage <= 0f) return;
            DefenseRequest request = network.defenseRequests.get(id, DefenseRequest::new);
            request.remainingTicks = Math.min(DEFENSE_DURATION, legacyTicks);
            request.peakPressure = pressure(node);
        });
    }

    static SynapticClusterEntity target(Network network, int id) {
        return network.defenseRequests.containsKey(id) ? liveNode(network, id) : null;
    }

    private static SynapticClusterEntity liveNode(Network network, int id) {
        Unit unit = Groups.unit.getByID(id);
        return unit instanceof SynapticClusterEntity node && node.isValid() && node.team == network.team
                && node.networkId == network.id ? node : null;
    }

    static void assign(Network network, Iterable<CombatGroup> groups) {
        Seq<DefensePost> posts = new Seq<>();
        IntMap<DefensePost> postsById = new IntMap<>();
        for (IntMap.Entry<DefenseRequest> entry : network.defenseRequests) {
            SynapticClusterEntity node = liveNode(network, entry.key);
            if (node == null) continue;
            DefensePost post = new DefensePost(node, entry.value);
            posts.add(post);
            postsById.put(entry.key, post);
        }

        int defenderCount = 0;
        Seq<GroupPosition> free = new Seq<>();
        for (CombatGroup group : groups) {
            if (group.networkId != network.id) continue;
            GroupPosition defender = !posts.isEmpty() && group.canDefend() ? positionOf(network, group) : null;
            if (defender == null) {
                group.defenseNodeId = -1;
                continue;
            }
            defenderCount++;
            DefensePost post = postsById.get(group.defenseNodeId);
            if (post != null) {
                post.assigned++;
            } else {
                group.defenseNodeId = -1;
                free.add(defender);
            }
        }
        if (free.isEmpty()) return;

        posts.sort(Comparator.comparingDouble((DefensePost post) -> post.request.peakPressure).reversed()
                .thenComparingInt(post -> post.node.id()));
        free.sort(Comparator.comparingInt(defender -> defender.group.id));
        // Start a response for undefended nodes before filling any larger requests.
        for (DefensePost post : posts) {
            if (free.isEmpty()) return;
            if (post.assigned == 0) dispatch(post, free);
        }
        for (DefensePost post : posts) {
            int wanted = post.wanted(defenderCount);
            while (post.assigned < wanted && !free.isEmpty()) dispatch(post, free);
            if (free.isEmpty()) return;
        }
    }

    private static void dispatch(DefensePost post, Seq<GroupPosition> free) {
        int nearest = 0;
        float best = Float.POSITIVE_INFINITY;
        for (int i = 0; i < free.size; i++) {
            GroupPosition defender = free.get(i);
            float distance = Mathf.dst2(defender.x, defender.y, post.node.x, post.node.y);
            if (distance < best) {
                nearest = i;
                best = distance;
            }
        }
        free.remove(nearest).group.defenseNodeId = post.node.id();
        post.assigned++;
    }

    private static GroupPosition positionOf(Network network, CombatGroup group) {
        float x = 0f;
        float y = 0f;
        int count = 0;
        var members = group.memberIds.iterator();
        while (members.hasNext) {
            Unit unit = Groups.unit.getByID(members.next());
            if (unit == null || !unit.isValid() || unit.team != network.team
                    || AncientAdvancedAttackFramework.externallyControlled(unit)) continue;
            x += unit.x;
            y += unit.y;
            count++;
        }
        return count == 0 ? null : new GroupPosition(group, x / count, y / count);
    }

    private static final class DefensePost {
        final SynapticClusterEntity node;
        final DefenseRequest request;
        int assigned;

        private DefensePost(SynapticClusterEntity node, DefenseRequest request) {
            this.node = node;
            this.request = request;
        }

        private int wanted(int defenderCount) {
            double damageWaves = Math.floor(request.peakPressure / DAMAGE_PER_EXTRA_GROUP);
            double sustainedWaves = Math.floor(request.sustainedTicks / REINFORCEMENT_INTERVAL);
            return (int) Math.min(defenderCount, GROUP_MULTIPLIER * (1d + damageWaves + sustainedWaves));
        }
    }

    private record GroupPosition(CombatGroup group, float x, float y) {
    }
}
