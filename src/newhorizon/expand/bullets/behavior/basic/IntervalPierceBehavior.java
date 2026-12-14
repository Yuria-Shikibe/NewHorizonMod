package newhorizon.expand.bullets.behavior.basic;

import arc.math.Mathf;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Healthc;
import mindustry.gen.Hitboxc;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.BulletData;

public class IntervalPierceBehavior implements BulletBehavior {
    private static final int HIT_SLOT = BulletData.floatSlot(IntervalPierceBehavior.class);

    public float damageInterval = 10f;
    public float damageDecay = 0.9f;
    public boolean firstHitEffectsOnly = false;

    public IntervalPierceBehavior() {
    }

    public IntervalPierceBehavior(float damageInterval, float damageDecay) {
        this.damageInterval = damageInterval;
        this.damageDecay = damageDecay;
    }

    @Override
    public BulletBehavior copy() {
        IntervalPierceBehavior copy = new IntervalPierceBehavior(damageInterval, damageDecay);
        copy.firstHitEffectsOnly = firstHitEffectsOnly;
        return copy;
    }

    @Override
    public int order() {
        return 350;
    }

    @Override
    public void load(BulletType type) {
        type.pierce = true;
        type.pierceCap = -1;
        type.removeAfterPierce = false;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        BulletData.setFloat(b, HIT_SLOT, 0f);
        b.collided.clear();
    }

    @Override
    public boolean preHit(BulletType type, Bullet b, float x, float y) {
        if (!firstHitEffectsOnly) return false;
        if (BulletData.getFloat(b, HIT_SLOT) != 0f) return true;
        BulletData.setFloat(b, HIT_SLOT, 1f);
        return false;
    }

    @Override
    public void afterHitEntity(BulletType type, Bullet b, Hitboxc entity, float health) {
        if (entity instanceof Healthc && damageDecay != 1f) {
            b.damage *= Mathf.clamp(damageDecay, 0f, 1f);
        }
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (b.timer(4, Math.max(1f, damageInterval))) {
            b.collided.clear();
        }
    }
}
