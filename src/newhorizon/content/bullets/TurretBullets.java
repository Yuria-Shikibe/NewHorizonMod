package newhorizon.content.bullets;


import arc.Core;
import arc.graphics.g2d.*;
import arc.math.geom.Position;
import arc.math.geom.Rect;
import arc.scene.ui.layout.Scl;
import arc.struct.Seq;
import arc.util.pooling.Pools;
import mindustry.gen.Fire;
import mindustry.graphics.Trail;
import mindustry.type.UnitType;
import mindustry.ui.Fonts;
import newhorizon.expand.entities.UltFire;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.NHTrail;
import newhorizon.util.graphic.NHTrailPolyRenderer;
import newhorizon.util.struct.Vec2Seq;
import static arc.graphics.g2d.Draw.rect;
import static arc.graphics.g2d.Draw.*;
import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.StatusEffects;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import newhorizon.NHSetting;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.config.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.bullets.behavior.common.AccelBehavior;
import newhorizon.expand.bullets.behavior.basic.FlakBehavior;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.util.func.NHFunc;
import newhorizon.util.func.NHInterp;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.EffectWrapper;
import newhorizon.util.graphic.OptionalMultiEffect;
import newhorizon.content.NHBullets;
import newhorizon.content.NHColor;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.content.NHItems;
import newhorizon.content.NHStatusEffects;
import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;
import static newhorizon.content.FxPresets.EFFECT_BOTTOM;
import static newhorizon.content.FxPresets.EFFECT_MASK;
import mindustry.gen.Sounds;
import newhorizon.content.*;
import arc.math.Rand;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Lightning;
import mindustry.gen.Bullet;
import mindustry.gen.Hitboxc;
import static arc.graphics.g2d.Lines.lineAngle;
import static newhorizon.content.NHColor.zetaBulletBack;
import static newhorizon.content.NHColor.zetaBulletFront;

public class TurretBullets {
    private static final Rand rand = new Rand();

    public static final Color bloodStarHeat = Items.surgeAlloy.color.cpy().lerp(Color.white, 0.2f);

    public static BulletType
            hyperBlast_linker,
            hyperBlast,
            multipleLauncher_titanium,
            multipleLauncher_thorium,
            multipleLauncher_zeta,
            multipleLauncher_graphite,
            multipleLauncher_presstanium,
            synchro_titanium,
            synchro_tungsten,
            synchro_zeta,
            synchro_fusionEnergy,
            railGun_irayrondPanel,
            railGun_setonAlloy,
            railGun_nodexPlate,
            atomSeparator_beam,
            executor_thermoCorePositive,
            executor_thermoCoreNegative,
            ancientArtillery_fusionEnergy,
            endOfEra_darkEnergy_frag,
            endOfEra_darkEnergy,
            eternity_darkEnergy;

