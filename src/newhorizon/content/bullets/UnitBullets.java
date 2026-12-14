package newhorizon.content.bullets;


import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.StatusEffects;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Sounds;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.graphics.Trail;
import newhorizon.NHSetting;
import newhorizon.content.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.config.*;
import newhorizon.expand.bullets.drawer.AdaptLaserDrawer;
import newhorizon.expand.bullets.drawer.ArrowBulletDrawer;
import newhorizon.expand.bullets.drawer.BlackHoleTargetDrawer;
import newhorizon.expand.bullets.drawer.GuardianOrbDrawer;
import newhorizon.expand.bullets.trail.VanillaTrailType;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.expand.bullets.type.NHEmpBulletType;
import newhorizon.expand.bullets.type.NHLaserBulletType;
import newhorizon.expand.units.unitEntity.PesterEntity;
import newhorizon.util.func.NHInterp;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.EffectWrapper;
import newhorizon.util.graphic.OptionalMultiEffect;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.lineAngle;
import static arc.graphics.g2d.Lines.stroke;
import static arc.math.Angles.randLenVectors;
import static mindustry.Vars.state;

public class UnitBullets {
    private static final Effect trailFade_nucleoidBullet = new Effect(600f, e -> {
        if (!(e.data instanceof Trail)) return;
        Trail trail = e.data();
        //lifetime is how many frames it takes to fade out the trail
        e.lifetime = trail.length * 1.4f;

        if (!state.isPaused()) {
            trail.shorten();
            trail.shorten();
        }
        trail.drawCap(e.color, e.rotation * e.foutpow());
        trail.draw(e.color, e.rotation * e.foutpow());
    });
    private static final Effect trailShuttle_nucleoidBlackHole = FxBuilder.shuttleTrail(true);
    public static BulletType
            pester_ancientShot, nucleoid_ancientBall,
            pester_blackHole, nucleoid_blackHole,
            collapser_shot,
            basicSkyFrag, declining_projectile, warper_bolt,
            veil_laugra, saviour_emp,
            sin_annMissile, guardian_shot, guardian_lightningBall;

