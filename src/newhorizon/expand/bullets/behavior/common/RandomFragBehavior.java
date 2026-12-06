package newhorizon.expand.bullets.behavior.common;

import arc.math.Mathf;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;

public class RandomFragBehavior extends FragBehavior {
    public float chance = 0.03f;

    public RandomFragBehavior() {
        targetMode = TargetMode.RANDOM;
        randomRange = 200f;
    }

    @Override
    public RandomFragBehavior copy() {
        RandomFragBehavior copy = new RandomFragBehavior();
        copyFragConfig(copy);
        copy.chance = chance;
        return copy;
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (Mathf.chanceDelta(chance)) {
            spawn(type, b);
        }
    }

    protected void spawn(BulletType type, Bullet b) {
        spawnFrags(b, b.rotation());
    }
}
