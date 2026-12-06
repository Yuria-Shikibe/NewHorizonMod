package newhorizon.expand.units.advanced;

public enum AdvancedAIMode {
    RTS_COMPAT(0),
    CORE_ASSAULT(1),
    RANGED_DEFENSE(2);

    public final int id;

    AdvancedAIMode(int id) {
        this.id = id;
    }

    public static AdvancedAIMode byId(int id) {
        for (AdvancedAIMode mode : values()) {
            if (mode.id == id) return mode;
        }
        return null;
    }
}