    public static void load() {
        pester_ancientShot = new NHBasicBulletType(2.85f, 120f) {{
            behavior(
                    new AccelBehavior(8f, -5f, 0.1f, 0.85f),
                    new DrawConfig() {{
                        frontColor = NHColor.ancientLight;
                        backColor = NHColor.ancient;
                        width = 10f;
                        height = 35f;
                        shrinkX = shrinkY = 0;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 126f;
                    }},
                    new ImpactConfig() {{
                        knockback = 2f;
                        hitShake = despawnShake = 5f;
                    }},
                    new StatusConfig() {{
                        status = NHStatusEffects.entangled;
                        statusDuration = 30f;
                    }},
                    new SoundConfig() {{
                        hitSound = despawnSound = Sounds.explosionDull;
                        hitSoundVolume = 0.25f;
                    }},
                    new HomingConfig() {{
                        homingDelay = 20f;
                        homingPower = 0.05f;
                        homingRange = 120f;
                    }},
                    new PierceConfig() {{
                        pierceBuilding = true;
                        pierceCap = 8;
                    }},
                    new LightningConfig() {{
                        lightningColor = NHColor.ancient;
                        lightning = 1;
                        lightningCone = 360;
                        lightningLengthRand = 12;
                        lightningLength = 4;
                        lightningDamage = damage * 0.85f;
                    }},
                    new EffectConfig() {{
                        hitEffect = FxPresets.hitSparkLarge;
                        despawnEffect = FxPresets.square45_6_45;
                        shootEffect = FxBuilder.shootCircleSmall(NHColor.ancient);
                        smokeEffect = FxPresets.hugeSmokeGray;
                        hitColor = NHColor.ancient;
                    }},
                    new TrailConfig() {{
                        trailColor = NHColor.ancientLightMid;
                        trailEffect = FxPresets.trailToGray;
                        trailLength = 15;
                        trailWidth = 2f;
                    }},
                    new LightConfig() {{
                        drawSize = 300f;
                        lightColor = NHColor.ancient;
                    }}
            );

            ammoMultiplier = 8f;
            despawnHit = true;
        }};

        nucleoid_ancientBall = new NHBasicBulletType(2.85f, 240f, NHBullets.MINE_BULLET) {{
            behavior(
                    new AccelBehavior(8f, -7.5f, 0.15f, 0.95f),
                    new DrawConfig() {{
                        sprite = NHBullets.MINE_BULLET;
                        frontColor = Color.white;
                        backColor = NHColor.ancient;
                        spin = 3f;
                        width = height = 30f;
                        shrinkX = shrinkY = 0;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 95f;
                        scaleLife = true;
                    }},
                    new StatusConfig() {{
                        status = NHStatusEffects.entangled;
                        statusDuration = 300f;
                    }},
                    new SoundConfig() {{
                        hitSound = despawnSound = Sounds.explosionTitan;
                    }},
                    new ImpactConfig() {{
                        hitShake = despawnShake = 18f;
                    }},
                    new SplashConfig() {{
                        splashDamage = 800f;
                        splashDamageRadius = 120f;
                        scaledSplashDamage = true;
                    }},
                    new LightningConfig() {{
                        lightningColor = NHColor.ancient;
                        lightning = 4;
                        lightningCone = 360;
                        lightningLengthRand = 12;
                        lightningLength = 10;
                        lightningDamage = damage * 0.85f;
                    }},
                    new TrailConfig() {{
                        trailColor = NHColor.ancient;
                        trailEffect = FxPresets.trailToGray;
                        trailLength = 15;
                        trailWidth = 5f;
                    }},
                    new LightConfig() {{
                        drawSize = 300f;
                        lightColor = NHColor.ancient;
                    }},
                    new EffectConfig() {{
                        shootEffect = FxBuilder.instShoot(NHColor.ancient, Color.white);
                        smokeEffect = FxPresets.lightningHitLarge;
                        hitEffect = new Effect(90, e -> {
                            Draw.color(backColor, frontColor, e.fout() * 0.7f);
                            Fill.circle(e.x, e.y, e.fout() * height / 1.25f);
                            Lines.stroke(e.fout() * 3f);
                            Lines.circle(e.x, e.y, e.fin() * 80);
                            Lines.stroke(e.fout() * 2f);
                            Lines.circle(e.x, e.y, e.fin() * 50);
                            Angles.randLenVectors(e.id, 35, 18 + 100 * e.fin(), (x, y) -> lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 12 + 4));

                            Draw.color(frontColor);
                            Fill.circle(e.x, e.y, e.fout() * height / 1.75f);
                        });
                        despawnEffect = new OptionalMultiEffect(FxPresets.hitSparkHuge, FxBuilder.instHit(NHColor.ancient, 3, 120f));
                        hitColor = NHColor.ancient;
                    }}
            );

            collides = false;
            despawnHit = true;

            fragBullets = 3;
            fragBullet = new NHLaserBulletType() {
                {
                    behavior(
                            new StatusConfig() {{
                                status = NHStatusEffects.entangled;
                                statusDuration = 120f;
                            }},
                            new SplashConfig() {{
                                splashDamage = 800f;
                                splashDamageRadius = 120f;
                                scaledSplashDamage = true;
                            }}
                    );

                    length = 460f;
                    damage = 4060f;
                    width = 45f;

                    lifetime = 65f;

                    hitShake = 18f;

                    lightningSpacing = 35f;
                    lightningLength = 8;
                    lightningDelay = 1.1f;
                    lightningLengthRand = 15;
                    lightningDamage = 450;
                    lightningAngleRand = 40f;
                    largeHit = true;

                    lightningColor = trailColor = hitColor = lightColor = Items.surgeAlloy.color.cpy().lerp(Pal.accent, 0.055f);

                    despawnHit = false;
                    hitEffect = new Effect(90, 500, e -> {
                        Draw.color(backColor, frontColor, e.fout() * 0.7f);
                        Fill.circle(e.x, e.y, e.fout() * height / 1.55f);
                        Lines.stroke(e.fout() * 3f);
                        Lines.circle(e.x, e.y, e.fin(Interp.pow3Out) * 80);
                        Angles.randLenVectors(e.id, 18, 18 + 100 * e.fin(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 7f));

                        Draw.color(frontColor);
                        Fill.circle(e.x, e.y, e.fout() * height / 2f);
                    });

                    sideAngle = 15f;
                    sideWidth = 0f;
                    sideLength = 0f;
                    colors = new Color[]{hitColor.cpy().a(0.2f), hitColor, Color.white};

                    despawnEffect = Fx.none;
                    despawnSound = Sounds.none;
                    despawnShake = 0f;

                    behavior(new AdaptLaserDrawer() {{
                        roundEnds = true;
                    }});
                }
            };
        }};

