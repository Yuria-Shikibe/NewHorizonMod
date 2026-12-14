package newhorizon.expand.bullets.behavior.basic;

import arc.util.Time;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.Units;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BehaviorHolder;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.BulletData;

public class FlakBehavior implements BulletBehavior {
    private static final int FUSE_SLOT = BulletData.floatSlot(FlakBehavior.class);

    public boolean defaults = true;

    public float explodeRange = 30f, explodeDelay = 5f, flakDelay = 0f, flakInterval = 6f;
    public float splashDamage = 15f, splashDamageRadius = 34f;
    public float width = 8f, height = 10f;
    public boolean collidesGround = false;
    public Effect hitEffect = Fx.flakExplosionBig;

    public static FlakBehavior find(BulletType type) {
        if (type instanceof BehaviorHolder holder) return holder.findBehavior(FlakBehavior.class);
        return null;
    }

    @Override
    public void attach(BulletType type) {
        if (!defaults) return;

        type.splashDamage = splashDamage;
        type.splashDamageRadius = splashDamageRadius;
        type.collidesGround = collidesGround;
        type.hitEffect = hitEffect;

        if (type instanceof BasicBulletType basic) {
            basic.width = width;
            basic.height = height;
        }
    }

    @Override
    public void init(BulletType type, Bullet b) {
        BulletData.setFloat(b, FUSE_SLOT, 0f);
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (b.time >= flakDelay && BulletData.getFloat(b, FUSE_SLOT) >= 0f && b.timer(2, flakInterval)) {
            Units.nearbyEnemies(b.team, Tmp.r1.setSize(explodeRange * 2f).setCenter(b.x, b.y), unit -> {
                if (BulletData.getFloat(b, FUSE_SLOT) < 0f || !unit.checkTarget(type.collidesAir, type.collidesGround) || !unit.targetable(b.team)) return;

                if (unit.within(b, explodeRange + unit.hitSize / 2f)) {
                    BulletData.setFloat(b, FUSE_SLOT, -1f);
                    Time.run(explodeDelay, () -> {
                        if (BulletData.getFloat(b, FUSE_SLOT) < 0f) {
                            b.time = b.lifetime;
                        }
                    });
                }
            });
        }
    }

    @Override
    public FlakBehavior copy() {
        FlakBehavior copy = new FlakBehavior();
        copy.defaults = defaults;
        copy.explodeRange = explodeRange;
        copy.explodeDelay = explodeDelay;
        copy.flakDelay = flakDelay;
        copy.flakInterval = flakInterval;
        copy.splashDamage = splashDamage;
        copy.splashDamageRadius = splashDamageRadius;
        copy.width = width;
        copy.height = height;
        copy.collidesGround = collidesGround;
        copy.hitEffect = hitEffect;
        return copy;
    }
}
