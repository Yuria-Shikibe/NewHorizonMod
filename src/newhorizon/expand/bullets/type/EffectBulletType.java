package newhorizon.expand.bullets.type;

import newhorizon.expand.bullets.*;

import mindustry.content.Fx;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;

public class EffectBulletType extends BulletType implements BehaviorHolder {
    private BehaviorForwarder forwarder = new BehaviorForwarder();

    public EffectBulletType(float lifetime, BulletBehavior... behaviors) {
        this(lifetime);
        if (behaviors != null) behavior(behaviors);
    }

    public EffectBulletType(float lifetime) {
        super();
        this.lifetime = lifetime;
        hittable = false;
        despawnEffect = hitEffect = shootEffect = smokeEffect = trailEffect = Fx.none;
        absorbable = collides = collidesAir = collidesGround = collidesTeam = collidesTiles = collideFloor = collideTerrain = false;
        hitSize = 0;
        speed = 0.0001f;
        drawSize = 120f;
    }

    public EffectBulletType behavior(BulletBehavior... behaviors) {
        if (behaviors != null) {
            for (BulletBehavior behavior : behaviors) {
                if (behavior != null) behavior.attach(this);
            }
        }
        forwarder.add(behaviors);
        return this;
    }

    @Override
    public BulletBehavior behavior() {
        return forwarder.behavior();
    }

    @Override
    public void load() {
        super.load();
        forwarder.load(this);
    }

    @Override
    public EffectBulletType copy() {
        EffectBulletType copy = (EffectBulletType) super.copy();
        copy.forwarder = forwarder.copy();
        return copy;
    }

    @Override
    public void draw(Bullet b) {
        forwarder.draw(this, b);
    }

    @Override
    public void drawLight(Bullet b) {
    }
}
