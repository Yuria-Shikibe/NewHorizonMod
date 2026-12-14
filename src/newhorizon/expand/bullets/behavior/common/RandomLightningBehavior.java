package newhorizon.expand.bullets.behavior.common;

import arc.math.Mathf;
import mindustry.entities.Lightning;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;

public class RandomLightningBehavior implements BulletBehavior {
    public float chance = 0.1f;

    public RandomLightningBehavior() {
    }

    public RandomLightningBehavior(float chance) {
        this.chance = chance;
    }

    @Override
    public RandomLightningBehavior copy() {
        return new RandomLightningBehavior(chance);
    }

    @Override
    public int order() {
        return 210;
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (type.lightning <= 0 || !Mathf.chanceDelta(chance)) return;

        for (int i = 0; i < type.lightning; i++) {
            Lightning.create(b, type.lightningColor, type.lightningDamage < 0f ? type.damage : type.lightningDamage,
                    b.x, b.y, b.rotation() + Mathf.range(type.lightningCone / 2f) + type.lightningAngle,
                    type.lightningLength + Mathf.random(type.lightningLengthRand));
        }
    }
}