    public static void load() {
        hyperBlast_linker = new NHBasicBulletType() {{
            LightningLinkerPreset preset = LightningLinkerPreset.apply(this);

            preset.effectLightningChance = 0.15f;
            behavior(new DamageConfig() {{
                damage = 220f;
            }});
            behavior(new DrawConfig() {{
                sprite = "bullet";
                backColor = NHColor.thermoPst;
                frontColor = NHColor.thermoPst.cpy().lerp(Color.white, 0.25f);
            }});
            lightColor = lightningColor = NHColor.thermoPst;
            preset.size = 8f;
            preset.range = 200f;

            behavior(new TrailConfig() {{
                trailColor = NHColor.thermoPst;
                trailWidth = 8f;
                trailLength = 20;
            }});

            behavior(new MotionConfig() {{
                speed = 5f;
                drag = 0.085f;
            }});

            preset.linkRange = 280f;

            preset.maxHit = 8;
            //hitSound = Sounds.explosionbig;
            behavior(new SplashConfig() {{
                splashDamage = damage / 4f;
                splashDamageRadius = 120f;
            }});
            lightningDamage = damage / 4f;
            behavior(new LifetimeConfig() {{
                lifetime = 50f;
                scaleLife = false;
            }});

            behavior(new EffectConfig() {{
                hitColor = NHColor.thermoPst;
                despawnEffect = FxBuilder.lightningHitLarge(hitColor);
                hitEffect = new OptionalMultiEffect(
                        FxBuilder.hitSpark(backColor, 65f, 22, splashDamageRadius, 4, 16),
                        FxBuilder.blast(backColor, splashDamageRadius / 2f)
                );
                shootEffect = FxBuilder.hitSpark(backColor, 45f, 12, 60, 3, 8);
                smokeEffect = FxPresets.hugeSmokeGray;
            }});
        }};

        hyperBlast = new NHBasicBulletType(3.3f, 400) {{
            behavior(new LifetimeConfig() {{
                lifetime = 60f;
            }});

            behavior(new TrailConfig() {{
                trailColor = NHItems.thermoCorePositive.color;
                trailLength = 15;
                trailChance = 0.6f;
                trailEffect = FxPresets.trailToGray;
            }});
            drawSize = 250f;

            behavior(new MotionConfig() {{
                speed = 3.3f;
                drag = 0.0075f;
            }});

            behavior(new DrawConfig() {{
                sprite = "bullet";
                backColor = NHItems.thermoCorePositive.color;
                frontColor = Color.white;
                width = 15f;
                height = 37f;
            }});
            behavior(new LightningConfig() {{
                lightningColor = NHItems.thermoCorePositive.color;
                lightning = 3;
                lightningLength = 8;
            }});
            lightColor = NHItems.thermoCorePositive.color;

            behavior(new SplashConfig() {{
                splashDamage = damage * 0.75f;
                splashDamageRadius = 40f;
            }});
            lightningDamage = damage * 0.75f;

            behavior(new ImpactConfig() {{
                knockback = 12f;
                hitShake = 3f;
            }});

            behavior(new EffectConfig() {{
                despawnEffect = hitEffect = FxBuilder.lightningHitLarge(NHItems.thermoCorePositive.color);
                smokeEffect = Fx.shootBigSmoke2;
            }});
            //hitSound = Sounds.beamPlasma;
        }};

        multipleLauncher_titanium = new NHBasicBulletType(4.2f, 20f) {{
            behavior(new DrawConfig() {{
                sprite = "bullet";
                width = height = 8f;
                shrinkY = 0f;
                backColor = Items.titanium.color.cpy().lerp(Color.white, 0.2f);
                frontColor = Items.titanium.color.cpy().lerp(Color.white, 0.2f).cpy().lerp(Color.white, 0.7f);
            }});
            behavior(new MotionConfig() {{
                speed = 4.2f;
                drag = -0.01f;
            }});
            behavior(new ShootConfig() {{
                ammoMultiplier = 3f;
                inaccuracy = 0f;
            }});
            behavior(new LifetimeConfig() {{
                lifetime = 58f;
            }});

            trailColor = Items.titanium.color.cpy().lerp(Color.white, 0.2f);
            lightColor = Items.titanium.color.cpy().lerp(Color.white, 0.2f);

            behavior(new EffectConfig() {{
                hitEffect = FxBuilder.lightningHitSmall(backColor);
                despawnEffect = FxBuilder.shootCircleSmall(backColor);
            }});

            if (NHSetting.enableDetails()) {
                behavior(new TrailConfig() {{
                    trailColor = NHColor.trail;
                    trailWidth = 1f;
                    trailLength = 12;
                }});
            }
            behavior(new PierceConfig() {{
                pierceCap = 1;
            }});
            behavior(new SplashConfig() {{
                splashDamage = damage / 4f;
                splashDamageRadius = 6f;
            }});
        }};

        multipleLauncher_thorium = new NHBasicBulletType(4.2f, 34f) {{
            behavior(new DrawConfig() {{
                sprite = "bullet";
                width = height = 8f;
                shrinkY = 0f;
                backColor = Items.thorium.color.cpy().lerp(Color.white, 0.2f);
                frontColor = Items.thorium.color.cpy().lerp(Color.white, 0.2f).cpy().lerp(Color.white, 0.7f);
            }});
            behavior(new MotionConfig() {{
                speed = 4.2f;
                drag = -0.01f;
            }});
            behavior(new ShootConfig() {{
                ammoMultiplier = 3f;
                inaccuracy = 0f;
            }});
            behavior(new LifetimeConfig() {{
                lifetime = 58f;
            }});

            trailColor = Items.thorium.color.cpy().lerp(Color.white, 0.2f);
            lightColor = Items.thorium.color.cpy().lerp(Color.white, 0.2f);

            behavior(new EffectConfig() {{
                hitEffect = FxBuilder.instHit(backColor, 2, 30f);
                despawnEffect = FxBuilder.shootCircleSmall(backColor);
            }});

            if (NHSetting.enableDetails()) {
                behavior(new TrailConfig() {{
                    trailColor = NHColor.trail;
                    trailWidth = 1f;
                    trailLength = 12;
                }});
            }
            behavior(new PierceConfig() {{
                pierceCap = 2;
            }});
            behavior(new ImpactConfig() {{
                knockback = 8f;
            }});
            behavior(new HomingConfig() {{
                homingPower = 0.08f;
            }});
        }};

        multipleLauncher_zeta = new NHBasicBulletType(4.2f, 36f) {{
            behavior(new DrawConfig() {{
                sprite = "bullet";
                width = height = 8f;
                shrinkY = 0f;
                backColor = NHItems.zeta.color.cpy().lerp(Color.white, 0.2f);
                frontColor = NHItems.zeta.color.cpy().lerp(Color.white, 0.2f).cpy().lerp(Color.white, 0.7f);
            }});
            behavior(new MotionConfig() {{
                speed = 4.2f;
                drag = -0.01f;
            }});
            behavior(new ShootConfig() {{
                ammoMultiplier = 3f;
                inaccuracy = 0f;
            }});
            behavior(new LifetimeConfig() {{
                lifetime = 58f;
            }});

            lightColor = NHItems.zeta.color.cpy().lerp(Color.white, 0.2f);

            if (NHSetting.enableDetails()) {
                behavior(new TrailConfig() {{
                    trailColor = NHColor.trail;
                    trailWidth = 1f;
                    trailLength = 12;
                }});
            }
            behavior(new SplashConfig() {{
                splashDamage = damage / 3f;
                splashDamageRadius = 4f;
            }});
            behavior(new EffectConfig() {{
                hitColor = backColor;
                despawnEffect = Fx.smoke;
                hitEffect = FxPresets.hitSpark;
            }});
            behavior(new LightningConfig() {{
                lightningColor = backColor;
                lightning = 2;
                lightningLength = 10;
                lightningDamage = damage / 2f;
            }});
        }};

        multipleLauncher_graphite = new NHBasicBulletType(4.2f, 12f) {{
            behavior(new DrawConfig() {{
                sprite = "bullet";
                width = height = 8f;
                shrinkY = 0f;
            }});
            behavior(new MotionConfig() {{
                speed = 4.2f;
                drag = -0.01f;
            }});
            behavior(new ShootConfig() {{
                ammoMultiplier = 3f;
                inaccuracy = 0f;
            }});
            behavior(new LifetimeConfig() {{
                lifetime = 58f;
            }});

            if (NHSetting.enableDetails()) {
                behavior(new TrailConfig() {{
                    trailColor = NHColor.trail;
                    trailWidth = 1f;
                    trailLength = 12;
                }});
            }
            behavior(new SplashConfig() {{
                splashDamage = damage / 2f;
                splashDamageRadius = 8f;
            }});
            behavior(new EffectConfig() {{
                hitEffect = Fx.flakExplosion;
                despawnEffect = Fx.flakExplosion;
            }});
        }};

        multipleLauncher_presstanium = new NHBasicBulletType(4.2f, 18f) {
            {
                behavior(new DrawConfig() {{
                    sprite = "bullet";
                    width = height = 8f;
                    shrinkY = 0f;
                    backColor = NHItems.presstanium.color.cpy().lerp(Color.white, 0.3f);
                    frontColor = backColor.cpy().lerp(Color.white, 0.7f);
                }});
                behavior(new MotionConfig() {{
                    speed = 4.2f;
                    drag = -0.01f;
                }});
                behavior(new ShootConfig() {{
                    ammoMultiplier = 10f;
                    inaccuracy = 0f;
                }});
                behavior(new LifetimeConfig() {{
                    lifetime = 58f;
                }});

                trailColor = NHItems.presstanium.color.cpy().lerp(Color.white, 0.3f);
                lightColor = NHItems.presstanium.color.cpy().lerp(Color.white, 0.3f);

                behavior(new EffectConfig() {{
                    hitEffect = FxBuilder.lightningHitSmall(backColor);
                    despawnEffect = FxBuilder.shootCircleSmall(backColor);
                }});

                if (NHSetting.enableDetails()) {
                    behavior(new TrailConfig() {{
                        trailColor = NHColor.trail;
                        trailWidth = 1f;
                        trailLength = 12;
                    }});
                }

                behavior(new PierceConfig() {{
                    pierceCap = 6;
                }});
                behavior(new HomingConfig() {{
                    homingPower = 0.125f;
                    homingRange = 120f;
                }});
                behavior(new SplashConfig() {{
                    splashDamage = damage / 8f;
                    splashDamageRadius = 6f;
                }});
            }

            @Override
            public void update(Bullet b) {
                if (homingPower > 0.0001f && b.time >= homingDelay) {
                    Teamc target = Units.closestTarget(b.team, b.x, b.y, homingRange, e -> !b.collided.contains(e.id), t -> collidesGround);
                    if (target != null) {
                        b.vel.setAngle(Angles.moveToward(b.rotation(), b.angleTo(target), homingPower * Time.delta * 50f));
                    }
                }

                if (trailChance > 0) {
                    if (Mathf.chanceDelta(trailChance)) {
                        trailEffect.at(b.x, b.y, trailParam, trailColor);
                    }
                }
            }
        };

        synchro_titanium = new NHBasicBulletType(8f, 60f) {{
            behavior(new LifetimeConfig() {{
                lifetime = 35f;
            }});
            behavior(new DamageConfig() {{
                damage = 60f;
                shieldDamageMultiplier = 0.5f;
                buildingDamageMultiplier = 1f;
            }});

            behavior(new DrawConfig() {{
                sprite = "bullet";
                width = 8f;
                height = 42f;
                shrinkX = 0f;
                backColor = NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f);
                frontColor = (NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f)).cpy().lerp(Color.white, 0.35f);
            }});

            behavior(new TrailConfig() {{
                trailColor = NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f);
                trailWidth = 1.7f;
                trailLength = 9;
            }});

