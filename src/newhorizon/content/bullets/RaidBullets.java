package newhorizon.content.bullets;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Vec2;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.content.StatusEffects;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.ShrapnelBulletType;
import newhorizon.expand.bullets.type.NHPointBulletType;
import newhorizon.expand.bullets.behavior.point.LightningBehavior;
import mindustry.entities.bullet.ArtilleryBulletType;
import newhorizon.expand.bullets.behavior.common.AccelBehavior;
import newhorizon.expand.bullets.behavior.common.DamageFieldBehavior;
import newhorizon.expand.bullets.drawer.DamageFieldDrawer;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.expand.bullets.behavior.common.MultiTrailBehavior;
import newhorizon.expand.bullets.config.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Sounds;
import mindustry.content.Items;
import mindustry.gen.Bullet;
import mindustry.gen.Building;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import newhorizon.content.NHBullets;
import newhorizon.content.NHColor;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.content.NHItems;
import newhorizon.content.NHStatusEffects;
import newhorizon.content.NHSounds;
import newhorizon.util.graphic.EffectWrapper;
import newhorizon.expand.bullets.type.raid.BasicRaidBulletType;
import newhorizon.expand.bullets.type.raid.RandomRaidBulletType;
import newhorizon.expand.bullets.trail.RailTrailType;
import newhorizon.expand.bullets.trail.TracerTrailType;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.OptionalMultiEffect;

import static arc.graphics.g2d.Draw.alpha;
import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.lineAngle;
import static arc.graphics.g2d.Lines.stroke;
import static arc.math.Angles.randLenVectors;

public class RaidBullets {
    public static final Rand rand = new Rand();
    public static final Vec2 v = new Vec2();
    public static BulletType
            raid_defaultLight, raid_defaultMedium, raid_defaultHeavy, raid_explosive, raid_rail, raid_empShell, raid_zetaRound,
            raid_empMissile, raid_basic, raid_standard, raid_shieldDestroyer, raid_multiShell_frag, raid_ngtShell, raid_ngtShell_frag,
            raid_phaseShell, raid_synchroThermo, raid_hydroShell, raid_multiShell, raid_fusionShell;

