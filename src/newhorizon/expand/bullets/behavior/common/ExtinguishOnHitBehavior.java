package newhorizon.expand.bullets.behavior.common;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.func.NHFunc;

public class ExtinguishOnHitBehavior implements BulletBehavior {
    public float range = 60f;
    public float intensity = 3000f;

    public ExtinguishOnHitBehavior() {
    }

    public ExtinguishOnHitBehavior(float range, float intensity) {
        this.range = range;
        this.intensity = intensity;
    }

    @Override
    public ExtinguishOnHitBehavior copy() {
        return new ExtinguishOnHitBehavior(range, intensity);
    }

    @Override
    public int order() {
        return 240;
    }

    @Override
    public void hit(BulletType type, Bullet b, float x, float y) {
        NHFunc.extinguish(b, range, intensity);
    }
}
