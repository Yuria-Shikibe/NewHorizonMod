package newhorizon.expand.bullets;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;

public interface BulletDrawer {
    BulletDrawer NONE = new BulletDrawer() {
        @Override
        public void draw(BulletType type, Bullet b) {
        }

        @Override
        public boolean replace() {
            return true;
        }
    };

    default void load(BulletType type) {
    }

    void draw(BulletType type, Bullet b);

    default boolean replace() {
        return false;
    }

    default BulletDrawer copy() {
        return this;
    }
}