        pester_blackHole = new NHBasicBulletType() {{
            effect(120f);

            behavior(
                    new SplashConfig() {{
                        splashDamage = 3800f;
                        splashDamageRadius = 240f;
                        scaledSplashDamage = true;
                    }},
                    new LightningConfig() {{
                        lightningDamage = 2000f;
                        lightning = 2;
                        lightningLength = 4;
                        lightningLengthRand = 8;
                    }}
            );

            despawnHit = true;
            collidesAir = collidesGround = collidesTiles = true;
            damage = 10000;

            BlackHoleBehavior hole = new BlackHoleBehavior();
            hole.hitterBullet = PesterEntity.hitter;
            hole.shuttleEffect = FxPresets.shuttle;
            hole.ambientShuttleCount = 5;
            hole.ambientShuttleRadius = 33f;
            hole.initEffect = FxPresets.circleOut;
            hole.hitterOnlyUnits = true;
            hole.hitterHealthThreshold = 1000f;
            hole.maxTargetShuttleSize = 85f;
            behavior(hole);
            behavior(new BlackHoleTargetDrawer());
        }};

        nucleoid_blackHole = new NHBasicBulletType() {{
            effect(20f);

            behavior(
                    new SplashConfig() {{
                        splashDamage = 0f;
                        splashDamageRadius = 36f;
                        scaledSplashDamage = true;
                    }},
                    new LightningConfig() {{
                        lightningDamage = 2000f;
                        lightning = 2;
                        lightningLength = 4;
                        lightningLengthRand = 8;
                    }}
            );

            despawnHit = true;
            hitColor = NHColor.ancientLightMid;
            collidesAir = collidesGround = collidesTiles = true;
            damage = 10000;

            BlackHoleBehavior hole = new BlackHoleBehavior();
            hole.hitterBullet = PesterEntity.hitter;
            hole.shuttleEffect = trailShuttle_nucleoidBlackHole;
            hole.targetShuttleJitter = 1f;
            hole.maxTargetShuttleSize = 75f;
            hole.hitterDamage = 3000f;
            hole.pruneInterval = 5f;
            behavior(hole);
            behavior(new BlackHoleTargetDrawer() {{
                lightTeamColor = false;
                lightColor = NHColor.ancientLightMid;
            }});
        }};

        collapser_shot = new NHBasicBulletType() {{
            LightningLinkerPreset preset = LightningLinkerPreset.apply(this);

            preset.effectLightningChance = 0.15f;
            backColor = lightColor = lightningColor = NHColor.thurmixRed;
            preset.size = 10f;
            frontColor = NHColor.thurmixRedLight;
            preset.range = 600f;
            preset.spreadEffect = Fx.none;

            preset.linkRange = 280f;

            preset.maxHit = 12;
            hitSound = Sounds.explosion;
            damage = 200f;

            behavior(
                    new MotionConfig() {{
                        speed = 6f;
                        drag = 0.0065f;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 130f;
                    }},
                    new SplashConfig() {{
                        splashDamage = damage / 3f;
                        splashDamageRadius = 60f;
                    }},
                    new EffectConfig() {{
                        despawnEffect = FxBuilder.lightningHitLarge(NHColor.thurmixRed);
                        hitEffect = FxBuilder.sharpBlast(NHColor.thurmixRed, NHColor.thurmixRedLight, 35, 75f);
                        shootEffect = FxBuilder.hitSpark(NHColor.thurmixRed, 45f, 12, 60, 3, 8);
                        smokeEffect = FxPresets.hugeSmoke;
                        hitColor = NHColor.thurmixRed;
                    }},
                    new TrailConfig() {{
                        trailColor = NHColor.thurmixRed;
                        trailWidth = 8f;
                        trailLength = 20;
                    }}
            );

            lightningDamage = damage / 3f;
        }};

