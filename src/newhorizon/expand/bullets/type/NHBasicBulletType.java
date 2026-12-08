package newhorizon.expand.bullets.type;

import newhorizon.expand.bullets.*;

import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;

import mindustry.entities.bullet.BasicBulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Hitboxc;

public class NHBasicBulletType extends BasicBulletType implements BehaviorHolder {
    private BehaviorForwarder forwarder = new BehaviorForwarder();

    public NHBasicBulletType() {
        super();
    }

    public NHBasicBulletType(float speed, float damage) {
        super(speed, damage);
    }

    public NHBasicBulletType(float speed, float damage, String sprite) {
        super(speed, damage, sprite);
    }

    public NHBasicBulletType(float damage, String sprite) {
        super(1f, damage, sprite);
    }

    public NHBasicBulletType(BulletBehavior... behaviors) {
        super();
        if (behaviors != null) behavior(behaviors);
    }

    public NHBasicBulletType(float speed, float damage, BulletBehavior... behaviors) {
        super(speed, damage);
        if (behaviors != null) behavior(behaviors);
    }

    public NHBasicBulletType(float speed, float damage, String sprite, BulletBehavior... behaviors) {
        super(speed, damage, sprite);
        if (behaviors != null) behavior(behaviors);
    }

    public NHBasicBulletType(float damage, String sprite, BulletBehavior... behaviors) {
        super(1f, damage, sprite);
        if (behaviors != null) behavior(behaviors);
    }

    public NHBasicBulletType behavior(BulletBehavior... behaviors) {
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
    public NHBasicBulletType copy() {
        NHBasicBulletType copy = (NHBasicBulletType) super.copy();
        copy.forwarder = forwarder.copy();
        return copy;
    }

    @Override
    public void init(Bullet b) {
        super.init(b);
        forwarder.init(this, b);
    }

    @Override
    public void update(Bullet b) {
        forwarder.preUpdate(this, b);
        super.update(b);
        forwarder.update(this, b);
    }

    @Override
    public void draw(Bullet b) {
        if (!forwarder.replaceDraw()) super.draw(b);
        forwarder.draw(this, b);
    }

    @Override
    public void updateTrail(Bullet b) {
        if (!forwarder.replaceTrail()) {
            super.updateTrail(b);
        }
        forwarder.updateTrail(this, b);
    }

    @Override
    public void drawTrail(Bullet b) {
        if (!forwarder.replaceTrail()) {
            super.drawTrail(b);
        }
        forwarder.drawTrail(this, b);
    }

    @Override
    public void updateTrailEffects(Bullet b) {
        if (!forwarder.replaceTrailEffects()) super.updateTrailEffects(b);
    }

    @Override
    public void hit(Bullet b, float x, float y) {
        if (!forwarder.preHit(this, b, x, y)) super.hit(b, x, y);
        forwarder.hit(this, b, x, y);
    }

    @Override
    public void hitEntity(Bullet b, Hitboxc entity, float health) {
        if (!forwarder.hitEntity(this, b, entity, health)) {
            super.hitEntity(b, entity, health);
        }
        forwarder.afterHitEntity(this, b, entity, health);
    }

    @Override
    public void createSplashDamage(Bullet b, float x, float y) {
        if (!forwarder.createSplash(this, b, x, y)) {
            super.createSplashDamage(b, x, y);
        }
    }

    @Override
    public void despawned(Bullet b) {
        forwarder.despawned(this, b);
        super.despawned(b);
    }

    @Override
    public void removed(Bullet b) {
        forwarder.removed(this, b);
        super.removed(b);
        BulletData.clearAll(b);
    }

    @Override
    public float estimateDPS() {
        return forwarder.estimateDPS(this, super.estimateDPS());
    }

    @Override
    protected float calculateRange() {
        return forwarder.calculateRange(this, super.calculateRange());
    }
}
