package newhorizon.expand.bullets.behavior.common;

import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.content.StatusEffects;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Units;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import mindustry.gen.Teamc;
import newhorizon.NHSetting;
import newhorizon.content.FxPresets;
import newhorizon.content.NHSounds;
import newhorizon.content.NHStatusEffects;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.game.PosLightning;

public class CollapserAuraBehavior implements BulletBehavior {
    public float auraRadius = 120f;
    public float targetInterval = 12f;
    public int maxTargets = 15;

    private final Seq<Teamc> targetScratch = new Seq<>();

    @Override
    public CollapserAuraBehavior copy() {
        CollapserAuraBehavior copy = new CollapserAuraBehavior();
        copy.auraRadius = auraRadius;
        copy.targetInterval = targetInterval;
        copy.maxTargets = maxTargets;
        return copy;
    }

    @Override
    public int order() {
        return 300;
    }

    @Override
    public void update(BulletType type, Bullet b) {
        Effect.shake(8f * b.fin(), 6f, b);

        if (b.timer(1, targetInterval)) {
            targetScratch.clear();

            Units.nearbyEnemies(b.team, b.x, b.y, auraRadius * 2.5f * (1f + b.fin()) / 2f, targetScratch::add);
            Units.nearbyBuildings(b.x, b.y, auraRadius * 2.5f * (1f + b.fin()) / 2f, build -> {
                if (build.team != b.team) targetScratch.add(build);
            });

            targetScratch.shuffle();
            targetScratch.truncate(maxTargets);

            for (Teamc target : targetScratch) {
                PosLightning.create(b, b.team, b, target, type.lightningColor, false, type.lightningDamage,
                        5 + Mathf.random(5), PosLightning.WIDTH, 1,
                        p -> FxPresets.lightningHitSmall.at(p.getX(), p.getY(), 0f, type.lightningColor));
            }
        }

        if (NHSetting.enableDetails() && b.lifetime() - b.time() > FxPresets.chainLightningFadeReversed.lifetime) {
            for (int i = 0; i < 2; i++) {
                if (Mathf.chanceDelta(0.2f * Mathf.curve(b.fin(), 0f, 0.8f))) {
                    for (int j : Mathf.signs) {
                        Sounds.shootArc.at(b.x, b.y, 1f, 0.3f);
                        Vec2 v = Tmp.v6.rnd(auraRadius / 2f + Mathf.random(auraRadius * 2f)
                                * (1f + Mathf.curve(b.fin(), 0f, 0.9f)) / 1.5f).add(b);
                        (j > 0 ? FxPresets.chainLightningFade : FxPresets.chainLightningFadeReversed)
                                .at(v.x, v.y, 12f, type.hitColor, b);
                    }
                }
            }
        }

        if (b.fin() > 0.05f && Mathf.chanceDelta(b.fin() * 0.3f + 0.02f)) {
            NHSounds.shootBlaster1.at(b.x, b.y, 1f, 0.3f);
            Tmp.v1.rnd(auraRadius / 4f * b.fin());
            FxPresets.shuttleLerp.at(b.x + Tmp.v1.x, b.y + Tmp.v1.y, Tmp.v1.angle(), type.hitColor,
                    Mathf.random(auraRadius, auraRadius * 3f) * (Mathf.curve(b.fin(Interp.pow2In), 0f, 0.7f) + 2f) / 3f);
        }
    }

    @Override
    public void despawned(BulletType type, Bullet b) {
        Vec2 position = new Vec2().set(b);
        float damageMultiplier = b.damageMultiplier();
        Team team = b.team;

        for (int i = 0; i < type.splashDamageRadius / (mindustry.Vars.tilesize * 3.5f); i++) {
            int index = i;
            Time.run(i * type.despawnEffect.lifetime / (type.splashDamageRadius / (mindustry.Vars.tilesize * 2f)), () -> {
                Damage.damage(team, position.x, position.y, mindustry.Vars.tilesize * (index + 6),
                        type.splashDamage * damageMultiplier, true);
            });
        }

        Units.nearby(team, position.x, position.y, type.splashDamageRadius * 2f, unit -> {
            unit.heal((1f - unit.healthf()) / 3f * unit.maxHealth());
            unit.apply(StatusEffects.overclock, 360f);
        });

        Units.nearbyEnemies(team, position.x, position.y, type.splashDamageRadius * 2f, unit -> {
            unit.apply(NHStatusEffects.scannerDown, 600f);
        });

        if (!NHSetting.enableDetails()) return;

        float spacing = 2.5f;
        for (int i = 0; i < (type.despawnEffect.lifetime - FxPresets.chainLightningFadeReversed.lifetime) / spacing; i++) {
            Time.run(i * spacing, () -> {
                for (int j : Mathf.signs) {
                    Vec2 v = Tmp.v6.rnd(auraRadius * 2f + Mathf.random(auraRadius * 4f)).add(position);
                    (j > 0 ? FxPresets.chainLightningFade : FxPresets.chainLightningFadeReversed)
                            .at(v.x, v.y, 12f, type.hitColor, position);
                }
            });
        }
    }
}