        basicSkyFrag = new NHBasicBulletType(3.8f, 50) {
            {
                behavior(
                        new MotionConfig() {{
                            speed = 6f;
                            drag = 0.015f;
                        }},
                        new LifetimeConfig() {{
                            lifetime = 60f;
                        }},
                        new DrawConfig() {{
                            backColor = NHColor.lightSkyBack;
                            frontColor = NHColor.lightSkyFront;
                            width = 15f;
                            height = 37f;
                        }},
                        new ImpactConfig() {{
                            knockback = 4f;
                            hitShake = 2f;
                        }},
                        new LightningConfig() {{
                            lightningColor = NHColor.lightSkyBack;
                            lightning = 2;
                            lightningLength = 3;
                            lightningLengthRand = 3;
                            lightningDamage = damage * 0.65f;
                        }},
                        new TrailConfig() {{
                            trailColor = NHColor.lightSkyBack;
                            trailChance = 0.2f;
                            trailEffect = FxPresets.skyTrail;
                            trailLength = 12;
                            trailWidth = 2f;
                        }},
                        new EffectConfig() {{
                            despawnEffect = FxPresets.square45_4_45;
                            hitEffect = new Effect(45f, e -> {
                                Fx.rand.setSeed(e.id);
                                Draw.color(NHColor.lightSkyFront, NHColor.lightSkyBack, e.fin());
                                Lines.stroke(1.75f * e.fout());
                                if (NHSetting.enableDetails())
                                    Lines.spikes(
                                            e.x, e.y,
                                            Fx.rand.random(14, 28) * e.finpow(),
                                            Fx.rand.random(1, 5) * e.fout() + Fx.rand.random(5, 8) * e.fin(NHInterp.parabola4Reversed),
                                            4, 45
                                    );
                                Lines.square(e.x, e.y, Fx.rand.random(4, 14) * e.fin(Interp.pow3Out), 45);
                            });
                            smokeEffect = Fx.shootBigSmoke2;
                            hitColor = NHColor.lightSkyBack;
                        }}
                );

                lightColor = NHColor.lightSkyBack;
                hitSound = Sounds.explosion;

                behavior(new UltFireSpreadBehavior(12f, 0.0075f));
            }
        };

