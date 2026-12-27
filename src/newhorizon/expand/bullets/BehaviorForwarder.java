package newhorizon.expand.bullets;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Hitboxc;

public final class BehaviorForwarder {
    private BulletBehavior behavior = BulletBehavior.NONE;

    public BehaviorForwarder set(BulletBehavior... behaviors) {
        if (behaviors == null || behaviors.length == 0) {
            behavior = BulletBehavior.NONE;
        } else if (behaviors.length == 1) {
            behavior = behaviors[0] == null ? BulletBehavior.NONE : behaviors[0];
            BulletData.register(behavior);
        } else {
            behavior = new CompositeBulletBehavior(behaviors);
        }
        return this;
    }

    public BehaviorForwarder add(BulletBehavior... behaviors) {
        if (behaviors == null || behaviors.length == 0) return this;
        if (behavior == BulletBehavior.NONE) return set(behaviors);

        BulletBehavior[] combined = new BulletBehavior[behaviors.length + 1];
        combined[0] = behavior;
        System.arraycopy(behaviors, 0, combined, 1, behaviors.length);
        return set(combined);
    }

    public BulletBehavior behavior() {
        return behavior;
    }

    public BehaviorForwarder copy() {
        BehaviorForwarder copy = new BehaviorForwarder();
        copy.behavior = behavior.copy();
        return copy;
    }

    public <T extends BulletBehavior> T find(Class<T> type) {
        return behavior.find(type);
    }

    public void attach(BulletType type) {
        behavior.attach(type);
    }

    public void load(BulletType type) {
        behavior.load(type);
    }

    public void init(BulletType type, Bullet b) {
        behavior.init(type, b);
    }

    public void preUpdate(BulletType type, Bullet b) {
        behavior.preUpdate(type, b);
    }

    public void update(BulletType type, Bullet b) {
        behavior.update(type, b);
    }

    public void draw(BulletType type, Bullet b) {
        if (behavior.replaceDraw()) {
            behavior.drawBullet(type, b);
        } else {
            behavior.draw(type, b);
        }
    }

    public boolean replaceTrail() {
        return behavior.replaceTrail();
    }

    public boolean drawsTrail() {
        return behavior.drawsTrail();
    }

    public boolean replaceTrailEffects() {
        return behavior.replaceTrailEffects();
    }

    public boolean replaceUpdate() {
        return behavior.replaceUpdate();
    }

    public boolean replaceDraw() {
        return behavior.replaceDraw();
    }

    public boolean replaceInit() {
        return behavior.replaceInit();
    }

    public boolean replaceRemoved() {
        return behavior.replaceRemoved();
    }

    public boolean replaceDespawn() {
        return behavior.replaceDespawn();
    }

    public void updateTrail(BulletType type, Bullet b) {
        behavior.updateTrail(type, b);
    }

    public void drawTrail(BulletType type, Bullet b) {
        behavior.drawTrail(type, b);
    }

    public boolean preHit(BulletType type, Bullet b, float x, float y) {
        return behavior.preHit(type, b, x, y);
    }

    public void hit(BulletType type, Bullet b, float x, float y) {
        behavior.hit(type, b, x, y);
    }

    public void hit(BulletType type, Bullet b, float x, float y, boolean createFrags) {
        behavior.hit(type, b, x, y, createFrags);
    }

    public void hitTile(BulletType type, Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
        behavior.hitTile(type, b, build, x, y, initialHealth, direct);
    }

    public boolean hitEntity(BulletType type, Bullet b, Hitboxc entity, float health) {
        return behavior.hitEntity(type, b, entity, health);
    }

    public void afterHitEntity(BulletType type, Bullet b, Hitboxc entity, float health) {
        behavior.afterHitEntity(type, b, entity, health);
    }

    public boolean createSplash(BulletType type, Bullet b, float x, float y) {
        return behavior.createSplash(type, b, x, y);
    }

    public boolean replaceTestCollision() {
        return behavior.replaceTestCollision();
    }

    public boolean testCollision(BulletType type, Bullet bullet, Building tile) {
        return behavior.testCollision(type, bullet, tile);
    }

    public boolean handlePierce(BulletType type, Bullet b, float initialHealth, float x, float y) {
        return behavior.handlePierce(type, b, initialHealth, x, y);
    }

    public void despawned(BulletType type, Bullet b) {
        behavior.despawned(type, b);
    }

    public void removed(BulletType type, Bullet b) {
        behavior.removed(type, b);
    }

    public float calculateRange(BulletType type, float fallback) {
        float range = behavior.calculateRange(type);
        return range >= 0f ? range : fallback;
    }

    public float estimateDPS(BulletType type, float fallback) {
        float dps = behavior.estimateDPS(type, fallback);
        return dps >= 0f ? dps : fallback;
    }

    public float continuousDamage(BulletType type, float fallback) {
        float damage = behavior.continuousDamage(type);
        return damage >= 0f ? damage : fallback;
    }
}
