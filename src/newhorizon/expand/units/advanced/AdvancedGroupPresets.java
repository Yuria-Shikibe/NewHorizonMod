package newhorizon.expand.units.advanced;

import arc.struct.ObjectMap;
import arc.struct.Seq;
import arc.util.Log;
import mindustry.type.UnitType;
import newhorizon.content.units.AncientUnitTypes;

public final class AdvancedGroupPresets {
    private static final Seq<Preset> presets = new Seq<>();
    private static final ObjectMap<String, Preset> byId = new ObjectMap<>();
    private static boolean loaded;

    private AdvancedGroupPresets() {
    }

    public static Seq<Preset> all() {
        load();
        return presets;
    }

    public static Preset get(String id) {
        load();
        return byId.get(id);
    }

    private static void load() {
        if (loaded) return;
        loaded = true;

        // The first argument is the explicit aiMode field for every hand-authored entry.
        add(0, "histone-1", 1, 0.5f, 0.5f,
                member(AncientUnitTypes.histone, 3));
        add(0, "histone-2", 1, 0.5f, 0.5f,
                member(AncientUnitTypes.histone, 3));
        add(0, "enzyme-escort", 2, 0.5f, 0.5f,
                member(AncientUnitTypes.restrictionEnzyme, 3), member(AncientUnitTypes.histone, 4));
        add(1, "pester-assault", 3, 0f, 1f,
                member(AncientUnitTypes.pester, 1), member(AncientUnitTypes.histone, 4));
        add(2, "lymph-defense", 4, 1f, 0f,
                member(AncientUnitTypes.lymph, 1), member(AncientUnitTypes.macrophage, 1), member(AncientUnitTypes.histone, 3));
    }

    private static Member member(UnitType type, int count) {
        return new Member(type, count, count);
    }

    private static void add(int aiMode, String id, int minThreat, float patrolWeight, float attackWeight, Member... members) {
        AdvancedAIMode mode = AdvancedAIMode.byId(aiMode);
        if (mode == null || id == null || id.isBlank() || byId.containsKey(id)
                || minThreat < 1 || patrolWeight < 0f || attackWeight < 0f
                || patrolWeight + attackWeight <= 0f || members.length == 0) {
            Log.warn("[New Horizon] Skipped invalid advanced group preset '@'.", id);
            return;
        }

        for (Member member : members) {
            if (member.type == null || member.type.constructor == null || member.minCount <= 0
                    || member.maxCount < member.minCount || excluded(member.type)) {
                Log.warn("[New Horizon] Skipped advanced group preset '@' with an invalid member.", id);
                return;
            }
        }
        if (mode == AdvancedAIMode.CORE_ASSAULT && (attackWeight <= 0f || patrolWeight > 0f)
                || mode == AdvancedAIMode.RANGED_DEFENSE && (patrolWeight <= 0f || attackWeight > 0f)) {
            Log.warn("[New Horizon] Skipped advanced group preset '@' with incompatible use weights.", id);
            return;
        }

        Preset preset = new Preset(mode, id, minThreat, patrolWeight, attackWeight, Seq.with(members));
        presets.add(preset);
        byId.put(id, preset);
    }

    private static boolean excluded(UnitType type) {
        return type == AncientUnitTypes.nucleoid || type == AncientUnitTypes.ancientProbe
                || type == AncientUnitTypes.synapticCluster || type == AncientUnitTypes.probeMiningPhantom
                || type == AncientUnitTypes.probeScannerPhantom;
    }

    public static final class Preset {
        public final AdvancedAIMode mode;
        public final String id;
        public final int minThreat;
        public final float patrolWeight;
        public final float attackWeight;
        public final Seq<Member> members;

        private Preset(AdvancedAIMode mode, String id, int minThreat, float patrolWeight, float attackWeight, Seq<Member> members) {
            this.mode = mode;
            this.id = id;
            this.minThreat = minThreat;
            this.patrolWeight = patrolWeight;
            this.attackWeight = attackWeight;
            this.members = members;
        }

        public int count(UnitType type) {
            for (Member member : members) if (member.type == type) return member.maxCount;
            return 0;
        }

        public boolean allows(UnitType type) {
            return count(type) > 0;
        }
    }

    public static final class Member {
        public final UnitType type;
        public final int minCount;
        public final int maxCount;

        private Member(UnitType type, int minCount, int maxCount) {
            this.type = type;
            this.minCount = minCount;
            this.maxCount = maxCount;
        }
    }
}
