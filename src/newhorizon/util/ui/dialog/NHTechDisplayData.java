package newhorizon.util.ui.dialog;

import arc.struct.ObjectMap;
import mindustry.ctype.UnlockableContent;

/**
 * External display metadata for the advanced research tree.
 * Content and vanilla TechNodes are never modified; the advanced view reads these overrides.
 */
public final class NHTechDisplayData {
    public static final String MATERIALS = "materials";
    public static final String FLUIDS = "fluids";
    public static final String MINING = "mining";
    public static final String LOGISTICS = "logistics";
    public static final String POWER = "power";
    public static final String FABRICATION = "fabrication";
    public static final String COMBAT = "combat";
    public static final String SYSTEMS = "systems";
    public static final String MAPS = "maps";

    private static final ObjectMap<UnlockableContent, Group> assignments = new ObjectMap<>();
    private static final ObjectMap<String, Group> groups = new ObjectMap<>();
    private static boolean loaded;

    private NHTechDisplayData() {
    }

    public static void ensureLoaded() {
        if (loaded) return;
        loaded = true;

        assignments.clear();
        groups.clear();
        NHTechDisplayEntries.load();
    }

    public static Group group(String key, String category, String titleKey, String icon, int order) {
        Group group = new Group(key, category, titleKey, icon, order);
        groups.put(key, group);
        return group;
    }

    public static void assign(UnlockableContent content, String groupKey) {
        Group group = groups.get(groupKey);
        if (content == null || group == null) return;
        assignments.put(content, group);
    }

    public static Group group(UnlockableContent content) {
        ensureLoaded();
        return content == null ? null : assignments.get(content);
    }

    public static final class Group {
        public final String key;
        public final String category;
        public final String titleKey;
        public final String icon;
        public final int order;

        private Group(String key, String category, String titleKey, String icon, int order) {
            this.key = key;
            this.category = category;
            this.titleKey = titleKey;
            this.icon = icon;
            this.order = order;
        }
    }
}