        declining_projectile = new NHBasicBulletType() {
            {
                damage = 350f;

                behavior(
                        new LifetimeConfig() {{
                            lifetime = 122f;
                            scaleLife = true;
                            lifeScaleRandMin = 0.955f;
                            lifeScaleRandMax = 1.025f;
                        }},
                        new MotionConfig() {{
                            speed = 9.25f;
                        }},
                        new DrawConfig() {{
                            backColor = NHColor.lightSkyBack;
                            frontColor = NHColor.lightSkyFront;
                            width = 25f;
                            height = 55f;
                            shrinkX = 0.75f;
                            shrinkY = 0.4f;
                            shrinkInterp = NHInterp.artilleryPlus;
                        }},
                        new SplashConfig() {{
                            splashDamage = damage;
                            splashDamageRadius = 76f;
                            scaledSplashDamage = true;
                        }},
                        new LightningConfig() {{
                            lightningColor = NHColor.lightSkyBack;
                            lightning = 6;
                            lightningLength = 4;
                            lightningLengthRand = 32;
                            lightningDamage = damage * 0.5f;
                        }},
                        new TrailConfig() {{
                            trailColor = NHColor.lightSkyBack;
                            trailInterp = NHInterp.artilleryPlus;
                            trailWidth = 4.7f;
                            trailLength = 60;
                            trailChance = 0.6f;
                            trailEffect = FxPresets.trailToGray;
                        }},
                        new ImpactConfig() {{
                            knockback = 20f;
                            despawnShake = 22f;
                        }},
                        new EffectConfig() {{
                            shootEffect = despawnEffect = FxBuilder.square(NHColor.lightSkyBack, 40f, 4, 40f, 6f);
                            smokeEffect = FxPresets.hugeSmokeGray;
                            hitEffect = new OptionalMultiEffect(
                                    FxBuilder.blast(NHColor.lightSkyBack, 45f),
                                    FxBuilder.crossBlast(NHColor.lightSkyBack, 120f, 45f),
                                    FxBuilder.hitSpark(NHColor.lightSkyBack, 150f, 45, 170f, 2f, 13)
                            );
                            hitColor = NHColor.lightSkyBack;
                        }}
                );

                hittable = false;
                maxRange = 740f;
                pierce = pierceBuilding = false;
                collideTerrain = collideFloor = collidesTiles = false;
                lightColor = NHColor.lightSkyBack;
                hitSound = Sounds.explosion;

                NHBullets.frag(this, basicSkyFrag, 7, 0.25f, 0.5f, 0.075f, 0.72f);

                behavior(new UltFireSpreadBehavior() {{
                    onHit = false;
                    onHitTile = true;
                    chance = 0.1f;
                }});
                behavior(new TrailFadeBehavior(trailFade_nucleoidBullet));
            }
        };

        warper_bolt = new NHBasicBulletType(4f, 20f, NHBullets.CIRCLE_BOLT) {{
            behavior(
                    new AccelBehavior(0.5f, 3f, 0.01f, 0.9f),
                    new DamageConfig() {{
                        damage = 20f;
                        buildingDamageMultiplier = 1.5f;
                    }},
                    new MotionConfig() {{
                        speed = 4f;
                        keepVelocity = false;
                    }},
                    new SplashConfig() {{
                        splashDamage = damage * 0.3f;
                        splashDamageRadius = 20f;
                    }},
                    new DrawConfig() {{
                        sprite = NHBullets.CIRCLE_BOLT;
                        backColor = NHColor.lightSkyBack;
                        frontColor = NHColor.lightSkyFront;
                        width = height = 8f;
                        shrinkX = shrinkY = 0.35f;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 120f;
                    }},
                    new TrailConfig() {{
                        trailColor = NHColor.lightSkyBack;
                        trailChance = 0.2f;
                        trailParam = 1.75f;
                        trailEffect = FxPresets.trailToGray;
                    }},
                    new EffectConfig() {{
                        hitEffect = FxPresets.square45_4_45;
                        shootEffect = FxPresets.circleSplash;
                        smokeEffect = Fx.shootBigSmoke;
                        despawnEffect = FxBuilder.crossBlast(NHColor.lightSkyBack, 50);
                        hitColor = NHColor.lightSkyBack;
                    }}
            );

            homingPower = 0;
            lightningColor = lightColor = NHColor.lightSkyBack;
            collidesAir = false;
            hitSound = Sounds.explosion;
        }};

