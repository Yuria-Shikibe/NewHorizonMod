package newhorizon.expand.bullets.type;

import mindustry.content.Fx;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Hitboxc;
import newhorizon.expand.bullets.BehaviorForwarder;
import newhorizon.expand.bullets.BehaviorHolder;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.BulletData;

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
        if (!forwarder.replaceUpdate()) super.update(b);
        forwarder.update(this, b);
    }

    @Override
    public void draw(Bullet b) {
        if (forwarder.replaceDraw()) {
            if (!forwarder.drawsTrail()) drawTrail(b);
        } else {
            super.draw(b);
        }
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
        hit(b, x, y, true);
    }

    @Override
    public void hit(Bullet b, float x, float y, boolean createFrags) {
        if (!forwarder.preHit(this, b, x, y)) super.hit(b, x, y, createFrags);
        forwarder.hit(this, b, x, y, createFrags);
    }

    @Override
    public void handlePierce(Bullet b, float initialHealth, float x, float y) {
        if (!forwarder.handlePierce(this, b, initialHealth, x, y)) {
            super.handlePierce(b, initialHealth, x, y);
        }
    }

    @Override
    public boolean testCollision(Bullet bullet, Building tile) {
        if (forwarder.replaceTestCollision()) return forwarder.testCollision(this, bullet, tile);
        return super.testCollision(bullet, tile);
    }

    @Override
    public void hitTile(Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
        super.hitTile(b, build, x, y, initialHealth, direct);
        forwarder.hitTile(this, b, build, x, y, initialHealth, direct);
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
        if (!forwarder.replaceDespawn()) super.despawned(b);
    }

    @Override
    public void removed(Bullet b) {
        forwarder.removed(this, b);
        if (!forwarder.replaceRemoved()) super.removed(b);
        BulletData.clearAll(b);
    }

    @Override
    public float estimateDPS() {
        return forwarder.estimateDPS(this, super.estimateDPS());
    }

    @Override
    public float continuousDamage() {
        return forwarder.continuousDamage(this, super.continuousDamage());
    }

    @Override
    protected float calculateRange() {
        return forwarder.calculateRange(this, super.calculateRange());
    }

    public NHBasicBulletType effect(float lifetime) {
        this.lifetime = lifetime;
        speed = 0.0001f;
        hittable = false;
        despawnEffect = hitEffect = shootEffect = smokeEffect = trailEffect = Fx.none;
        absorbable = collides = collidesAir = collidesGround = collidesTeam = collidesTiles = collideFloor = collideTerrain = false;
        hitSize = 0f;
        drawSize = 120f;
        behavior(BulletBehavior.EMPTY_RENDER);
        return this;
    }
}
