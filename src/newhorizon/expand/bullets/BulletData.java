package newhorizon.expand.bullets;

import arc.struct.ObjectMap;
import arc.struct.Seq;
import mindustry.gen.Bullet;

import java.util.Arrays;

public final class BulletData {
    private static final ObjectMap<Class<?>, int[]> floatSlots = new ObjectMap<>();
    private static final ObjectMap<Class<?>, int[]> objectSlots = new ObjectMap<>();
    private static final Seq<BulletState> statePool = new Seq<>();

    private static int nextFloatSlot;
    private static int nextObjectSlot;

    private BulletData() {
    }

    public static int floatSlot(Class<?> type) {
        return floatSlot(type, 0);
    }

    public static int floatSlot(Class<?> type, int index) {
        int[] slots = floatSlots.get(type);
        if (slots == null) {
            slots = emptySlots();
            floatSlots.put(type, slots);
        }
        if (index >= slots.length) {
            slots = growSlots(slots, index + 1);
            floatSlots.put(type, slots);
        }
        if (slots[index] < 0) slots[index] = nextFloatSlot++;
        return slots[index];
    }

    public static int objectSlot(Class<?> type) {
        return objectSlot(type, 0);
    }

    public static int objectSlot(Class<?> type, int index) {
        int[] slots = objectSlots.get(type);
        if (slots == null) {
            slots = emptySlots();
            objectSlots.put(type, slots);
        }
        if (index >= slots.length) {
            slots = growSlots(slots, index + 1);
            objectSlots.put(type, slots);
        }
        if (slots[index] < 0) slots[index] = nextObjectSlot++;
        return slots[index];
    }

    public static int slot(Class<?> type) {
        return objectSlot(type);
    }

    public static void register(BulletBehavior behavior) {
        if (behavior instanceof BulletDataBehavior data) {
            data.dataSlot();
        }
    }

    public static float getFloat(Bullet b, int slot) {
        BulletState state = stateIfPresent(b);
        if (state == null || slot < 0 || slot >= state.floats.length) return 0f;
        return state.floats[slot];
    }

    public static void setFloat(Bullet b, int slot, float value) {
        BulletState state = state(b);
        ensureFloats(state, slot + 1);
        state.floats[slot] = value;
    }

    public static void clearFloat(Bullet b, int slot) {
        BulletState state = stateIfPresent(b);
        if (state != null && slot >= 0 && slot < state.floats.length) {
            state.floats[slot] = 0f;
        }
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(Bullet b, int slot) {
        BulletState state = stateIfPresent(b);
        if (state == null || slot < 0 || slot >= state.objects.length) return null;
        return (T) state.objects[slot];
    }

    public static void set(Bullet b, int slot, Object value) {
        BulletState state = state(b);
        ensureObjects(state, slot + 1);
        state.objects[slot] = value;
    }

    public static void clear(Bullet b, int slot) {
        BulletState state = stateIfPresent(b);
        if (state != null && slot >= 0 && slot < state.objects.length) {
            state.objects[slot] = null;
        }
    }

    public static Object userData(Bullet b) {
        BulletState state = stateIfPresent(b);
        return state == null ? b.data : state.userData;
    }

    public static void clearAll(Bullet b) {
        if (b.data instanceof BulletState state) {
            release(b, state);
        }
    }

    private static BulletState state(Bullet b) {
        if (b.data instanceof BulletState state) return state;

        BulletState state = statePool.isEmpty() ? new BulletState() : statePool.remove(statePool.size - 1);
        state.userData = b.data;
        b.data = state;
        return state;
    }

    private static BulletState stateIfPresent(Bullet b) {
        return b.data instanceof BulletState state ? state : null;
    }

    private static int[] emptySlots() {
        int[] slots = new int[4];
        Arrays.fill(slots, -1);
        return slots;
    }

    private static int[] growSlots(int[] slots, int minSize) {
        int[] grown = new int[Math.max(minSize, slots.length * 2)];
        Arrays.fill(grown, -1);
        System.arraycopy(slots, 0, grown, 0, slots.length);
        return grown;
    }

    private static void ensureFloats(BulletState state, int minSize) {
        int size = Math.max(minSize, nextFloatSlot);
        if (state.floats.length >= size) return;

        float[] grown = new float[size];
        System.arraycopy(state.floats, 0, grown, 0, state.floats.length);
        state.floats = grown;
    }

    private static void ensureObjects(BulletState state, int minSize) {
        int size = Math.max(minSize, nextObjectSlot);
        if (state.objects.length >= size) return;

        Object[] grown = new Object[size];
        System.arraycopy(state.objects, 0, grown, 0, state.objects.length);
        state.objects = grown;
    }

    private static void release(Bullet b, BulletState state) {
        Arrays.fill(state.floats, 0f);
        Arrays.fill(state.objects, null);
        state.userData = null;
        b.data = null;
        statePool.add(state);
    }
}