        veil_laugra = new NHBasicBulletType(1000f, NHBullets.STRIKE) {
            {
                behavior(
                        new AccelBehavior(1f, 18f, 0.05f, 0.55f),
                        new StatusConfig() {{
                            status = NHStatusEffects.entangled;
                            statusDuration = 320f;
                        }},
                        new DamageConfig() {{
                            damage = 1000f;
                            buildingDamageMultiplier = 3f;
                            pierceArmor = true;
                        }},
                        new PierceConfig() {{
                            pierce = pierceBuilding = true;
                            pierceCap = 7;
                        }},
                        new ImpactConfig() {{
                            knockback = 3f;
                            impact = true;
                            hitShake = 8f;
                        }},
                        new LightConfig() {{
                            lightOpacity = 0.7f;
                            lightRadius = 70f;
                            lightColor = NHColor.ancient;
                        }},
                        new DrawConfig() {{
                            sprite = NHBullets.STRIKE;
                            backColor = NHColor.ancient;
                            frontColor = Color.white;
                            width = 13f;
                            height = 35f;
                        }},
                        new LightningConfig() {{
                            lightningColor = NHColor.ancient;
                            lightning = 2;
                            lightningDamage = 200f;
                            lightningLength = 7;
                            lightningLengthRand = 16;
                        }},
                        new SplashConfig() {{
                            splashDamage = damage / 2f;
                            splashDamageRadius = 36f;
                        }},
                        new MotionConfig() {{
                            speed = 7f;
                            keepVelocity = true;
                        }},
                        new LifetimeConfig() {{
                            lifetime = 40f;
                        }},
                        new TrailConfig() {{
                            trailColor = NHColor.ancient;
                            trailLength = 20;
                            trailWidth = 2.3f;
                            trailInterval = 1.76f;
                            trailRotation = true;
                            trailEffect = new Effect(10f, e -> {
                                color(NHColor.ancient, Color.white, e.fout() * 0.66f);
                                for (int s : Mathf.signs) {
                                    DrawFunc.tri(e.x, e.y, 3f, 30f * Mathf.curve(e.fin(), 0, 0.1f) * e.fout(0.9f), e.rotation + 145f * s);
                                }
                            });
                        }},
                        new EffectConfig() {{
                            shootEffect = new EffectWrapper(FxBuilder.shootLine(33f, 32), NHColor.ancient);
                            smokeEffect = FxPresets.hugeSmokeLong;
                            hitEffect = new OptionalMultiEffect(FxPresets.square45_6_45, FxPresets.hitSparkLarge);
                            despawnEffect = FxPresets.lightningHitLarge;
                            hitColor = NHColor.ancient;
                        }}
                );

                reflectable = false;
                hitSound = Sounds.beamPlasma;
            }
        };

        saviour_emp = new NHEmpBulletType() {
            {
                float rad = 100f;

                rangeOverride = 400f;
                scaleLife = true;
                lightOpacity = 0.7f;
                healPercent = 20f;
                timeIncrease = 3f;
                timeDuration = 60f * 20f;
                powerDamageScl = 3f;
                damage = 100;
                hitColor = lightColor = Pal.heal;
                lightRadius = 70f;
                shootEffect = Fx.hitEmpSpark;
                smokeEffect = Fx.healWave;
                lifetime = 60f;
                lightningColor = backColor = Pal.heal;
                frontColor = Color.white;

                lightning = 3;
                lightningDamage = damage;
                lightningLength = 7;
                lightningLengthRand = 16;

                width = 16f;
                height = 35f;
                speed = 8f;
                trailLength = 20;
                trailWidth = 2.7f;
                trailColor = Pal.heal;
                trailInterval = 3f;
                splashDamage = damage * 0.75f;
                splashDamageRadius = rad;
                hitShake = 4f;
                trailRotation = true;
                status = StatusEffects.electrified;
                hitSound = Sounds.beamPlasma;

                trailEffect = new Effect(16f, e -> {
                    color(Pal.heal);
                    for (int s : Mathf.signs) {
                        DrawFunc.tri(e.x, e.y, 4f, 30f * Mathf.curve(e.fin(), 0, 0.1f) * e.fout(0.9f), e.rotation + 135f * s);
                    }
                });

                hitEffect = new OptionalMultiEffect(FxBuilder.blast(backColor, rad), FxBuilder.hitSpark(backColor, 120f, 40, rad * 1.7f, 2.5f, 12f));
                despawnEffect = FxBuilder.crossBlast(backColor, rad * 1.8f, 45);

                behavior(new ExtinguishOnHitBehavior(rad, 3000f));
            }
        };

