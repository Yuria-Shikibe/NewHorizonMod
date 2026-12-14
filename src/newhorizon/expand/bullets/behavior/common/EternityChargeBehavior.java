package newhorizon.expand.bullets.behavior.common;

import arc.math.Mathf;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletData;
import newhorizon.expand.bullets.BulletDataBehavior;

public class EternityChargeBehavior extends BulletDataBehavior {
    private static final int SLOT = BulletData.floatSlot(EternityChargeBehavior.class);

    public float phasePerVelocity = 1f / 3f;
    public float randomRange = 90f;

    public EternityChargeBehavior() {
    }

    @Override
    public EternityChargeBehavior copy() {
        EternityChargeBehavior copy = new EternityChargeBehavior();
        copy.phasePerVelocity = phasePerVelocity;
        copy.randomRange = randomRange;
        return copy;
    }

    @Override
    public int order() {
        return 95;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        BulletData.setFloat(b, SLOT, Mathf.randomSeed(b.id, randomRange));
    }

    @Override
    public void update(BulletType type, Bullet b) {
        BulletData.setFloat(b, SLOT, phase(b) + b.vel.len() * phasePerVelocity);
    }

    public float phase(Bullet b) {
        return BulletData.getFloat(b, SLOT);
    }
}