            lightColor = lightningColor = NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f);

            behavior(new EffectConfig() {{
                hitColor = NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f);
                shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
                smokeEffect = Fx.shootBigSmoke;
                despawnEffect = FxBuilder.square(backColor, 85f, 5, 52, 5);
                hitEffect = FxPresets.hitSparkLarge;
            }});

            behavior(new PierceConfig() {{
                pierceCap = 3;
            }});
            behavior(new ShootConfig() {{
                ammoMultiplier = 4f;
            }});
        }};

        synchro_tungsten = new NHBasicBulletType(7f, 80f) {{
            behavior(new LifetimeConfig() {{
                lifetime = 44f;
            }});
            behavior(new DamageConfig() {{
                damage = 80f;
                shieldDamageMultiplier = 0.5f;
                buildingDamageMultiplier = 1f;
            }});

            behavior(new DrawConfig() {{
                sprite = "bullet";
                width = 8f;
                height = 42f;
                shrinkX = 0f;
                backColor = Items.tungsten.color;
                frontColor = (Items.tungsten.color).cpy().lerp(Color.white, 0.35f);
            }});

            behavior(new TrailConfig() {{
                trailColor = Items.tungsten.color;
                trailWidth = 1.7f;
                trailLength = 9;
            }});

            lightColor = lightningColor = Items.tungsten.color;

            behavior(new EffectConfig() {{
                hitColor = Items.tungsten.color;
                shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
                smokeEffect = Fx.shootBigSmoke;
                despawnEffect = FxBuilder.square(backColor, 85f, 5, 52, 5);
                hitEffect = FxPresets.hitSparkLarge;
            }});

            behavior(new PierceConfig() {{
                pierceCap = 4;
            }});
            behavior(new ShootConfig() {{
                ammoMultiplier = 6f;
                reloadMultiplier = 0.75f;
            }});
            behavior(new RangeConfig() {{
                rangeChange = 40f;
            }});
        }};

        synchro_zeta = new NHBasicBulletType(8f, 120f) {{
            behavior(new LifetimeConfig() {{
                lifetime = 35f;
            }});
            behavior(new DamageConfig() {{
                damage = 120f;
                shieldDamageMultiplier = 0.7f;
                buildingDamageMultiplier = 1f;
            }});

            behavior(new DrawConfig() {{
                sprite = "bullet";
                width = 8f;
                height = 42f;
                shrinkX = 0f;
                backColor = zetaBulletBack;
                frontColor = zetaBulletFront;
            }});

            behavior(new TrailConfig() {{
                trailColor = zetaBulletBack;
                trailWidth = 1.7f;
                trailLength = 9;
            }});

            lightColor = lightningColor = zetaBulletBack;

            behavior(new EffectConfig() {{
                hitColor = zetaBulletBack;
                shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
                smokeEffect = Fx.shootBigSmoke;
                despawnEffect = hitEffect = FxBuilder.square(backColor, 85f, 5, 52, 5);
            }});

            behavior(new PierceConfig() {{
                pierceCap = 6;
            }});
            behavior(new ShootConfig() {{
                ammoMultiplier = 6f;
            }});
            behavior(new StatusConfig() {{
                status = NHStatusEffects.emp2;
                statusDuration = 180f;
            }});
        }};

        synchro_fusionEnergy = new NHBasicBulletType(7f, 180f) {{
            behavior(new LifetimeConfig() {{
                lifetime = 43f;
            }});
            behavior(new DamageConfig() {{
                damage = 180f;
                shieldDamageMultiplier = 0.8f;
                buildingDamageMultiplier = 1f;
            }});

            behavior(new DrawConfig() {{
                sprite = "bullet";
                width = 8f;
                height = 42f;
                shrinkX = 0f;
                backColor = NHItems.fusionEnergy.color;
                frontColor = Color.white;
            }});

            behavior(new TrailConfig() {{
                trailColor = NHItems.fusionEnergy.color;
                trailWidth = 1.7f;
                trailLength = 9;
            }});

            lightColor = lightningColor = NHItems.fusionEnergy.color;

            behavior(new PierceConfig() {{
                pierceCap = 3;
            }});
            behavior(new ShootConfig() {{
                ammoMultiplier = 4f;
                reloadMultiplier = 0.75f;
            }});
            behavior(new RangeConfig() {{
                rangeChange = 40f;
            }});
            behavior(new SplashConfig() {{
                splashDamage = 75f;
                splashDamageRadius = 32f;
            }});
            behavior(new EffectConfig() {{
                hitColor = NHItems.fusionEnergy.color;
                shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
                smokeEffect = Fx.shootBigSmoke;
                despawnEffect = hitEffect =
                    new OptionalMultiEffect(FxBuilder.circleOut(backColor, splashDamageRadius * 1.25f), FxPresets.hitSparkLarge);
            }});
            behavior(new StatusConfig() {{
                status = StatusEffects.melting;
                statusDuration = 180f;
            }});
            makeFire = true;
        }};

        railGun_irayrondPanel = new NHBasicBulletType(35f, 1750f) {{
            behavior(new DamageConfig() {{
                damage = 1750f;
                shieldDamageMultiplier = 0.1f;
                buildingDamageMultiplier = 0.5f;
                pierceArmor = true;
            }});
            behavior(new PierceConfig() {{
                pierce = true;
                pierceBuilding = true;
                pierceCap = 3;
            }});
            behavior(new RangeConfig() {{
                rangeChange = 0f;
            }});
            behavior(new ShootConfig() {{
                ammoMultiplier = 1f;
            }});

            behavior(new DrawConfig() {{
                sprite = "bullet";
                width = 12f;
                height = 36f;
                backColor = NHItems.irayrondPanel.color;
                frontColor = NHItems.irayrondPanel.color;
            }});

            behavior(new TrailConfig() {{
                trailColor = NHItems.irayrondPanel.color;
                trailLength = 20;
                trailWidth = 2f;
                trailInterval = 1f;
                trailRotation = true;
                trailEffect = FxBuilder.instTrail(NHItems.irayrondPanel.color, 60, true);
            }});

            lightColor = NHItems.irayrondPanel.color;

            behavior(new LightningConfig() {{
                lightningColor = NHItems.irayrondPanel.color;
                lightning = 4;
                lightningLength = 6;
                lightningLengthRand = 10;
                lightningDamage = damage / 8f;
            }});

            behavior(new EffectConfig() {{
                hitColor = NHItems.irayrondPanel.color;
                chargeEffect = FxBuilder.railShoot(NHItems.irayrondPanel.color, 620 + rangeChange + 20, 10, 90, 25);
                shootEffect = FxBuilder.instShoot(lightningColor, lightningColor.cpy().lerp(Color.white, 0.2f));
                hitEffect = FxBuilder.instHit(lightningColor);
                smokeEffect = Fx.smokeCloud;
                despawnEffect = new OptionalMultiEffect(FxBuilder.instBomb(lightningColor), FxPresets.hitSparkLarge, FxPresets.square45_6_45);
            }});

            behavior(new ImpactConfig() {{
                hitShake = 8f;
                knockback = 14f;
            }});

            behavior(new SoundConfig() {{
                hitSound = Sounds.explosion;
                despawnSound = Sounds.explosion;
            }});
        }};

        railGun_setonAlloy = new NHBasicBulletType(45f, 500f) {{
            behavior(new DamageConfig() {{
                damage = 500f;
                shieldDamageMultiplier = 0.2f;
                buildingDamageMultiplier = 0.5f;
                pierceArmor = true;
            }});
            behavior(new PierceConfig() {{
                pierce = true;
                pierceBuilding = true;
                pierceCap = 6;
            }});
            behavior(new RangeConfig() {{
                rangeChange = 60f;
            }});
            behavior(new ShootConfig() {{
                ammoMultiplier = 1f;
            }});

            behavior(new DrawConfig() {{
                sprite = "bullet";
                width = 16f;
                height = 50f;
                backColor = NHItems.irayrondPanel.color.cpy().lerp(NHColor.deeperBlue, 0.4f);
                frontColor = NHItems.irayrondPanel.color;
            }});

            behavior(new TrailConfig() {{
                trailColor = NHItems.irayrondPanel.color.cpy().lerp(NHColor.deeperBlue, 0.4f);
                trailLength = 18;
                trailWidth = 2f;
                trailInterval = 1f;
                trailRotation = true;
                trailChance = 0.4f;
                trailEffect = FxBuilder.instTrail(NHItems.irayrondPanel.color.cpy().lerp(NHColor.deeperBlue, 0.4f), 40, true);
            }});

            lightColor = NHItems.irayrondPanel.color.cpy().lerp(NHColor.deeperBlue, 0.4f);

            behavior(new LightningConfig() {{
                lightningColor = NHItems.irayrondPanel.color.cpy().lerp(NHColor.deeperBlue, 0.4f);
                lightning = 4;
                lightningLength = 6;
                lightningLengthRand = 10;
                lightningDamage = damage / 7.5f;
            }});

            behavior(new SplashConfig() {{
                splashDamage = 2000f;
                splashDamageRadius = 80f;
            }});

            behavior(new EffectConfig() {{
                hitColor = NHItems.irayrondPanel.color.cpy().lerp(NHColor.deeperBlue, 0.4f);
                chargeEffect = FxBuilder.railShoot(NHItems.irayrondPanel.color, 620 + rangeChange + 20, 10, 90, 25);
                shootEffect = FxBuilder.instShoot(lightningColor, lightningColor.cpy().lerp(Color.white, 0.2f));
                hitEffect = FxBuilder.instHit(lightningColor, 6, 120);
                smokeEffect = FxPresets.hugeSmokeGray;
                despawnEffect = new OptionalMultiEffect(FxBuilder.instBomb(lightningColor), FxPresets.hitSparkHuge, FxPresets.square45_8_45);
            }});

            behavior(new ImpactConfig() {{
                hitShake = 12f;
                knockback = 22f;
            }});

            behavior(new SoundConfig() {{
                hitSound = Sounds.explosion;
                despawnSound = Sounds.explosion;
            }});
        }};

        railGun_nodexPlate = new NHBasicBulletType(60f, 3250f) {{
            behavior(new DamageConfig() {{
                damage = 3250f;
                shieldDamageMultiplier = 0.5f;
                buildingDamageMultiplier = 0.75f;
                pierceArmor = true;
            }});
            behavior(new PierceConfig() {{
                pierce = true;
                pierceBuilding = true;
                pierceCap = 2;
            }});
            behavior(new RangeConfig() {{
                rangeChange = 120f;
            }});
            behavior(new ShootConfig() {{
                ammoMultiplier = 1f;
            }});

            behavior(new DrawConfig() {{
                sprite = "bullet";
                width = 16f;
                height = 50f;
                backColor = NHItems.irayrondPanel.color.cpy().lerp(NHColor.darkEnrColor, 0.6f);
                frontColor = NHItems.irayrondPanel.color;
            }});

            behavior(new TrailConfig() {{
                trailColor = NHItems.irayrondPanel.color.cpy().lerp(NHColor.darkEnrColor, 0.6f);
                trailLength = 18;
                trailWidth = 2f;
                trailInterval = 1f;
                trailRotation = true;
                trailChance = 0.4f;
                trailEffect = FxBuilder.instTrail(NHItems.irayrondPanel.color.cpy().lerp(NHColor.darkEnrColor, 0.6f), 40, true);
            }});

            lightColor = NHItems.irayrondPanel.color.cpy().lerp(NHColor.darkEnrColor, 0.6f);

            behavior(new LightningConfig() {{
                lightningColor = NHItems.irayrondPanel.color.cpy().lerp(NHColor.darkEnrColor, 0.6f);
                lightning = 6;
                lightningLength = 12;
                lightningLengthRand = 20;
                lightningDamage = damage / 7f;
            }});

            behavior(new SplashConfig() {{
                splashDamage = 2000f;
                splashDamageRadius = 80f;
            }});

            behavior(new EffectConfig() {{
                hitColor = NHItems.irayrondPanel.color.cpy().lerp(NHColor.darkEnrColor, 0.6f);
                chargeEffect = FxBuilder.railShoot(NHItems.darkEnergy.color, 620 + rangeChange + 20, 10, 90, 25);
                shootEffect = FxBuilder.instShoot(lightningColor, lightningColor.cpy().lerp(Color.white, 0.2f));
                hitEffect = FxBuilder.instHit(lightningColor);
                smokeEffect = FxPresets.hugeSmoke;
                despawnEffect = new OptionalMultiEffect(FxBuilder.instBomb(lightningColor), FxBuilder.sharpBlast(backColor, frontColor, 50f, 90f));
            }});

            intervalBullets = 2;
            bulletInterval = 5f;
            intervalBullet = new NHPointBulletType() {{
                behavior(new LightningBehavior());
                behavior(new LightningConfig() {{
                    lightningColor = NHColor.darkEnrColor;
                    lightningLength = 4;
                    lightningLengthRand = 15;
                }});
                trailColor = hitColor = lightColor = NHColor.darkEnrColor;
                behavior(new DamageConfig() {{
                    damage = 200f;
                }});
            }};

            behavior(new ImpactConfig() {{
                hitShake = 22f;
                knockback = 32f;
            }});

            behavior(new SoundConfig() {{
                hitSound = Sounds.explosion;
                despawnSound = Sounds.explosion;
            }});
        }};

        atomSeparator_beam = new ContinuousFlameBulletType(300) {
            {
                shake = 3;
                hitColor = flareColor = lightColor = lightningColor = NHColor.lightSkyBack;
                colors = new Color[]{
                        NHColor.lightSkyBack.cpy().mul(0.75f, 0.85f, 1f, 0.65f),
                        NHColor.lightSkyBack.cpy().mul(1f, 1f, 1f, 0.65f),
                        NHColor.lightSkyBack.cpy().lerp(NHColor.deeperBlue, 0.5f),
                        NHColor.deeperBlue
                };
                width = 6;
                length = 380f;
                oscScl = 0.9f;
                oscMag *= 2f;
                lifetime = 35f;
                lightning = 4;
                lightningLength = 2;
                lightningLengthRand = 18;
                flareLength = 75;
                flareWidth = 6;
                hitEffect = FxBuilder.shootCircleSmall(NHColor.lightSkyBack);
                shootEffect = FxBuilder.lightningHitLarge(NHColor.lightSkyBack);
                lightningDamage = damage / 6f;
                despawnHit = false;
                pierceArmor = true;
            }

            @Override
            public void update(Bullet b) {
                super.update(b);

                if (Mathf.chanceDelta(0.11)) for (int i = 0; i < lightning; i++) {
                    Lightning.create(b, lightningColor, lightningDamage < 0 ? damage : lightningDamage, b.x, b.y,
                            b.rotation() + Mathf.range(lightningCone / 2) + lightningAngle,
                            lightningLength + Mathf.random(lightningLengthRand));
                }
            }

            @Override
            public void hit(Bullet b, float x, float y) {
                hitEffect.at(x, y, b.rotation(), hitColor);
                hitSound.at(x, y, hitSoundPitch, hitSoundVolume);

                Effect.shake(hitShake, hitShake, b);

                Lightning.create(b, lightningColor, lightningDamage < 0 ? damage : lightningDamage, x, y,
                        b.rotation() + Mathf.range(lightningCone / 2) + lightningAngle,
                        lightningLength + Mathf.random(lightningLengthRand));
            }
        };

        executor_thermoCorePositive = new NHBasicBulletType(0.85f, 280f, NHBullets.CIRCLE_BOLT) {{
            behavior(new DrawConfig() {{
                sprite = NHBullets.CIRCLE_BOLT;
                backColor = NHItems.thermoCorePositive.color.cpy().lerp(Color.white, 0.15f);
                frontColor = Color.white;
                shrinkX = shrinkY = 0f;
                width = height = 9f;
            }});

            behavior(new LightningConfig() {{
                lightningColor = NHItems.thermoCorePositive.color.cpy().lerp(Color.white, 0.15f);
                lightningCone = 360f;
                lightningLength = 4;
                lightningLengthRand = 12;
                lightning = 3;
                lightningDamage = damage * 0.65f;
            }});

            behavior(new ImpactConfig() {{
                hitShake = despawnShake = 2f;
            }});
            behavior(new EffectConfig() {{
                shootEffect = FxBuilder.shootCircleSmall(backColor);
                smokeEffect = Fx.none;
                hitEffect = FxBuilder.crossBlast(backColor);
                despawnEffect = FxBuilder.hyperBlast(backColor);
            }});
            behavior(new TrailConfig() {{
                trailColor = NHItems.thermoCorePositive.color.cpy().lerp(Color.white, 0.15f);
                trailEffect = Fx.none;
                trailChance = 0f;
                trailLength = 15;
                trailWidth = 2.2f;
            }});
            behavior(new LightRenderConfig() {{
                lightColor = NHItems.thermoCorePositive.color.cpy().lerp(Color.white, 0.15f);
                lightRadius = 45f;
                lightOpacity = 0.55f;
                drawSize = 300f;
            }});

            behavior(new AccelBehavior(0.1f, 14f, 0.1f, 0.85f));
            behavior(new LifetimeConfig() {{
                lifetime = 64f;
            }});
            behavior(new ShootConfig() {{
                ammoMultiplier = 4f;
            }});
            behavior(new HomingConfig() {{
                homingPower = 0.165f;
                homingRange = 600f;
                homingDelay = 33f;
            }});
            behavior(new SplashConfig() {{
                splashDamageRadius = 30f;
                splashDamage = 0.65f * damage;
            }});
        }};

        executor_thermoCoreNegative = new NHBasicBulletType(3.85f, 200f, "bullet") {{
            behavior(new DrawConfig() {{
                sprite = "bullet";
                backColor = NHItems.thermoCoreNegative.color;
                frontColor = Color.white;
                shrinkX = shrinkY = 0f;
                width = 11f;
                height = 46f;
            }});

            behavior(new LightningConfig() {{
                lightningColor = NHItems.thermoCoreNegative.color;
                lightningCone = 360f;
                lightningLength = 4;
                lightningLengthRand = 12;
                lightning = 3;
                lightningDamage = damage * 0.85f;
            }});

            behavior(new ImpactConfig() {{
                knockback = 4f;
                hitShake = despawnShake = 5f;
            }});
            behavior(new EffectConfig() {{
                shootEffect = FxBuilder.shootCircleSmall(backColor);
                smokeEffect = Fx.none;
                hitEffect = FxBuilder.lightningHitLarge(backColor);
                despawnEffect = FxBuilder.crossBlast(backColor);
            }});
            behavior(new TrailConfig() {{
                trailColor = NHItems.thermoCoreNegative.color;
                trailEffect = Fx.none;
                trailChance = 0f;
                trailLength = 15;
                trailWidth = 1.5f;
            }});
            behavior(new LightRenderConfig() {{
                lightColor = NHItems.thermoCoreNegative.color;
                lightRadius = 45f;
                lightOpacity = 0.55f;
                drawSize = 300f;
            }});

            behavior(new AccelBehavior(0.1f, 18f, 0.1f, 0.85f));
            behavior(new LifetimeConfig() {{
                lifetime = 60f;
            }});
            behavior(new RangeConfig() {{
                rangeChange = 120f;
            }});
            behavior(new ShootConfig() {{
                ammoMultiplier = 8f;
                reloadMultiplier = 1.25f;
            }});
            behavior(new PierceConfig() {{
                pierceCap = 4;
            }});
            behavior(new SplashConfig() {{
                splashDamageRadius = 120f;
                splashDamage = 0.85f * damage;
            }});
        }};

        ancientArtillery_fusionEnergy = new NHBasicBulletType(7f, 6000f, NHBullets.MISSILE_LARGE) {{
            behavior(new DamageConfig() {{
                damage = 6000f;
                shieldDamageMultiplier = 7000f / 6000f;
            }});
            behavior(new DrawConfig() {{
                sprite = NHBullets.MISSILE_LARGE;
                backColor = NHColor.ancientLightMid;
                frontColor = NHColor.ancientLight;
                shrinkY = shrinkX = 0.33f;
                width = 17f;
                height = 55f;
            }});

            behavior(new TrailConfig() {{
                trailColor = NHColor.ancientLightMid;
                trailEffect = FxPresets.hugeTrail;
                trailParam = 6f;
                trailChance = 0.2f;
                trailInterval = 3;
                trailWidth = 5f;
                trailLength = 55;
                trailInterp = Interp.slope;
            }});

            lightColor = NHColor.ancientLightMid;

            behavior(new LifetimeConfig() {{
                lifetime = 200f;
                scaleLife = true;
            }});

            behavior(new LightningConfig() {{
                lightningColor = NHColor.ancientLightMid;
                lightning = 6;
                lightningLength = lightningLengthRand = 22;
                lightningDamage = damage / 15f;
            }});

            behavior(new SplashConfig() {{
                splashDamage = damage;
                splashDamageRadius = 120f;
                scaledSplashDamage = true;
            }});

            behavior(new CollideConfig() {{
                despawnHit = true;
                collides = false;
            }});

            behavior(new ImpactConfig() {{
                despawnShake = hitShake = 12f;
            }});

            behavior(new EffectConfig() {{
                hitColor = NHColor.ancientLightMid;
                hitEffect = new MultiEffect(
                        FxBuilder.square(hitColor, 200, 20, splashDamageRadius + 80, 10),
                        FxPresets.lightningHitLarge,
                        FxBuilder.hitSpark(hitColor, 130, 85, splashDamageRadius * 1.5f, 2.2f, 10f),
                        FxBuilder.subEffect(140, splashDamageRadius + 12, 33, 34f, Interp.pow2Out, (i, x, y, rot, fin) -> {
                            float fout = Interp.pow2Out.apply(1 - fin);
                            for (int s : Mathf.signs) {
                                Drawf.tri(x, y, 12 * fout, 45 * Mathf.curve(fin, 0, 0.1f) * FxBuilder.fout(fin, 0.25f), rot + s * 90);
                            }
                        })
                );
                despawnEffect = FxBuilder.circleOut(145f, splashDamageRadius + 15f, 3f);
                shootEffect = EffectWrapper.wrap(FxPresets.missileShoot, hitColor);//FxBuilder.blast(hitColor, 45f);
                smokeEffect = FxBuilder.instShoot(hitColor, frontColor);
            }});

            behavior(new SoundConfig() {{
                despawnSound = hitSound = Sounds.explosion;
            }});

            fragBullets = 22;
            fragBullet = new NHBasicBulletType(2f, 300, NHBullets.CIRCLE_BOLT) {{
                behavior(new DrawConfig() {{
                    sprite = NHBullets.CIRCLE_BOLT;
                    width = height = 10f;
                    shrinkY = shrinkX = 0.7f;
                    backColor = NHColor.ancientLightMid;
                    frontColor = NHColor.ancientLight;
                }});
                behavior(new TrailConfig() {{
                    trailColor = NHColor.ancientLightMid;
                    trailEffect = Fx.missileTrail;
                    trailParam = 3.5f;
                    trailWidth = 5f;
                    trailLength = 35;
                    trailInterp = Interp.slope;
                }});
                behavior(new SplashConfig() {{
                    splashDamage = 80f;
                    splashDamageRadius = 40f;
                }});
                behavior(new LifetimeConfig() {{
                    lifetime = 18f;
                }});
                behavior(new LightningConfig() {{
                    lightningColor = NHColor.ancientLightMid;
                    lightning = 2;
                    lightningLength = lightningLengthRand = 4;
                    lightningDamage = 30f;
                }});
                behavior(new ImpactConfig() {{
                    despawnShake = hitShake = 4f;
                }});
                behavior(new SoundConfig() {{
                    hitSoundVolume = 1f / 2.2f;
                    despawnSound = hitSound = Sounds.explosionDull;
                }});
                behavior(new EffectConfig() {{
                    hitColor = NHColor.ancientLightMid;
                    despawnEffect = FxBuilder.blast(hitColor, 40f);
                    hitEffect = FxPresets.hitSparkHuge;
                }});
            }};

            fragLifeMax = 5f;
            fragLifeMin = 1.5f;
            fragVelocityMax = 2f;
            fragVelocityMin = 0.35f;
        }};

        endOfEra_darkEnergy_frag = new NHBasicBulletType(3.75f, 200, "shell") {{
            behavior(new FlakBehavior());

            behavior(new DrawConfig() {{
                sprite = "shell";
                backColor = NHColor.darkEnrColor;
                frontColor = NHColor.darkEnrFront;
                width = 17f;
                height = 42f;
            }});

            behavior(new TrailConfig() {{
                trailColor = NHColor.darkEnrColor;
                trailLength = 14;
                trailWidth = 2.7f;
                trailRotation = true;
                trailInterval = 3;
                trailEffect = FxBuilder.polyTrail(4.65f, 22f);
                trailChance = 0f;
            }});

            lightColor = NHColor.darkEnrColor;

            behavior(new EffectConfig() {{
                hitColor = NHColor.darkEnrColor;
                despawnEffect = hitEffect = FxPresets.darkErnExplosion;
                smokeEffect = Fx.shootBigSmoke2;
            }});

            behavior(new ImpactConfig() {{
                knockback = 12f;
                hitShake = 8f;
            }});
            behavior(new LifetimeConfig() {{
                lifetime = 90f;
            }});
            behavior(new CollideConfig() {{
                collidesGround = false;
                collidesTiles = false;
            }});
            behavior(new SplashConfig() {{
                splashDamage = damage * 0.6f;
                splashDamageRadius = 60f;
            }});
            behavior(new LightningConfig() {{
                lightningColor = NHColor.darkEnrColor;
                lightning = 3;
                lightningLength = 8;
            }});
            behavior(new StatusConfig() {{
                status = StatusEffects.sapped;
                statusDuration = 60f * 10f;
            }});
        }};

        endOfEra_darkEnergy = new NHBasicBulletType(2.75f, 200) {
            LightningLinkerPreset preset = LightningLinkerPreset.apply(this);

            {
                behavior(new TrailConfig() {{
                    trailColor = NHColor.darkEnrColor;
                    trailWidth = 4.5f;
                    trailLength = 66;
                    trailEffect = FxPresets.hitSparkHuge;
                    trailInterval = 5;
                }});

                chargeEffect = new OptionalMultiEffect(
                        new Effect(130f, e -> {
                            Color base = FxBuilder.energyColor(e.color);
                            Color dark = FxBuilder.energyDark(base);
                            rand.setSeed(e.id);
                            randLenVectors(e.id, 12, 140f * e.fout(Interp.pow3Out), (x, y) -> {
                                color(base);
                                float rad = rand.random(9f, 18f);
                                float scl = rand.random(0.6f, 1f);
                                float dx = e.x + scl * x, dy = e.y + scl * y;
                                Fill.circle(dx, dy, e.fin() * rad);
                                color(dark);
                                Draw.z(FxPresets.EFFECT_MASK);
                                Fill.circle(dx, dy, e.fin() * rad / 1.8f);
                                Draw.z(FxPresets.EFFECT_BOTTOM);
                                Fill.circle(dx, dy, e.fin() * rad / 1.8f);
                                Draw.z(Layer.effect);
                                Drawf.light(dx, dy, e.fin() * rad * 1.5f, base, 0.7f);
                            });
                        }),
                        FxPresets.darkEnergyChargeBegin
                );

                behavior(new DrawConfig() {{
                    sprite = "bullet";
                    backColor = NHColor.darkEnrColor;
                    frontColor = NHColor.darkEnr;
                }});
                lightColor = lightningColor = hitColor = NHColor.darkEnrColor;
                preset.spreadEffect = preset.slopeEffect = Fx.none;
                preset.randomGenerateRange = 340f;
                preset.randomLightningNum = 3;
                preset.linkRange = 280f;
                preset.range = 800f;

                drawSize = 500f;

                behavior(new MotionConfig() {{
                    speed = 2.75f;
                    drag = 0.0035f;
                }});
                NHBullets.frag(this, endOfEra_darkEnergy_frag, 14, 0.3f, 1f, 0.3f, 1.25f);
                intervalBullets = 2;
                intervalBullet = endOfEra_darkEnergy_frag;
                behavior(new SoundConfig() {{
                    hitSound = Sounds.explosion;
                }});
                behavior(new SplashConfig() {{
                    splashDamage = 1000f;
                    splashDamageRadius = 120f;
                }});
                lightningDamage = 375f;

                behavior(new CollideConfig() {{
                    collidesTiles = true;
                    collides = false;
                }});
                pierce = false;
                behavior(new ShootConfig() {{
                    ammoMultiplier = 1f;
                }});
                behavior(new LifetimeConfig() {{
                    lifetime = 300f;
                }});
                despawnEffect = FxBuilder.energyCircleOut(splashDamageRadius * 1.5f);
                hitEffect = FxPresets.largeDarkEnergyHit;
                shootEffect = FxPresets.darkEnergyShootBig;
                smokeEffect = FxPresets.darkEnergySmokeBig;
                preset.hitSpacing = 3;
            }

            @Override
            public void update(Bullet b) {
                super.update(b);

                if (NHSetting.enableDetails() && b.timer(1, 6)) for (int j = 0; j < 2; j++) {
                    NHFunc.randFadeLightningEffect(b.x, b.y, Mathf.random(360), Mathf.random(7, 12), backColor, Mathf.chance(0.5));
                }
            }

            @Override
            public void draw(Bullet b) {
                Draw.color(backColor);
                DrawFunc.surround(b.id, b.x, b.y, preset.size * 1.45f, 14, 7, 11, (b.fin(NHInterp.parabola4Reversed) + 1f) / 2 * b.fout(0.1f));

                drawTrail(b);

                color(backColor);
                Fill.circle(b.x, b.y, preset.size);

                Draw.z(FxPresets.EFFECT_MASK);
                color(frontColor);
                Fill.circle(b.x, b.y, preset.size * 0.62f);
                Draw.z(FxPresets.EFFECT_BOTTOM);
                color(frontColor);
                Fill.circle(b.x, b.y, preset.size * 0.66f);
                Draw.z(Layer.bullet);

                Drawf.light(b.x, b.y, preset.size * 1.85f, backColor, 0.7f);
            }
        };

        eternity_darkEnergy = new NHBasicBulletType(10f, 1000f) {
            {
                behavior(new AccelBehavior(6f, -5.9f, 0.1f, 0.75f, Interp.pow2));

                drawSize = 1200f;
                behavior(new DrawConfig() {{
                    sprite = "bullet";
                    width = height = shrinkX = shrinkY = 0f;
                }});
                behavior(new CollideConfig() {{
                    collides = false;
                    despawnHit = false;
                    collidesAir = collidesGround = collidesTiles = true;
                    hittable = false;
                }});

                behavior(new TrailConfig() {{
                    trailColor = NHColor.darkEnrColor;
                    trailWidth = 12f;
                    trailLength = 120;
                    trailInterp = Interp.pow10Out;
                }});

                behavior(new SoundConfig() {{
                    despawnSound = Sounds.explosionQuad;
                    hitSound = Sounds.explosion;
                }});
                behavior(new ImpactConfig() {{
                    hitShake = 60f;
                    despawnShake = 100f;
                }});
                behavior(new LightningConfig() {{
                    lightningColor = NHColor.darkEnrColor;
                    lightning = 12;
                    lightningDamage = 2000f;
                    lightningLength = 50;
                    lightningLengthRand = 80;
                }});

                behavior(new StatusConfig() {{
                    status = NHStatusEffects.end;
                    statusDuration = 1200f;
                }});
                //					ammoMultiplier = 0.1f;

                NHBullets.frag(this, endOfEra_darkEnergy, 1, 0.5f, 0.7f, 0.4f, 0.6f);
                /*
                intervalBullet =new AccelBulletType(4f, 2000) {
                {
                    width = 44f;
                    height = 80f;

                    velocityBegin = 2f;
                    velocityIncrease = 11f;
                    accelInterp = NHInterp.inOut;
                    accelerateBegin = 0.045f;
                    accelerateEnd = 0.675f;

                    pierceCap = 3;
                    splashDamage = damage / 4;
                    splashDamageRadius = 24f;

                    trailLength = 30;
                    trailWidth = 3f;

                    lifetime = 100f;

                    trailEffect = FxPresets.trailFromWhite;

                    pierceArmor = true;
                    trailRotation = false;
                    trailChance = 0.35f;
                    trailParam = 4f;

                    homingRange = 640F;
                    homingPower = 0.12f;
                    homingDelay = 6;

                    lightning = 3;
                    lightningLengthRand = 10;
                    lightningLength = 5;
                    lightningDamage = damage / 4;

                    shootEffect = smokeEffect = Fx.none;
                    hitEffect = new OptionalMultiEffect(FxBuilder.hit_darkEnergy_endOfEra(NHColor.darkEnrColor), FxPresets.hitSparkLarge);
                    despawnEffect = new OptionalMultiEffect(
                            FxBuilder.crossBlast(NHColor.darkEnrColor, 80),
                            FxBuilder.circleOut(NHColor.darkEnrColor, 60)
                    );

                    despawnHit = false;

                    rangeOverride = 480f;
                }

                @Override
                public void update(Bullet b) {
                    super.update(b);
                }

                public void updateTrailEffects(Bullet b) {
                    if (trailChance > 0) {
                        if (Mathf.chanceDelta(trailChance)) {
                            trailEffect.at(b.x, b.y, trailRotation ? b.rotation() : trailParam,  NHColor.darkEnrColor);
                        }
                    }

                    if (trailInterval > 0f) {
                        if (b.timer(0, trailInterval)) {
                            trailEffect.at(b.x, b.y, trailRotation ? b.rotation() : trailParam,  NHColor.darkEnrColor);
                        }
                    }
                }

                @Override
                public void hit(Bullet b, float x, float y) {
                    b.hit = true;
                    hitEffect.at(x, y, b.rotation(), NHColor.darkEnrColor);
                    hitSound.at(x, y, hitSoundPitch, hitSoundVolume);

                    Effect.shake(hitShake, hitShake, b);

                    if (splashDamageRadius > 0 && !b.absorbed) {
                        Damage.damage(b.team, x, y, splashDamageRadius, splashDamage * b.damageMultiplier(), collidesAir, collidesGround);

                        if (status != StatusEffects.none) {
                            Damage.status(b.team, x, y, splashDamageRadius, status, statusDuration, collidesAir, collidesGround);
                        }
                    }

                    for (int i = 0; i < lightning; i++)
                        Lightning.create(b,NHColor.darkEnrColor, lightningDamage < 0 ? damage : lightningDamage, b.x, b.y, b.rotation() + Mathf.range(lightningCone / 2) + lightningAngle, lightningLength + Mathf.random(lightningLengthRand));

                    if (!(b.owner instanceof Unit)) return;
                    Unit from = (Unit) b.owner;
                    if (from.dead || !from.isAdded() || from.healthf() > 0.99f) return;
                    FxPresets.chainLightningFade.at(b.x, b.y, Mathf.random(12, 20), NHColor.darkEnrColor, from);
                    from.heal(damage / 8);
                }

                @Override
                public void despawned(Bullet b) {
                    despawnEffect.at(b.x, b.y, b.rotation(), NHColor.darkEnrColor);
                    Effect.shake(despawnShake, despawnShake, b);
                }

                @Override
                public void removed(Bullet b) {
                    if (trailLength > 0 && b.trail != null && b.trail.size() > 0) {
                        Fx.trailFade.at(b.x, b.y, trailWidth, NHColor.darkEnrColor, b.trail.copy());
                    }
                }

                @Override
                public void init(Bullet b) {
                    super.init(b);

                    b.vel.rotate(NHFunc.rand(b.id).random(360));
                }

                @Override
                public void draw(Bullet b) {
                    Tmp.c1.set(NHColor.darkEnrColor).lerp(Color.white, Mathf.absin(4f, 0.3f));

                    if (trailLength > 0 && b.trail != null) {
                        float z = Draw.z();
                        Draw.z(z - 0.01f);
                        b.trail.draw(Tmp.c1, trailWidth);
                        Draw.z(z);
                    }

                    Draw.color(NHColor.darkEnrColor, Color.white, 0.35f);
                    DrawFunc.arrow(b.x, b.y, 5, 35, -6, b.rotation());
                    Draw.color(Tmp.c1);
                    DrawFunc.arrow(b.x, b.y, 5, 35, 12, b.rotation());

                    Draw.reset();
                }
            };
                */
                //bulletInterval = 3f;
                //intervalRandomSpread = 20f;
                //intervalBullets = 2;
                //intervalAngle = 360f;
                //intervalSpread = 360f;

                behavior(new ShootConfig() {{
                    ammoMultiplier = 1f;
                }});

                behavior(new LifetimeConfig() {{
                    scaleLife = true;
                }});
                behavior(new SplashConfig() {{
                    splashDamage = 4000f;
                    splashDamageRadius = 400f;
                }});
                hitColor = lightColor = NHColor.darkEnrColor;
                Effect effect = FxBuilder.crossBlast(hitColor, 420f, 45, 180f);
                despawnEffect = FxBuilder.circleOut(hitColor, splashDamageRadius);
                hitEffect = new OptionalMultiEffect(
                        FxBuilder.blast(hitColor, 200f),
                        new Effect(180f, 600f, e -> {
                            float rad = 120f;

                            float f = (e.fin(Interp.pow10Out) + 8) / 9 * Mathf.curve(Interp.slowFast.apply(e.fout(0.75f)), 0f, 0.85f);

                            Draw.alpha(0.9f * e.foutpowdown());
                            Draw.color(Color.white, e.color, e.fin() + 0.6f);
                            Fill.circle(e.x, e.y, rad * f);

                            e.scaled(45f, i -> {
                                Lines.stroke(7f * i.fout());
                                Lines.circle(i.x, i.y, rad * 3f * i.finpowdown());
                                Lines.circle(i.x, i.y, rad * 2f * i.finpowdown());
                            });

                            Draw.color(Color.white);
                            Fill.circle(e.x, e.y, rad * f * 0.75f);

                            Drawf.light(e.x, e.y, rad * f * 2f, Draw.getColor(), 0.7f);
                        }).layer(Layer.effect + 0.001f),
                        effect,
                        new Effect(260, 460f, e -> {
                            Draw.blend(Blending.additive);
                            Draw.z(Layer.flyingUnit - 0.8f);
                            float radius = e.fin(Interp.pow3Out) * 230;
                            Fill.light(e.x, e.y, circleVertices(radius), radius, Color.clear, Tmp.c1.set(NHColor.darkEnrColor).a(e.fout(Interp.pow10Out)));
                            Draw.blend();
                        })
                );
            }

            @Override
            public void draw(Bullet b) {
                super.draw(b);

                Draw.color(NHColor.darkEnrColor, Color.white, b.fout() * 0.25f);

                float rand = Mathf.randomSeed(b.id, 60f);
                float extend = Mathf.curve(b.fin(Interp.pow10Out), 0.075f, 1f);
                float rot = b.fout(Interp.pow10In);

                float chargeCircleFrontRad = 20;
                float width = chargeCircleFrontRad * 1.2f;
                Fill.circle(b.x, b.y, width * (b.fout() + 4) / 3.5f);

                float rotAngle = b.fdata;

                for (int i : Mathf.signs) {
                    DrawFunc.tri(b.x, b.y, width * b.foutpowdown(), 200 + 570 * extend, rotAngle + 90 * i - 45);
                }

                for (int i : Mathf.signs) {
                    DrawFunc.tri(b.x, b.y, width * b.foutpowdown(), 200 + 570 * extend, rotAngle + 90 * i + 45);
                }

                if (NHSetting.enableDetails()) {
                    float cameraFin = (1 + 2 * DrawFunc.cameraDstScl(b.x, b.y, Vars.mobile ? 200 : 320)) / 3f;
                    float triWidth = b.fout() * chargeCircleFrontRad * cameraFin;

                    for (int i : Mathf.signs) {
                        Fill.tri(
                                b.x, b.y + triWidth,
                                b.x, b.y - triWidth,
                                b.x + i * cameraFin * chargeCircleFrontRad * (23 + Mathf.absin(10f, 0.75f)) * (b.fout() * 1.25f + 1f),
                                b.y
                        );
                    }
                }

                float rad = splashDamageRadius * b.fin(Interp.pow5Out) * Interp.circleOut.apply(b.fout(0.15f));
                Lines.stroke(8f * b.fin(Interp.pow2Out));
                Lines.circle(b.x, b.y, rad);

                Draw.color(Color.white);
                Fill.circle(b.x, b.y, width * (b.fout() + 4) / 5.5f);

                Drawf.light(b.x, b.y, rad, hitColor, 0.5f);
            }

            @Override
            public void init(Bullet b) {
                super.init(b);
                b.fdata = Mathf.randomSeed(b.id, 90);
            }

            @Override
            public void update(Bullet b) {
                super.update(b);
                b.fdata += b.vel.len() / 3f;
            }

            @Override
            public void despawned(Bullet b) {
                super.despawned(b);

                float rad = 120;
                float spacing = 3f;

                Angles.randLenVectors(b.id, 8, splashDamageRadius / 1.25f, (x, y) -> {
                    float nowX = b.x + x;
                    float nowY = b.y + y;

                    //					hitEffect.at(nowX, nowY, 0, hitColor);
                    //					hit(b, nowX, nowY);

                    Vec2 vec2 = new Vec2(nowX, nowY);
                    Team team = b.team;
                    float mul = b.damageMultiplier();
                    Time.run(Mathf.random(6f, 24f) + Mathf.sqrt(x * x + y * y) / splashDamageRadius * 3f, () -> {
                        if (Mathf.chanceDelta(0.4f)) hitSound.at(vec2.x, vec2.y, hitSoundPitch, hitSoundVolume);
                        despawnSound.at(vec2);
                        Effect.shake(hitShake, hitShake, vec2);

                        for (int i = 0; i < lightning / 2; i++) {
                            Lightning.create(
                                    team, lightningColor, lightningDamage, vec2.x, vec2.y, Mathf.random(360f),
                                    lightningLength + Mathf.random(lightningLengthRand)
                            );
                        }

                        hitEffect.at(vec2.x, vec2.y, 0, hitColor);
                        hitSound.at(vec2.x, vec2.y, hitSoundPitch, hitSoundVolume);

                        if (fragBullet != null) {
                            for (int i = 0; i < fragBullets; i++) {
                                fragBullet.create(
                                        team.cores().firstOpt(), team, vec2.x, vec2.y, Mathf.random(360),
                                        Mathf.random(fragVelocityMin, fragVelocityMax), Mathf.random(fragLifeMin, fragLifeMax)
                                );
                            }
                        }

                        if (splashDamageRadius > 0 && !b.absorbed) {
                            Damage.damage(team, vec2.x, vec2.y, splashDamageRadius, splashDamage * mul, collidesAir, collidesGround);

                            if (status != StatusEffects.none) {
                                Damage.status(team, vec2.x, vec2.y, splashDamageRadius, status, statusDuration, collidesAir, collidesGround);
                            }
                        }
                    });
                });
            }
        };
    }
}