        sin_annMissile = new NHBasicBulletType(5.6f, 80f, NHBullets.STRIKE) {{
            behavior(
                    new DrawConfig() {{
                        sprite = NHBullets.STRIKE;
                        backColor = NHColor.lightSkyBack;
                        frontColor = NHColor.lightSkyFront;
                        width = 12f;
                        height = 30f;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 50f;
                        scaleLife = true;
                    }},
                    new SplashConfig() {{
                        splashDamage = damage * 0.7f;
                        splashDamageRadius = 60f;
                    }},
                    new LightningConfig() {{
                        lightningColor = NHColor.lightSkyBack;
                        lightning = 3;
                        lightningCone = 360;
                        lightningLengthRand = 9;
                        lightningLength = 9;
                        lightningDamage = damage * 0.7f;
                    }},
                    new HomingConfig() {{
                        homingDelay = 10f;
                        homingPower = 0.05f;
                        homingRange = 150f;
                    }},
                    new TrailConfig() {{
                        trailColor = NHColor.lightSkyBack;
                        trailLength = 15;
                        trailParam = 1.4f;
                        trailChance = 0.35f;
                    }},
                    new LightConfig() {{
                        drawSize = 250f;
                        lightColor = NHColor.lightSkyBack;
                    }},
                    new EffectConfig() {{
                        hitEffect = FxBuilder.lightningHitLarge(NHColor.lightSkyBack);
                        shootEffect = FxPresets.hugeSmokeGray;
                        smokeEffect = new Effect(45f, e -> {
                            color(lightColor, Color.white, e.fout() * 0.7f);
                            randLenVectors(e.id, 8, 5 + 55 * e.fin(), e.rotation, 45, (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 3f));
                        });
                        despawnEffect = new Effect(32f, e -> {
                            color(Color.gray);
                            Angles.randLenVectors(e.id + 1, 8, 2f + 30f * e.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 4f + 0.5f));
                            color(lightColor, Color.white, e.fin());
                            stroke(e.fout() * 2);
                            Fill.circle(e.x, e.y, e.fout() * e.fout() * 13);
                            randLenVectors(e.id, 4, 7 + 40 * e.fin(), (x, y) -> lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 8 + 3));
                        });
                    }}
            );

