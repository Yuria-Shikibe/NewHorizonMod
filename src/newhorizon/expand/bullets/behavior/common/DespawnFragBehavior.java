package newhorizon.expand.bullets.behavior.common;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;

public class DespawnFragBehavior extends FragBehavior {
    @Override
    public DespawnFragBehavior copy() {
        DespawnFragBehavior copy = new DespawnFragBehavior();
        copyFragConfig(copy);
        return copy;
    }

    @Override
    public void despawned(BulletType type, Bullet b) {
        spawn(type, b);
    }

    protected void spawn(BulletType type, Bullet b) {
        spawnFrags(b, b.rotation());
    }
}
