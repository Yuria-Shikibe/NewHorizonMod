package newhorizon.expand.bullets;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Hitboxc;

public interface BulletBehavior {
    BulletBehavior NONE = new BulletBehavior() {};
    BulletBehavior EMPTY_RENDER = new BulletBehavior() {
        @Override
        public boolean replaceDraw() {
            return true;
        }
    };

    default BulletBehavior copy() {
        return this;
    }

    default int order() {
        return 0;
    }

    default boolean ownsBulletData() {
        return false;
    }

    default boolean replaceTrail() {
        return false;
    }

    default boolean replaceTrailEffects() {
        return false;
    }

    default boolean replaceUpdate() {
        return false;
    }

    default boolean replaceDraw() {
        return false;
    }

    default boolean replaceInit() {
        return false;
    }

    default boolean replaceRemoved() {
        return false;
    }

    default boolean replaceDespawn() {
        return false;
    }

    default void attach(BulletType type) {
    }

    default void load(BulletType type) {
    }

    default void init(BulletType type, Bullet b) {
    }

    default void preUpdate(BulletType type, Bullet b) {
    }

    default void update(BulletType type, Bullet b) {
    }

    default void draw(BulletType type, Bullet b) {
    }

    default void drawBullet(BulletType type, Bullet b) {
    }

    default boolean drawsTrail() {
        return false;
    }

    default void updateTrail(BulletType type, Bullet b) {
    }

    default void drawTrail(BulletType type, Bullet b) {
    }

    default boolean preHit(BulletType type, Bullet b, float x, float y) {
        return false;
    }

    default void hit(BulletType type, Bullet b, float x, float y) {
    }

    default void hit(BulletType type, Bullet b, float x, float y, boolean createFrags) {
        hit(type, b, x, y);
    }

    default void hitTile(BulletType type, Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
    }

    default boolean hitEntity(BulletType type, Bullet b, Hitboxc entity, float health) {
        return false;
    }

    default void afterHitEntity(BulletType type, Bullet b, Hitboxc entity, float health) {
    }

    default boolean createSplash(BulletType type, Bullet b, float x, float y) {
        return false;
    }

    default boolean replaceTestCollision() {
        return false;
    }

    default boolean testCollision(BulletType type, Bullet bullet, Building tile) {
        return true;
    }

    default boolean handlePierce(BulletType type, Bullet b, float initialHealth, float x, float y) {
        return false;
    }

    default void despawned(BulletType type, Bullet b) {
    }

    default void removed(BulletType type, Bullet b) {
    }

    default float calculateRange(BulletType type) {
        return -1f;
    }

    default float estimateDPS(BulletType type, float base) {
        return -1f;
    }

    default float continuousDamage(BulletType type) {
        return -1f;
    }

    default <T extends BulletBehavior> T find(Class<T> type) {
        return type.isInstance(this) ? type.cast(this) : null;
    }
}