    public static void load() {
        raid_shieldDestroyer = new NHBasicBulletType(22f, 1f, NHBullets.STRIKE) {{
            suppressionRange = splashDamageRadius;
            suppressionDuration = 600;

            behavior(
                    new DamageConfig() {{
                        shieldDamageMultiplier = 3000f;
                    }},
                    new DrawConfig() {{
                        backColor = NHColor.ancientLightMid;
                        frontColor = NHColor.ancientLight;
                        width = 18f;
                        height = 55f;
                        shrinkX = 0f;
                        shrinkY = 0f;
                        sprite = NHBullets.STRIKE;
                    }},
                    new CollideConfig() {{
                        absorbable = false;
                        hittable = false;
                        collides = false;
                        despawnHit = true;
                    }},
                    new TrailConfig() {{
                        trailLength = 60;
                        trailWidth = 2.2f;
                        trailColor = NHColor.ancientLightMid;
                        trailEffect = FxBuilder.polyCloud(NHColor.ancientLightMid, 30f, 8f, 18f, 4);
                        trailChance = 0.4f;
                        trailInterval = 2;
                    }},
                    new SoundConfig() {{
                        hitSoundVolume = 3;
                        hitSound = NHSounds.shock;
                    }},
                    new SplashConfig() {{
                        scaledSplashDamage = true;
                        splashDamageRadius = 240;
                    }},
                    new StatusConfig() {{
                        status = NHStatusEffects.entangled;
                        statusDuration = 300f;
                    }},
                    new EffectConfig() {{
                        hitEffect = FxPresets.square45_8_45;
                        despawnEffect = new OptionalMultiEffect(
                                FxPresets.hitSparkHuge,
                                FxBuilder.smoothColorCircle(NHColor.ancientLightMid, 290f, 95f),
                                FxBuilder.spreadOutSpark(160f, 280f, 72, 4, 72f, 13f, 4f, Interp.pow3Out)
                        );
                        hitColor = NHColor.ancientLightMid;
                    }}
            );

            lightningColor = lightColor = NHColor.ancientLightMid;
        }};

        raid_standard = new BasicRaidBulletType() {{
            behavior(
                    new MotionConfig() {{
                        speed = 7f;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 200f;
                    }},
                    new DamageConfig() {{
                        damage = 1000f;
                    }},
                    new SplashConfig() {{
                        splashDamage = 1000f;
                        splashDamageRadius = 120f;
                        splashDamagePierce = false;
                        scaledSplashDamage = true;
                    }},
                    new TrailConfig() {{
                        trailEffect = FxPresets.hugeTrail;
                        trailParam = 6f;
                        trailChance = 0.2f;
                        trailInterval = 3;
                        trailWidth = 5f;
                        trailLength = 55;
                        trailInterp = Interp.slope;
                    }},
                    new CollideConfig() {{
                        despawnHit = true;
                        collides = false;
                        collidesGround = true;
                        collideFloor = true;
                        collidesAir = true;
                        hittable = true;
                        reflectable = false;
                        absorbable = true;
                    }},
                    new DrawConfig() {{
                        shrinkX = 0.33f;
                        shrinkY = 0.33f;
                        width = 17f;
                        height = 55f;
                        sprite = NHBullets.STRIKE;
                    }},
                    new ImpactConfig() {{
                        despawnShake = 12f;
                        hitShake = 12f;
                    }},
                    new SoundConfig() {{
                        despawnSound = Sounds.explosion;
                        hitSound = Sounds.explosion;
                    }}
            );

            hitEffect = new MultiEffect(
                    FxBuilder.square(hitColor, 200, 20, splashDamageRadius + 80, 10),
                    FxPresets.lightningHitLarge,
                    FxBuilder.hitSpark(hitColor, 130, 85, splashDamageRadius * 1.5f, 2.2f, 10f),
                    FxBuilder.subEffect(140, splashDamageRadius + 12, 33, 34f, Interp.pow2Out, (i, x, y, rot, fin) -> {
                        float fout = Interp.pow2Out.apply(1 - fin);
                        for (int s : Mathf.signs) {
                            Drawf.tri(x, y, 12 * fout, 45 * Mathf.curve(fin, 0, 0.1f) * FxBuilder.fout(fin, 0.25f), rot + s * 90);
                        }
                    }));
            despawnEffect = FxBuilder.circleOut(145f, splashDamageRadius + 15f, 3f);
            shootEffect = EffectWrapper.wrap(FxPresets.missileShoot, hitColor);
            smokeEffect = FxBuilder.instShoot(hitColor, frontColor);
        }};

        raid_basic = new BasicRaidBulletType();

        raid_defaultLight = new BasicRaidBulletType() {{
            behavior(
                    new MotionConfig() {{
                        speed = 12f;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 120f;
                    }},
                    new DamageConfig() {{
                        damage = 200f;
                    }},
                    new SplashConfig() {{
                        splashDamageRadius = 15f;
                        splashDamage = 200f;
                        splashDamagePierce = true;
                        scaledSplashDamage = true;
                    }},
                    new CollideConfig() {{
                        collides = true;
                        collidesGround = true;
                        collideFloor = true;
                        collidesAir = true;
                        hittable = true;
                        reflectable = false;
                        absorbable = true;
                        despawnHit = true;
                    }},
                    new TrailConfig() {{
                        trailLength = 25;
                        trailChance = 1f;
                        trailParam = 6;
                        trailRotation = true;
                        trailEffect = FxBuilder.trailLine_raidDefaultLight(25, 15f);
                    }},
                    new LightRenderConfig() {{
                        drawSize = 120f;
                    }},
                    new ImpactConfig() {{
                        hitShake = 16f;
                        despawnShake = 16f;
                    }},
                    new DrawConfig() {{
                        shrinkX = 0f;
                        shrinkY = 0f;
                        height = 55f;
                        width = 22f;
                        sprite = NHBullets.STRIKE;
                    }},
                    new SoundConfig() {{
                        hitSound = Sounds.explosion;
                    }}
            );

            despawnEffect = new OptionalMultiEffect(
                    FxBuilder.impactSpark(90, 40), FxBuilder.impactSpark(40, 60), FxBuilder.impactSpark(60, 75),
                    FxBuilder.impactCircle(35, 35), FxBuilder.impactCircle(25, 40), FxBuilder.impactCircle(25, 50), FxBuilder.impactCircle(30, 60)
            );
        }};
        raid_defaultMedium = new BasicRaidBulletType() {{
            behavior(
                    new MotionConfig() {{
                        speed = 13.5f;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 120f;
                    }},
                    new DamageConfig() {{
                        damage = 1200f;
                    }},
                    new SplashConfig() {{
                        splashDamageRadius = 75f;
                        splashDamage = 750f;
                        splashDamagePierce = true;
                        scaledSplashDamage = true;
                    }},
                    new CollideConfig() {{
                        collides = false;
                        collidesGround = true;
                        collideFloor = true;
                        collidesAir = true;
                        hittable = true;
                        reflectable = false;
                        absorbable = true;
                        despawnHit = true;
                    }},
                    new TrailConfig() {{
                        trailLength = 30;
                        trailChance = 1f;
                        trailParam = 7;
                        trailRotation = true;
                        trailEffect = FxBuilder.trailSpark_raidDefaultMedium(25, 18f);
                    }},
                    new LightRenderConfig() {{
                        drawSize = 120f;
                    }},
                    new ImpactConfig() {{
                        hitShake = 20f;
                        despawnShake = 20f;
                    }},
                    new DrawConfig() {{
                        shrinkX = 0f;
                        shrinkY = 0f;
                        height = 65f;
                        width = 32f;
                        sprite = NHBullets.STRIKE;
                    }},
                    new SoundConfig() {{
                        hitSound = Sounds.explosion;
                    }}
            );

            despawnEffect = new OptionalMultiEffect(
                    FxBuilder.impactSpark(90, 60), FxBuilder.impactSpark(40, 80), FxBuilder.impactSpark(60, 85), FxBuilder.impactSpark(60, 95),
                    FxBuilder.impactCircle(35, 55), FxBuilder.impactCircle(25, 60), FxBuilder.impactCircle(25, 70), FxBuilder.impactCircle(30, 80)
            );
        }};
        raid_defaultHeavy = new BasicRaidBulletType() {{
            behavior(
                    new MotionConfig() {{
                        speed = 15f;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 120f;
                    }},
                    new DamageConfig() {{
                        damage = 2000f;
                    }},
                    new SplashConfig() {{
                        splashDamageRadius = 100f;
                        splashDamage = 1200f;
                        splashDamagePierce = true;
                        scaledSplashDamage = true;
                    }},
                    new CollideConfig() {{
                        collides = false;
                        collidesGround = true;
                        collideFloor = true;
                        collidesAir = true;
                        hittable = true;
                        reflectable = false;
                        absorbable = true;
                        despawnHit = true;
                    }},
                    new TrailConfig() {{
                        trailLength = 40;
                        trailChance = 1f;
                        trailParam = 8.5f;
                        trailRotation = true;
                        trailEffect = FxBuilder.trailSmoke_raidDefaultHeavy(40f, 18f);
                    }},
                    new LightRenderConfig() {{
                        drawSize = 120f;
                    }},
                    new ImpactConfig() {{
                        hitShake = 25f;
                        despawnShake = 25f;
                    }},
                    new DrawConfig() {{
                        shrinkX = 0f;
                        shrinkY = 0f;
                        height = 75f;
                        width = 40f;
                        sprite = NHBullets.STRIKE;
                    }},
                    new SoundConfig() {{
                        hitSound = Sounds.explosion;
                    }}
            );

            despawnEffect = new OptionalMultiEffect(
                    FxBuilder.impactSpark(90, 85),
                    FxBuilder.impactSpark(40, 90),
                    FxBuilder.impactSpark(60, 105),
                    FxBuilder.impactSpark(60, 125),
                    FxBuilder.impactSpark(50, 155),
                    FxBuilder.impactCircle(35, 80),
                    FxBuilder.impactCircle(25, 90),
                    FxBuilder.impactCircle(25, 100),
                    FxBuilder.impactCircle(30, 120)
            );
        }};

        raid_explosive = new BasicRaidBulletType() {{
            MultiTrailBehavior trail = new MultiTrailBehavior();
            TracerTrailType tracer = trail.tracer();
            tracer.count = 1;
            tracer.length = 12;
            tracer.width = 4f;
            tracer.randRange = 10f;
            tracer.updateSpacing = 0.75f;
            tracer.teamColor = true;
            trail.replaceVanilla = false;
            behavior(trail);

            behavior(
                    new MotionConfig() {{
                        speed = 4f;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 120f;
                    }},
                    new DamageConfig() {{
                        damage = 5000f;
                    }},
                    new SplashConfig() {{
                        splashDamageRadius = 125f;
                        splashDamage = 300f;
                        splashDamagePierce = true;
                        scaledSplashDamage = true;
                    }},
                    new CollideConfig() {{
                        collides = false;
                        collidesGround = false;
                        collideFloor = true;
                        collidesAir = true;
                        hittable = true;
                        reflectable = false;
                        absorbable = false;
                        despawnHit = true;
                    }},
                    new TrailConfig() {{
                        trailLength = 35;
                        trailChance = 1f;
                        trailParam = 8;
                        trailRotation = true;
                        trailEffect = FxBuilder.trailBrownian_raidExplosive(50);
                    }},
                    new LightRenderConfig() {{
                        drawSize = 120f;
                    }},
                    new ImpactConfig() {{
                        hitShake = 16f;
                        despawnShake = 16f;
                    }},
                    new DrawConfig() {{
                        shrinkX = 0f;
                        shrinkY = 0f;
                        height = 48f;
                        width = 48f;
                        sprite = "large-bomb";
                    }},
                    new SoundConfig() {{
                        hitSound = Sounds.explosion;
                    }}
            );

            despawnEffect = new OptionalMultiEffect(
                    FxBuilder.impactSpark(90, 40), FxBuilder.impactSpark(40, 60), FxBuilder.impactSpark(60, 75),
                    FxBuilder.impactCircle(35, 100), FxBuilder.impactCircle(25, 110), FxBuilder.impactCircle(25, 120), FxBuilder.impactCircle(30, 135)
            );
        }};

        raid_rail = new BasicRaidBulletType() {{
            MultiTrailBehavior trail = new MultiTrailBehavior();
            RailTrailType rail = trail.rail();
            rail.count = 2;
            rail.length = 15;
            rail.width = 4f;
            rail.railSpacing = 12f;
            rail.teamColor = true;
            trail.replaceVanilla = false;
            behavior(trail);

            behavior(
                    new MotionConfig() {{
                        speed = 15f;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 120f;
                    }},
                    new DamageConfig() {{
                        damage = 5000f;
                    }},
                    new SplashConfig() {{
                        splashDamageRadius = 125f;
                        splashDamage = 300f;
                        splashDamagePierce = true;
                        scaledSplashDamage = true;
                    }},
                    new CollideConfig() {{
                        collides = false;
                        collidesGround = false;
                        collideFloor = true;
                        collidesAir = true;
                        hittable = true;
                        reflectable = false;
                        absorbable = false;
                        despawnHit = true;
                    }},
                    new TrailConfig() {{
                        trailLength = -1;
                        trailInterval = 1.25f;
                        trailParam = 8;
                        trailChance = 0.075f;
                        trailRotation = true;
                        trailEffect = FxBuilder.trailTri_raidRail(15f);
                    }},
                    new LightRenderConfig() {{
                        drawSize = 120f;
                    }},
                    new ImpactConfig() {{
                        hitShake = 16f;
                        despawnShake = 16f;
                    }},
                    new DrawConfig() {{
                        shrinkX = 0f;
                        shrinkY = 0f;
                        height = 60f;
                        width = 32f;
                        sprite = NHBullets.STRIKE;
                    }},
                    new SoundConfig() {{
                        hitSound = Sounds.explosion;
                    }}
            );

            despawnEffect = new OptionalMultiEffect(
                    FxPresets.hitSpark,
                    FxBuilder.impactCircle(35, 100), FxBuilder.impactCircle(25, 110), FxBuilder.impactCircle(25, 120), FxBuilder.impactCircle(30, 135)
            );
        }};

        raid_empShell = new ArtilleryBulletType() {{
            damage = 75;
            speed = 6.5f;
            lifetime = 150f;
            hitShake = despawnShake = 2f;
            status = NHStatusEffects.emp3;
            hitSound = Sounds.none;

            fragBullet = new NHBasicBulletType() {{
                behavior(
                        new MotionConfig() {{
                            speed = 0f;
                        }},
                        new LifetimeConfig() {{
                            lifetime = 120f;
                        }},
                        new DamageConfig() {{
                            damage = 75f;
                            buildingDamageMultiplier = 0f;
                        }},
                        new CollideConfig() {{
                            collides = false;
                            hittable = false;
                            absorbable = false;
                        }},
                        new EffectConfig() {{
                            hitEffect = Fx.none;
                            despawnEffect = Fx.none;
                        }}
                );

                lightningColor = NHColor.ancient;

                behavior(new DamageFieldBehavior() {{
                    radius = 16f;
                    radiusGrowth = 0.28f;
                    status = NHStatusEffects.emp3;
                    sparkFx = FxPresets.triSpark2;
                }});
                behavior(new DamageFieldDrawer());
            }};
            fragBullets = 1;

            homingRange = 22f;
            homingPower = 0.13f;

            trailChance = 0.8f;
            trailEffect = FxPresets.triSpark2;

            backColor = lightColor = lightningColor = trailColor = hitColor = NHColor.ancient;
            rangeChange = 45;

            despawnEffect = Fx.none;
            hitEffect = new OptionalMultiEffect(
                    FxBuilder.subEffect(130f, 85f, 12, 30f, Interp.pow2Out, (i, x, y, rot, fin) -> {
                        float fout = Interp.pow2Out.apply(1 - fin);
                        float finpow = Interp.pow3Out.apply(fin);
                        Tmp.v1.trns(rot, 25 * finpow);
                        Draw.color(NHColor.ancient);
                        for (int s : Mathf.signs) {
                            Drawf.tri(x, y, 14 * fout, 30 * Mathf.curve(finpow, 0, 0.3f) * FxBuilder.fout(fin, 0.15f), rot + s * 90);
                        }
                    })
            );
        }};

        raid_zetaRound = new NHBasicBulletType(5.2f, 30f) {{
            behavior(
                    new DamageConfig() {{
                        damage = 30f;
                        shieldDamageMultiplier = 0.6f;
                    }},
                    new SplashConfig() {{
                        splashDamage = 160f;
                        splashDamageRadius = 16f;
                    }},
                    new DrawConfig() {{
                        backColor = Pal.bulletYellowBack;
                        frontColor = NHItems.zeta.color;
                        width = 5.6f;
                        height = 9f;
                        shrinkY = 0.3f;
                        sprite = "mine-bullet";
                        backSprite = "missile-large-back";
                    }},
                    new TrailConfig() {{
                        trailColor = Pal.bulletYellowBack;
                        trailChance = 0.44f;
                        trailLength = 12;
                        trailWidth = 2f;
                        trailEffect = FxPresets.triSpark;
                        trailRotation = true;
                    }},
                    new EffectConfig() {{
                        hitEffect = FxPresets.hitSpark;
                        despawnEffect = FxPresets.hitSpark;
                        shootEffect = Fx.shootBig2;
                        smokeEffect = Fx.shootSmokeDisperse;
                        hitColor = Pal.bulletYellowBack;
                    }},
                    new ImpactConfig() {{
                        despawnShake = 7f;
                    }},
                    new MotionConfig() {{
                        speed = 5.2f;
                    }},
                    new HomingConfig() {{
                        homingDelay = 0f;
                        homingRange = 40f;
                        homingPower = 0.05f;
                    }},
                    new ShootConfig() {{
                        ammoMultiplier = 3f;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 80f;
                    }}
            );
        }};

        raid_empMissile = new NHBasicBulletType(5.2f, 75f, NHBullets.STRIKE) {{
            behavior(new AccelBehavior(1.4f, 8f, 0.005f, 0.75f));

            behavior(
                    new DrawConfig() {{
                        backColor = Pal.bulletYellowBack;
                        frontColor = Pal.bulletYellow;
                        width = 7f;
                        height = 13f;
                        shrinkY = 0f;
                        sprite = NHBullets.STRIKE;
                    }},
                    new CollideConfig() {{
                        collideFloor = false;
                        collidesGround = false;
                        collidesTiles = false;
                    }},
                    new ShootConfig() {{
                        ammoMultiplier = 8f;
                        inaccuracy = 0.3f;
                    }},
                    new SplashConfig() {{
                        splashDamageRadius = 12f;
                        splashDamage = 25f;
                    }},
                    new HomingConfig() {{
                        weaveMag = 3f;
                        weaveScale = 3.55f;
                        homingDelay = 5f;
                        homingPower = 0.25f;
                        homingRange = 160f;
                    }},
                    new LightningConfig() {{
                        lightningColor = Pal.bulletYellowBack;
                        lightning = 2;
                        lightningLength = 3;
                        lightningLengthRand = 12;
                        lightningDamage = 37.5f;
                        lightningType = SpecialBullets.lightningAir;
                    }},
                    new StatusConfig() {{
                        status = NHStatusEffects.emp2;
                        statusDuration = 180f;
                    }},
                    new SoundConfig() {{
                        hitSound = Sounds.explosionDull;
                        despawnSound = Sounds.explosionDull;
                        hitSoundVolume = 0.6f;
                        hitSoundPitch = 0.89f;
                    }},
                    new ImpactConfig() {{
                        hitShake = 1.1f;
                    }},
                    new EffectConfig() {{
                        hitEffect = FxPresets.hitSpark;
                        despawnEffect = Fx.smoke;
                        shootEffect = EffectWrapper.wrap(Fx.shootBigSmoke2, 180, true);
                        smokeEffect = FxPresets.hugeSmokeGray;
                        hitColor = Pal.bulletYellowBack;
                    }},
                    new TrailConfig() {{
                        trailColor = NHColor.trail;
                        trailWidth = 1f;
                        trailLength = 15;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 100f;
                    }}
            );

            lightColor = Pal.bulletYellow;
        }};

        raid_hydroShell = new ArtilleryBulletType(3f, 120f) {{
            scaledSplashDamage = true;
            splashDamage = 120f;
            splashDamageRadius = 16f;
            inaccuracy = 4f;

            backColor = hitColor = lightColor = lightningColor = trailColor = Pal.techBlue;
            frontColor = NHColor.lightSkyFront;

            sprite = NHBullets.MINE_BULLET;
            width = height = 10f;
            shrinkX = shrinkY = 0.2f;

            trailWidth = 2.1f;
            trailLength = 16;
            trailInterp = Interp.slope;

            shootEffect = FxBuilder.shootCircleSmall(backColor);
            smokeEffect = Fx.shootSmokeDisperse;

            reloadMultiplier = 1.3f;
            despawnEffect = EffectWrapper.wrap(FxBuilder.circleOut(backColor, splashDamageRadius + 5), backColor);
            hitEffect = FxPresets.circleSplash;
            trailParam = 1.2f;
        }};

        raid_multiShell_frag = new ShrapnelBulletType() {{
            lifetime = 18f;
            length = 25f;
            damage = 180f;
            serrations = 2;
            status = StatusEffects.shocked;
            statusDuration = 60f;
            fromColor = NHColor.lightSkyFront;
            toColor = NHColor.lightSkyBack;
            serrationSpaceOffset = 40f;
            width = 4f;
            despawnEffect = hitEffect = Fx.none;
        }};

        raid_multiShell = new ArtilleryBulletType(6f, 160f) {{
            scaledSplashDamage = true;
            splashDamage = 160f;
            splashDamageRadius = 8f;
            inaccuracy = -1f;

            backColor = hitColor = lightColor = lightningColor = trailColor = NHItems.multipleSteel.color;
            frontColor = NHColor.lightSkyFront;

            sprite = NHBullets.MINE_BULLET;
            width = height = 8f;
            shrinkX = shrinkY = 0.2f;

            trailWidth = 1.8f;
            trailLength = 10;
            trailInterp = Interp.slope;

            shootEffect = FxBuilder.shootCircleSmall(backColor);
            smokeEffect = Fx.shootSmokeDisperse;

            despawnEffect = FxPresets.square45_4_45;
            hitEffect = EffectWrapper.wrap(FxBuilder.lightningHitSmall(backColor), backColor, 10);
            trailParam = 1f;

            NHBullets.frag(this, raid_multiShell_frag, 2, 72f, 36f);
            fragRandomSpread = 0;
        }};

        raid_ngtShell_frag = new ShrapnelBulletType() {{
            lifetime = 18f;
            length = 22f;
            damage = 50f;
            serrations = 2;
            status = StatusEffects.shocked;
            statusDuration = 60f;
            fromColor = NHColor.lightSkyFront;
            toColor = NHColor.lightSkyBack;
            serrationSpaceOffset = 40f;
            width = 5f;
            despawnEffect = hitEffect = Fx.none;
        }};

        raid_ngtShell = new NHBasicBulletType(2f, 250) {{
            behavior(new AccelBehavior(2f, 0f));

            MultiTrailBehavior trail = new MultiTrailBehavior();
            TracerTrailType tracer = trail.tracer();
            tracer.count = 1;
            tracer.width = 1.2f;
            tracer.randRange = 4f;
            tracer.updateSpacing = 2.3f;
            tracer.length = 32f;
            trail.replaceVanilla = false;
            behavior(trail);

            behavior(
                    new ShootConfig() {{
                        reloadMultiplier = 0.8f;
                        inaccuracy = 2f;
                    }},
                    new CollideConfig() {{
                        collidesTiles = false;
                        collides = false;
                        collidesAir = false;
                    }},
                    new ImpactConfig() {{
                        impact = true;
                        hitShake = 1f;
                    }},
                    new SoundConfig() {{
                        hitSound = Sounds.explosion;
                    }},
                    new SplashConfig() {{
                        scaledSplashDamage = true;
                        splashDamage = 250f;
                        splashDamageRadius = 55f;
                    }},
                    new LightningConfig() {{
                        lightningColor = NHItems.thermoCoreNegative.color;
                        lightning = 2;
                        lightningLength = 3;
                        lightningLengthRand = 6;
                    }},
                    new DrawConfig() {{
                        backColor = NHItems.thermoCoreNegative.color;
                        frontColor = Color.white;
                        width = 14f;
                        height = 14f;
                        shrinkX = 0.2f;
                        shrinkY = 0.2f;
                        shrinkInterp = Interp.slope;
                        sprite = NHBullets.MINE_BULLET;
                    }},
                    new TrailConfig() {{
                        trailColor = NHItems.thermoCoreNegative.color;
                        trailWidth = 2.6f;
                        trailLength = 22;
                        trailInterp = Interp.slope;
                    }},
                    new EffectConfig() {{
                        despawnEffect = FxBuilder.blast(NHItems.thermoCoreNegative.color, 40);
                        hitEffect = FxPresets.hitSparkHuge;
                        shootEffect = FxBuilder.shootCircleSmall(NHItems.thermoCoreNegative.color);
                        smokeEffect = Fx.shootSmokeDisperse;
                        hitColor = NHItems.thermoCoreNegative.color;
                    }}
            );

            lightColor = NHItems.thermoCoreNegative.color;

            scaleLife = true;

            bulletInterval = 3;
            intervalBullets = 1;
            intervalBullet = new NHPointBulletType() {{
                behavior(new LightningBehavior());
                behavior(new LightningConfig() {{
                    lightningColor = NHItems.thermoCoreNegative.color;
                    lightningLength = 3;
                    lightningLengthRand = 5;
                }});
                lightColor = NHItems.thermoCoreNegative.color;
            }};

            NHBullets.frag(this, raid_ngtShell_frag, 4, 90f, 45f);
            fragRandomSpread = 0;
        }};

        raid_fusionShell = new ArtilleryBulletType(6f, 180f) {{
            scaledSplashDamage = true;
            splashDamage = 180f;
            splashDamageRadius = 63f;
            inaccuracy = 3f;

            backColor = hitColor = lightColor = lightningColor = trailColor = NHItems.fusionEnergy.color;
            frontColor = Color.white;

            sprite = NHBullets.MINE_BULLET;
            width = height = 10f;
            shrinkX = shrinkY = 0.2f;

            trailWidth = 2f;
            trailLength = 10;
            trailInterp = Interp.slope;

            shootEffect = FxBuilder.shootCircleSmall(backColor);
            smokeEffect = Fx.shootSmokeDisperse;

            despawnEffect = FxBuilder.blast(backColor, splashDamageRadius * 0.66f);
            hitEffect = Fx.none;
            trailParam = 1.15f;
            incendAmount = 2;
            incendChance = 0.7f;
            incendSpread = splashDamageRadius;
        }};

        raid_phaseShell = new NHBasicBulletType(6, 90) {
            {
                behavior(new AccelBehavior(3f, 9f, 0.075f, 0.77f));

                behavior(
                        new LifetimeConfig() {{
                            lifetime = 80f;
                        }},
                        new PierceConfig() {{
                            pierceCap = 2;
                        }},
                        new ShootConfig() {{
                            inaccuracy = -1f;
                            ammoMultiplier = 6f;
                            reloadMultiplier = 0.2f;
                        }},
                        new DamageConfig() {{
                            damage = 90f;
                            buildingDamageMultiplier = 0.75f;
                        }},
                        new StatusConfig() {{
                            status = NHStatusEffects.emp3;
                            statusDuration = 90f;
                        }},
                        new DrawConfig() {{
                            backColor = Items.phaseFabric.color;
                            frontColor = Color.white;
                            width = 12f;
                            height = 33f;
                            sprite = "bullet";
                        }},
                        new EffectConfig() {{
                            shootEffect = EffectWrapper.wrap(FxBuilder.shootLine(30, 30), Items.phaseFabric.color);
                            smokeEffect = Fx.shootSmokeDisperse;
                            hitEffect = FxPresets.hitSparkLarge;
                            despawnEffect = FxPresets.square45_4_45;
                            hitColor = Items.phaseFabric.color;
                        }},
                        new TrailConfig() {{
                            trailColor = Items.phaseFabric.color;
                            trailWidth = 2.6f;
                            trailLength = 10;
                            trailEffect = FxBuilder.instTrail(Items.phaseFabric.color, 32, false);
                            trailParam = 4;
                            trailInterval = 4;
                        }},
                        new CollideConfig() {{
                            collidesAir = false;
                        }}
                );

                lightColor = lightningColor = Items.phaseFabric.color;
            }

            @Override
            public void hitTile(Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
                super.hitTile(b, build, x, y, initialHealth, direct);

                build.applySlowdown(0.2f, statusDuration);
                build.applyHealSuppression(statusDuration);
            }
        };

        raid_synchroThermo = new BasicBulletType(8f, 80f) {{
            lifetime = 48f;

            width = 8f;
            height = 42f;

            shrinkX = 0;

            trailWidth = 1.7f;
            trailLength = 9;

            trailColor = backColor = hitColor = lightColor = lightningColor = NHColor.thermoPst;
            frontColor = backColor.cpy().lerp(Color.white, 0.35f);

            shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
            smokeEffect = Fx.shootBigSmoke;

            despawnEffect = hitEffect = FxPresets.lightningHitLarge;

            lightningDamage = damage;
            lightningLength = 6;
            lightningLengthRand = 12;
            lightning = 3;

            ammoMultiplier = 8;

            reloadMultiplier = 0.8f;

            status = StatusEffects.melting;
            statusDuration = 120f;
        }};

        RandomRaidBulletType.initPool();
    }
}
