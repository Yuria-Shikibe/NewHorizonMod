package newhorizon.expand.bullets;

import mindustry.gen.Bullet;

public abstract class BulletDataBehavior implements BulletBehavior {
    public int dataSlot() {
        return BulletData.slot(getClass());
    }

    @SuppressWarnings("unchecked")
    protected <T> T get(Bullet b) {
        return (T) BulletData.get(b, dataSlot());
    }

    protected void set(Bullet b, Object value) {
        BulletData.set(b, dataSlot(), value);
    }

    protected void clear(Bullet b) {
        BulletData.clear(b, dataSlot());
    }
}
