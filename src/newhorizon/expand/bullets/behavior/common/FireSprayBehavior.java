package newhorizon.expand.bullets.behavior.common;

import arc.math.Mathf;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.FireBulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.entities.UltFire;

public class FireSprayBehavior implements BulletBehavior {
    @Override
    public FireSprayBehavior copy() {
        return new FireSprayBehavior();
    }

    @Override
    public int order() {
        return 120;
    }

    @Override
    public boolean replaceUpdate() {
        return true;
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (!(type instanceof FireBulletType fire)) return;

        if (Mathf.chanceDelta(fire.fireTrailChance)) {
            UltFire.create(b.tileOn());
        }
        if (Mathf.chanceDelta(fire.fireEffectChance)) {
            fire.trailEffect.at(b.x, b.y);
        }
        if (Mathf.chanceDelta(fire.fireEffectChance2)) {
            fire.trailEffect2.at(b.x, b.y);
        }
    }
}
