package newhorizon.expand.bullets.behavior.common;

import arc.util.Time;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;

public class FragHitBehavior extends FragBehavior {
    public boolean fragOnHit = true;
    public boolean fragOnDespawn = true;
    public boolean delayFrags = false;
    public boolean despawnOnlyIfNoFrags = true;
    public int pierceFragCap = -1;

    public FragHitBehavior() {
        fragBullets = 9;
        fragRandomSpread = 360f;
        fragOffsetMin = 1f;
        fragOffsetMax = 7f;
        fragVelocityMin = 0.2f;
        fragVelocityMax = 1f;
        targetMode = TargetMode.EVENT;
    }

    @Override
    public FragHitBehavior copy() {
        FragHitBehavior copy = new FragHitBehavior();
        copyFragConfig(copy);
        copy.fragOnHit = fragOnHit;
        copy.fragOnDespawn = fragOnDespawn;
        copy.delayFrags = delayFrags;
        copy.despawnOnlyIfNoFrags = despawnOnlyIfNoFrags;
        copy.pierceFragCap = pierceFragCap;
        return copy;
    }

    @Override
    public void hit(BulletType type, Bullet b, float x, float y) {
        if (!fragOnHit) return;

        if (delayFrags) {
            Time.run(0f, () -> trySpawn(b, x, y));
        } else {
            trySpawn(b, x, y);
        }
    }

    @Override
    public void despawned(BulletType type, Bullet b) {
        if (!fragOnDespawn) return;
        if (despawnOnlyIfNoFrags && b.frags > 0) return;

        trySpawn(b, b.x, b.y);
    }

    protected boolean trySpawn(Bullet b, float x, float y) {
        if (pierceFragCap >= 0 && b.frags >= pierceFragCap) return false;

        boolean spawned = spawnFrags(b, x, y, b.rotation());
        if (spawned) b.frags++;
        return spawned;
    }

    @Override
    public float estimateDPS(BulletType type, float base) {
        return fragBullet != null && fragBullet != type
                ? base + fragBullet.estimateDPS() * fragBullets / 2f
                : base;
    }
}
