package newhorizon.expand.bullets.behavior.basic;

import arc.math.Mathf;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.BulletData;

public class LinearBrakeBehavior implements BulletBehavior {
    private static final int SPEED_SLOT = BulletData.floatSlot(LinearBrakeBehavior.class);

    public float holdTime = 60f;

    public LinearBrakeBehavior() {
    }

    public LinearBrakeBehavior(float holdTime) {
        this.holdTime = Math.max(0f, holdTime);
    }

    @Override
    public BulletBehavior copy() {
        return new LinearBrakeBehavior(holdTime);
    }

    @Override
    public int order() {
        return 200;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        float originalLifetime = b.lifetime;
        b.lifetime = originalLifetime * 2f + holdTime;
        BulletData.setFloat(b, SPEED_SLOT, b.vel.len());
    }

    @Override
    public void preUpdate(BulletType type, Bullet b) {
        float brakeTime = b.lifetime - holdTime;
        if (brakeTime <= 0f) {
            b.vel.setZero();
            return;
        }

        float progress = Mathf.clamp(b.time / brakeTime);
        b.vel.setLength(BulletData.getFloat(b, SPEED_SLOT) * (1f - progress));
    }
}
