package newhorizon.expand.bullets.behavior.common;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.entities.UltFire;

public class UltFireSpreadBehavior implements BulletBehavior {
    public float range = 12f;
    public float chance = 0.05f;
    public boolean onHit = true;
    public boolean onHitTile = false;
    public boolean onDespawn = false;

    public UltFireSpreadBehavior() {
    }

    public UltFireSpreadBehavior(float range, float chance) {
        this.range = range;
        this.chance = chance;
    }

    @Override
    public UltFireSpreadBehavior copy() {
        UltFireSpreadBehavior copy = new UltFireSpreadBehavior(range, chance);
        copy.onHit = onHit;
        copy.onHitTile = onHitTile;
        copy.onDespawn = onDespawn;
        return copy;
    }

    @Override
    public int order() {
        return 250;
    }

    protected void spread(Bullet b) {
        if (chance > 0f) UltFire.createChance(b, range, chance);
    }

    @Override
    public void hit(BulletType type, Bullet b, float x, float y) {
        if (onHit) spread(b);
    }

    @Override
    public void hitTile(BulletType type, Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
        if (onHitTile) spread(b);
    }

    @Override
    public void despawned(BulletType type, Bullet b) {
        if (onDespawn) spread(b);
    }
}
