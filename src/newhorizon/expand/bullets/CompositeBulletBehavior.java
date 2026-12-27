package newhorizon.expand.bullets;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Hitboxc;

import java.util.Arrays;
import java.util.Comparator;

public final class CompositeBulletBehavior implements BulletBehavior {
    private final BulletBehavior[] behaviors;

    public CompositeBulletBehavior(BulletBehavior... behaviors) {
        this.behaviors = Arrays.stream(behaviors)
                .filter(behavior -> behavior != null && behavior != BulletBehavior.NONE)
                .sorted(Comparator.comparingInt(BulletBehavior::order))
                .toArray(BulletBehavior[]::new);

        for (BulletBehavior behavior : this.behaviors) {
            BulletData.register(behavior);
        }
    }

    @Override
    public BulletBehavior copy() {
        BulletBehavior[] copies = new BulletBehavior[behaviors.length];
        for (int i = 0; i < behaviors.length; i++) {
            copies[i] = behaviors[i].copy();
        }
        return new CompositeBulletBehavior(copies);
    }

    @Override
    public boolean ownsBulletData() {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.ownsBulletData()) return true;
        }
        return false;
    }

    @Override
    public boolean replaceTrail() {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.replaceTrail()) return true;
        }
        return false;
    }

    @Override
    public boolean drawsTrail() {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.drawsTrail()) return true;
        }
        return false;
    }

    @Override
    public boolean replaceTrailEffects() {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.replaceTrailEffects()) return true;
        }
        return false;
    }

    @Override
    public boolean replaceUpdate() {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.replaceUpdate()) return true;
        }
        return false;
    }

    @Override
    public boolean replaceDraw() {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.replaceDraw()) return true;
        }
        return false;
    }

    @Override
    public boolean replaceInit() {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.replaceInit()) return true;
        }
        return false;
    }

    @Override
    public boolean replaceRemoved() {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.replaceRemoved()) return true;
        }
        return false;
    }

    @Override
    public boolean replaceDespawn() {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.replaceDespawn()) return true;
        }
        return false;
    }

    @Override
    public void attach(BulletType type) {
        for (BulletBehavior behavior : behaviors) behavior.attach(type);
    }

    @Override
    public void load(BulletType type) {
        for (BulletBehavior behavior : behaviors) behavior.load(type);
    }

    @Override
    public void init(BulletType type, Bullet b) {
        for (BulletBehavior behavior : behaviors) behavior.init(type, b);
    }

    @Override
    public void preUpdate(BulletType type, Bullet b) {
        for (BulletBehavior behavior : behaviors) behavior.preUpdate(type, b);
    }

    @Override
    public void update(BulletType type, Bullet b) {
        for (BulletBehavior behavior : behaviors) behavior.update(type, b);
    }

    @Override
    public void draw(BulletType type, Bullet b) {
        drawBehaviors(type, b);
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        drawBehaviors(type, b);
    }

    private void drawBehaviors(BulletType type, Bullet b) {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.replaceDraw()) {
                behavior.drawBullet(type, b);
            } else {
                behavior.draw(type, b);
            }
        }
    }

    @Override
    public void updateTrail(BulletType type, Bullet b) {
        for (BulletBehavior behavior : behaviors) behavior.updateTrail(type, b);
    }

    @Override
    public void drawTrail(BulletType type, Bullet b) {
        for (BulletBehavior behavior : behaviors) behavior.drawTrail(type, b);
    }

    @Override
    public boolean preHit(BulletType type, Bullet b, float x, float y) {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.preHit(type, b, x, y)) return true;
        }
        return false;
    }

    @Override
    public void hit(BulletType type, Bullet b, float x, float y) {
        for (BulletBehavior behavior : behaviors) behavior.hit(type, b, x, y);
    }

    @Override
    public void hit(BulletType type, Bullet b, float x, float y, boolean createFrags) {
        for (BulletBehavior behavior : behaviors) behavior.hit(type, b, x, y, createFrags);
    }

    @Override
    public void hitTile(BulletType type, Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
        for (BulletBehavior behavior : behaviors) behavior.hitTile(type, b, build, x, y, initialHealth, direct);
    }

    @Override
    public boolean hitEntity(BulletType type, Bullet b, Hitboxc entity, float health) {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.hitEntity(type, b, entity, health)) return true;
        }
        return false;
    }

    @Override
    public void afterHitEntity(BulletType type, Bullet b, Hitboxc entity, float health) {
        for (BulletBehavior behavior : behaviors) behavior.afterHitEntity(type, b, entity, health);
    }

    @Override
    public boolean createSplash(BulletType type, Bullet b, float x, float y) {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.createSplash(type, b, x, y)) return true;
        }
        return false;
    }

    @Override
    public boolean replaceTestCollision() {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.replaceTestCollision()) return true;
        }
        return false;
    }

    @Override
    public boolean testCollision(BulletType type, Bullet bullet, Building tile) {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.replaceTestCollision()) return behavior.testCollision(type, bullet, tile);
        }
        return true;
    }

    @Override
    public boolean handlePierce(BulletType type, Bullet b, float initialHealth, float x, float y) {
        for (BulletBehavior behavior : behaviors) {
            if (behavior.handlePierce(type, b, initialHealth, x, y)) return true;
        }
        return false;
    }

    @Override
    public void despawned(BulletType type, Bullet b) {
        for (BulletBehavior behavior : behaviors) behavior.despawned(type, b);
    }

    @Override
    public void removed(BulletType type, Bullet b) {
        for (BulletBehavior behavior : behaviors) behavior.removed(type, b);
    }

    @Override
    public float calculateRange(BulletType type) {
        for (BulletBehavior behavior : behaviors) {
            float range = behavior.calculateRange(type);
            if (range >= 0f) return range;
        }
        return -1f;
    }

    @Override
    public float estimateDPS(BulletType type, float base) {
        for (BulletBehavior behavior : behaviors) {
            float dps = behavior.estimateDPS(type, base);
            if (dps >= 0f) return dps;
        }
        return -1f;
    }

    @Override
    public float continuousDamage(BulletType type) {
        for (BulletBehavior behavior : behaviors) {
            float damage = behavior.continuousDamage(type);
            if (damage >= 0f) return damage;
        }
        return -1f;
    }

    @Override
    public <T extends BulletBehavior> T find(Class<T> type) {
        for (BulletBehavior behavior : behaviors) {
            T found = behavior.find(type);
            if (found != null) return found;
        }
        return null;
    }
}