            range = 320f;
        }};

        guardian_lightningBall = new NHBasicBulletType(3f, 120) {
            LightningLinkerPreset preset = new LightningLinkerPreset();
            private final Effect RshootEffect = new Effect(24f, e -> {
                e.scaled(10f, b -> {
                    Draw.color(e.color);
                    Lines.stroke(b.fout() * 3f + 0.2f);
                    Lines.circle(b.x, b.y, b.fin() * 70f);
                });
                Draw.color(e.color);

                for (int i : Mathf.signs) {
                    DrawFunc.tri(e.x, e.y, 8f * e.fout(), 85f, e.rotation + 90f * i);
                }

                if (!NHSetting.enableDetails()) return;

                Draw.color(Color.black);

                for (int i : Mathf.signs) {
                    DrawFunc.tri(e.x, e.y, 3f * e.fout(), 38f, e.rotation + 90f * i);
                }
            });
            private final Effect RsmokeEffect = FxPresets.hitSparkLarge;

            {
                behavior(
                        new MotionConfig() {{
                            speed = 3f;
                            keepVelocity = false;
                        }},
                        new LifetimeConfig() {{
                            lifetime = 120f;
                            lifeScaleRandMin = 0.875f;
                            lifeScaleRandMax = 1.125f;
                        }},
                        new SplashConfig() {{
                            splashDamage = 80f;
                            splashDamageRadius = 50f;
                        }},
                        new HomingConfig() {{
                            homingDelay = 20f;
                            homingRange = 300f;
                            homingPower = 0.025f;
                        }},
                        new ImpactConfig() {{
                            hitShake = despawnShake = 5f;
                        }},
                        new SoundConfig() {{
                            hitSound = despawnSound = Sounds.beamPlasma;
                        }},
                        new TrailConfig() {{
                            trailEffect = FxPresets.trailFromWhite;
                            trailWidth = 3f;
                            trailLength = 16;
                        }},
                        new EffectConfig() {{
                            smokeEffect = shootEffect = Fx.none;
                            despawnEffect = hitEffect = new OptionalMultiEffect(FxPresets.lightningHitLarge, FxPresets.hitSparkHuge);
                        }}
                );

                lightningDamage = damage = 80f;

                preset.effectLingtning = 0;

                preset.maxHit = 6;

                preset.size = 7.2f;

                preset.linkRange = 80f;

                scaleLife = false;
                despawnHit = false;

                collidesAir = collidesGround = true;

                preset.slopeEffect = FxPresets.trailFromWhite;
                preset.spreadEffect = new Effect(32f, e -> {
                    randLenVectors(e.id, 2, 6 + 45 * e.fin(), (x, y) -> {
                        color(e.color);
                        Fill.circle(e.x + x, e.y + y, e.fout() * preset.size / 2f);
                        color(Color.black);
                        Fill.circle(e.x + x, e.y + y, e.fout() * (preset.size / 3f - 1f));
                    });
                }).layer(Layer.effect + 0.00001f);

                behavior(new InitFxBehavior(RsmokeEffect, Sounds.none) {{
                    teamColor = true;
                }});
                behavior(new InitFxBehavior(RshootEffect, Sounds.none) {{
                    teamColor = true;
                }});
                behavior(new TeamColorFxBehavior());

                TrailBehavior trail = new TrailBehavior();
                VanillaTrailType vanilla = trail.vanilla();
                vanilla.teamColor = true;
                behavior(trail);

                behavior(new GuardianOrbBehavior(preset));
                behavior(new GuardianOrbDrawer());
            }

        };

        guardian_shot = new NHBasicBulletType(2f, 180f) {
            {
                behavior(
                        new AccelBehavior(1f, 11f, 0.045f, 0.675f, NHInterp.inOut),
                        new SplashConfig() {{
                            splashDamage = damage / 4f;
                            splashDamageRadius = 24f;
                        }},
                        new LifetimeConfig() {{
                            lifetime = 160f;
                        }},
                        new HomingConfig() {{
                            homingDelay = 5f;
                            homingPower = 0.075f;
                            homingRange = 640f;
                        }},
                        new TrailConfig() {{
                            trailLength = 30;
                            trailWidth = 3f;
                            trailEffect = FxPresets.trailFromWhite;
                            trailRotation = false;
                            trailChance = 0.35f;
                            trailParam = 4f;
                        }},
                        new LightningConfig() {{
                            lightning = 3;
                            lightningLength = 5;
                            lightningLengthRand = 10;
                            lightningDamage = damage / 4f;
                        }},
                        new EffectConfig() {{
                            shootEffect = smokeEffect = Fx.none;
                            hitEffect = despawnEffect = new OptionalMultiEffect(FxBuilder.hit_darkEnergy_unitBullet(), FxPresets.hitSparkLarge);
                        }}
                );

                width = 22f;
                height = 40f;

                pierceCap = 3;

                pierceArmor = true;

                despawnHit = false;

                randomAngleOffset = 360f;
                rangeOverride = 480f;

                TrailBehavior trail = new TrailBehavior();
                VanillaTrailType vanilla = trail.vanilla();
                vanilla.teamColor = true;
                vanilla.effect = FxPresets.trailFromWhite;
                vanilla.chance = 0.35f;
                vanilla.param = 4f;
                vanilla.rotation = false;
                behavior(trail);

                TeamColorFxBehavior teamFx = new TeamColorFxBehavior();
                teamFx.markHit = true;
                teamFx.healOwner = true;
                teamFx.healDamageFactor = 1f / 8f;
                teamFx.healEffect = FxPresets.chainLightningFade;
                teamFx.despawn = true;
                teamFx.despawnEffect = despawnEffect;
                behavior(teamFx);

                behavior(new ArrowBulletDrawer());

                despawnEffect = Fx.none;
                despawnSound = Sounds.none;
                despawnShake = 0f;
            }
        };
    }
}