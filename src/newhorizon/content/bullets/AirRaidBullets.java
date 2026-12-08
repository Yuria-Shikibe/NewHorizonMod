package newhorizon.content.bullets;


import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Interp;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.entities.*;
import mindustry.entities.abilities.MoveEffectAbility;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.UnitType;
import mindustry.type.Weapon;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.config.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.units.AdaptedMissileUnitType;
import newhorizon.util.graphic.OptionalMultiEffect;
import newhorizon.content.NHBullets;
import newhorizon.content.NHColor;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.content.NHStatusEffects;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.*;

public class AirRaidBullets {
    public static UnitType endOfEra_airRaidMissile;

    public static BulletType airRaider_bomb;

    public static void load() {
        airRaider_bomb = new NHBasicBulletType(18f, 800f, NHBullets.STRIKE) {{
            behavior(
                    new TrailConfig() {{
                        trailLength = 14;
                        trailColor = NHColor.darkEnrColor;
                        trailChance = 0.075f;
                        trailEffect = FxPresets.polyTrail;
                        trailParam = 6;
                    }},
                    new DrawConfig() {{
                        backColor = NHColor.darkEnrColor;
                        frontColor = Color.white;
                        width = 20f;
                        height = 66f;
                        shrinkX = 0f;
                        shrinkY = 0f;
                        sprite = NHBullets.STRIKE;
                    }},
                    new LightRenderConfig() {{
                        drawSize = 120f;
                        lightColor = NHColor.darkEnrColor;
                    }},
                    new LightningConfig() {{
                        lightningColor = NHColor.darkEnrColor;
                        lightning = 3;
                        lightningCone = 360;
                        lightningLengthRand = 20;
                        lightningLength = 20;
                        lightningDamage = 800f;
                    }},
                    new SoundConfig() {{
                        hitSound = Sounds.explosion;
                    }},
                    new CollideConfig() {{
                        collides = false;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 120f;
                        scaleLife = true;
                    }},
                    new ImpactConfig() {{
                        hitShake = 16f;
                        despawnShake = 16f;
                    }},
                    new SplashConfig() {{
                        splashDamage = 800f;
                        splashDamageRadius = 100f;
                    }},
                    new EffectConfig() {{
                        hitEffect = new OptionalMultiEffect(
                                FxPresets.largeDarkEnergyHit,
                                FxBuilder.square(NHColor.darkEnrColor, 100f, 3, 80f, 8f),
                                FxPresets.largeDarkEnergyHitCircle
                        );
                        despawnEffect = FxBuilder.instHit(NHColor.darkEnrColor, 4, 180f);
                        shootEffect = FxBuilder.instShoot(NHColor.darkEnrColor, Color.white);
                        smokeEffect = FxBuilder.square(NHColor.darkEnrColor, 50f, 3, 80f, 5f);
                    }}
            );
        }};

        endOfEra_airRaidMissile = new AdaptedMissileUnitType("air-raid-missile") {{
            speed = 10f;
            accel = 0.32f;
            drag /= 2;

            lifetime = 60f * 1.8f;

            targetPriority = 0f;

            rotateSpeed = 3.5f;
            baseRotateSpeed = 3.5f;

            armor = 10;

            outlineColor = Pal.darkOutline;
            health = 4000;
            homingDelay = 17f;
            lowAltitude = true;
            engineSize = 2.75f;
            engineOffset = 23f;
            engineColor = trailColor = NHColor.darkEnrColor;
            engineLayer = Layer.effect;
            trailLength = 45;
            deathExplosionEffect = Fx.none;
            loopSoundVolume = 0.1f;

            abilities.add(new MoveEffectAbility() {{
                effect = FxPresets.hugeSmoke;
                rotation = 180f;
                y = -22f;
                color = Color.grays(0.6f).lerp(NHColor.darkEnrColor, 0.5f).a(0.9f);
                interval = 5f;
            }});

            clipSize = 620;

            weapons.add(new Weapon() {{
                shootCone = 360f;
                mirror = false;
                reload = 1f;
                shootOnDeath = true;

                shootSound = Sounds.explosion;
                predictTarget = false;
                shake = 12;

                bullet = new ExplosionBulletType(4200, 150f) {{
                    trailColor = lightColor = lightningColor = hitColor = NHColor.darkEnrColor;

                    suppressionRange = 600f;
                    suppressionDuration = 600f;

                    hitSound = despawnSound = Sounds.none;
                    status = NHStatusEffects.emp3;

                    lightningDamage = damage = splashDamage / 1.5f;
                    scaledSplashDamage = true;

                    splashDamageRadius = 200f;
                    hitShake = despawnShake = 16f;
                    lightning = 6;
                    lightningCone = 360;
                    lightningLengthRand = lightningLength = 15;

                    NHBullets.frag(this, TurretBullets.endOfEra_darkEnergy_frag, 8, 0.6f, 1f, 0.4f, 0.6f);

                    shootEffect = new OptionalMultiEffect(
                            FxPresets.largeDarkEnergyHit,
                            FxBuilder.blast(NHColor.darkEnrColor, 140f),
                            FxPresets.largeDarkEnergyHitCircle,
                            FxBuilder.subEffect(150, splashDamageRadius * 0.66f, 13, 34f, Interp.pow2Out, (i, x, y, rot, fin) -> {
                                float fout = Interp.pow2Out.apply(1 - fin);
                                float finpow = Interp.pow3Out.apply(fin);
                                Tmp.v1.trns(rot, 25 * finpow);
                                for (int s : Mathf.signs) {
                                    Drawf.tri(x, y, 12 * fout, 45 * Mathf.curve(finpow, 0, 0.3f) * FxBuilder.fout(fin, 0.15f), rot + s * 90);
                                }
                            })
                    );
                }};
            }});
        }};
    }
}
