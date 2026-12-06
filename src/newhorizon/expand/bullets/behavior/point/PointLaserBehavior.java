package newhorizon.expand.bullets.behavior.point;

import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.PointLaserBulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;

public class PointLaserBehavior implements BulletBehavior {
    @Override
    public boolean replaceUpdate() {
        return true;
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (!(type instanceof PointLaserBulletType laser)) return;
        updateLaser(laser, b, true);
    }

    protected void updateLaser(PointLaserBulletType laser, Bullet b, boolean beamEffects) {
        laser.updateTrail(b);
        laser.updateTrailEffects(b);
        laser.updateBulletInterval(b);

        if (b.timer.get(0, laser.damageInterval)) {
            float baseDamage = b.damage;
            b.damage = baseDamage * damageMultiplier(b);
            Damage.collidePoint(b, b.team, laser.hitEffect, b.aimX, b.aimY);
            b.damage = baseDamage;
        }

        if (beamEffects && b.timer.get(1, laser.beamEffectInterval)) {
            laser.beamEffect.at(b.aimX, b.aimY, laser.beamEffectSize * b.fslope(), laser.hitColor);
        }

        if (beamEffects && laser.shake > 0f) {
            Effect.shake(laser.shake, laser.shake, b);
        }
    }

    public float damageMultiplier(Bullet b) {
        return 1f;
    }
}
