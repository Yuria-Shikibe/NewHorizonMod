package newhorizon.expand.bullets.behavior.common;

import arc.graphics.Color;
import arc.math.Mathf;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Pal;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.entities.UltFire;

public class FireSprayBehavior implements BulletBehavior {
    public Color colorFrom = Pal.lightFlame, colorMid = Pal.darkFlame, colorTo = Color.gray;
    public float radius = 3f;
    public float velMin = 0.6f, velMax = 2.6f;
    public float fireTrailChance = 0.04f;
    public Effect trailEffect2 = Fx.ballfire;
    public float fireEffectChance = 0.1f, fireEffectChance2 = 0.1f;

    public FireSprayBehavior() {
    }

    @Override
    public FireSprayBehavior copy() {
        FireSprayBehavior copy = new FireSprayBehavior();
        copy.colorFrom = colorFrom;
        copy.colorMid = colorMid;
        copy.colorTo = colorTo;
        copy.radius = radius;
        copy.velMin = velMin;
        copy.velMax = velMax;
        copy.fireTrailChance = fireTrailChance;
        copy.trailEffect2 = trailEffect2;
        copy.fireEffectChance = fireEffectChance;
        copy.fireEffectChance2 = fireEffectChance2;
        return copy;
    }

    @Override
    public int order() {
        return 120;
    }

    @Override
    public void attach(BulletType type) {
        type.pierce = true;
        type.collidesTiles = false;
        type.collides = false;
        type.drag = 0.03f;
        type.hitEffect = Fx.none;
        type.despawnEffect = Fx.none;
        type.trailEffect = Fx.fireballsmoke;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        b.vel.setLength(Mathf.random(velMin, velMax));
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (Mathf.chanceDelta(fireTrailChance)) {
            UltFire.create(b.tileOn());
        }
        if (Mathf.chanceDelta(fireEffectChance)) {
            type.trailEffect.at(b.x, b.y);
        }
        if (Mathf.chanceDelta(fireEffectChance2)) {
            trailEffect2.at(b.x, b.y);
        }
    }
}
