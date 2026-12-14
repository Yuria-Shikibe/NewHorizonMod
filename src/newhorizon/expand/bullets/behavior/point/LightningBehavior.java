package newhorizon.expand.bullets.behavior.point;

import arc.math.Mathf;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.Lightning;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;

public class LightningBehavior implements BulletBehavior {
    @Override
    public void load(BulletType type) {
        type.speed = 0f;
        type.lifetime = 1f;
        type.instantDisappear = true;
        type.shootEffect = type.hitEffect = type.despawnEffect = Fx.none;
        type.despawnHit = false;
        type.keepVelocity = false;
        type.hittable = false;
        type.status = StatusEffects.shocked;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        Lightning.create(b, type.lightningColor, type.damage, b.x, b.y, b.rotation(), type.lightningLength + Mathf.random(type.lightningLengthRand));
    }

    @Override
    public float calculateRange(BulletType type) {
        return (type.lightningLength + type.lightningLengthRand / 2f) * 6f;
    }

    @Override
    public float estimateDPS(BulletType type, float base) {
        return base * Math.max(type.lightningLength / 10f, 1f);
    }

    @Override
    public int order() {
        return 300;
    }
}
