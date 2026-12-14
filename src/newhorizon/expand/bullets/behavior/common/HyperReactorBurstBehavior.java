package newhorizon.expand.bullets.behavior.common;

import arc.graphics.Color;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Units;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import newhorizon.content.FxPresets;
import newhorizon.content.bullets.TurretBullets;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.func.NHFunc;
import newhorizon.util.game.PosLightning;

public class HyperReactorBurstBehavior implements BulletBehavior {
    public float lightningRange;
    public float attract;
    public float size;
    public float explosionRadius;
    public float baseExplosiveness;
    public float minVelScl;
    public float maxVelScl;
    public float minTimeScl;
    public float maxTimeScl;
    public int subNum;
    public int subNumRand;
    public int updateLightning;
    public int updateLightningRand;
    public Color effectColor;
    public Effect updateEffect1;
    public Effect updateEffect2;

    @Override
    public HyperReactorBurstBehavior copy() {
        HyperReactorBurstBehavior copy = new HyperReactorBurstBehavior();
        copy.lightningRange = lightningRange;
        copy.attract = attract;
        copy.size = size;
        copy.explosionRadius = explosionRadius;
        copy.baseExplosiveness = baseExplosiveness;
        copy.minVelScl = minVelScl;
        copy.maxVelScl = maxVelScl;
        copy.minTimeScl = minTimeScl;
        copy.maxTimeScl = maxTimeScl;
        copy.subNum = subNum;
        copy.subNumRand = subNumRand;
        copy.updateLightning = updateLightning;
        copy.updateLightningRand = updateLightningRand;
        copy.effectColor = effectColor;
        copy.updateEffect1 = updateEffect1;
        copy.updateEffect2 = updateEffect2;
        return copy;
    }

    @Override
    public int order() {
        return 300;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        Units.nearby(Tmp.r1.setCenter(b.x, b.y).setSize(lightningRange * 4f), unit -> {
            unit.impulse(Tmp.v3.set(unit).sub(b.x, b.y).nor().scl(b.dst(unit) * unit.mass() / 160f));
        });
    }

    @Override
    public void update(BulletType type, Bullet b) {
        Units.nearby(Tmp.r1.setCenter(b.x, b.y).setSize(lightningRange * 3f), unit -> {
            unit.impulse(Tmp.v3.set(unit).sub(b.x, b.y).nor().scl(-attract * 100f));
        });

        if (Mathf.chanceDelta((b.fin() * 3f + 1f) / 4f * 0.65f)) {
            NHFunc.randFadeLightningEffect(b.x, b.y, lightningRange * 1.5f, Mathf.random(12f, 20f), type.lightningColor, Mathf.chance(0.5));
        }

        if (Mathf.chanceDelta(0.2f)) {
            updateEffect2.at(b.x + Mathf.range(size * Vars.tilesize * 0.75f), b.y + Mathf.range(size * Vars.tilesize * 0.75f));
        }

        if (Mathf.chanceDelta(0.075f)) {
            updateEffect1.at(b.x + Mathf.range(size * Vars.tilesize), b.y + Mathf.range(size * Vars.tilesize));
        }

        Effect.shake(10f, 30f, b);

        if (b.timer(3, 8)) {
            PosLightning.createRange(b, b, Team.derelict, lightningRange * 2f, 255, effectColor, true, type.lightningDamage,
                    subNum + Mathf.random(subNumRand), PosLightning.WIDTH, updateLightning + Mathf.random(updateLightningRand), point -> {
                        FxPresets.lightningHitSmall.at(point);
                        Damage.damage(point.getX(), point.getY(), type.splashDamageRadius, type.splashDamage);
                    });
        }

        if (b.timer(4, 5)) {
            float range = size * Vars.tilesize / 1.5f;
            FxPresets.hyperExplode.at(b.x + Mathf.range(range), b.y + Mathf.range(range), effectColor);
            Sounds.explosion.at(b);
            TurretBullets.hyperBlast.create(b, Team.derelict, b.x, b.y, Mathf.random(360f),
                    TurretBullets.hyperBlast.damage * baseExplosiveness, Mathf.random(minVelScl, maxVelScl),
                    Mathf.random(minTimeScl, maxTimeScl), new Object());
        }

        if (b.timer(5, 8)) {
            float range = size * Vars.tilesize / 1.5f;
            FxPresets.hitSparkLarge.at(b.x + Mathf.range(range), b.y + Mathf.range(range), effectColor);
            TurretBullets.hyperBlast_linker.create(b, Team.derelict, b.x, b.y, Mathf.random(360f),
                    TurretBullets.hyperBlast.damage * baseExplosiveness, Mathf.random(minVelScl, maxVelScl),
                    Mathf.random(minTimeScl, maxTimeScl), new Object());
        }
    }

    @Override
    public void despawned(BulletType type, Bullet b) {
        Units.nearby(Tmp.r1.setCenter(b.x, b.y).setSize(lightningRange * 4f), unit -> {
            unit.vel.set(Tmp.v1.set(unit).sub(b).nor().scl(6f));
            unit.kill();
        });

        for (int i = 0; i < 7; i++) {
            arc.util.Time.run(Mathf.random(80f), () -> {
                FxPresets.hyperExplode.at(b.x + Mathf.range(size * Vars.tilesize), b.y + Mathf.range(size * Vars.tilesize), effectColor);
                FxPresets.hyperCloud.at(b.x + Mathf.range(size * Vars.tilesize), b.y + Mathf.range(size * Vars.tilesize), effectColor);
                FxPresets.circle.at(b.x + Mathf.range(size * Vars.tilesize), b.y + Mathf.range(size * Vars.tilesize), explosionRadius, effectColor);
            });
        }
    }
}
