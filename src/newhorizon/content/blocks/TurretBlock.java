package newhorizon.content.blocks;

import newhorizon.expand.bullets.*;


import arc.graphics.Blending;
import arc.graphics.g2d.*;
import arc.math.Rand;
import arc.math.geom.Position;
import arc.math.geom.Rect;
import arc.scene.ui.layout.Scl;
import arc.struct.Seq;
import arc.util.pooling.Pools;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Fire;
import mindustry.graphics.Trail;
import mindustry.type.UnitType;
import mindustry.ui.Fonts;
import newhorizon.NHSetting;
import newhorizon.expand.entities.UltFire;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.NHTrail;
import newhorizon.util.graphic.NHTrailPolyRenderer;
import newhorizon.util.struct.Vec2Seq;
import static arc.graphics.g2d.Draw.rect;
import static arc.graphics.g2d.Draw.*;
import static arc.graphics.g2d.Lines.*;
import static mindustry.Vars.state;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.bullets.config.*;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.content.StatusEffects;
import mindustry.entities.Effect;
import mindustry.entities.UnitSorts;
import mindustry.entities.Units;
import mindustry.entities.bullet.ArtilleryBulletType;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.ShrapnelBulletType;
import mindustry.entities.part.HaloPart;
import mindustry.entities.part.RegionPart;
import mindustry.entities.pattern.*;
import mindustry.game.Team;
import mindustry.gen.Bullet;
import mindustry.gen.Hitboxc;
import mindustry.gen.Sounds;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.blocks.defense.turrets.ItemTurret;
import mindustry.world.blocks.defense.turrets.LaserTurret;
import mindustry.world.blocks.defense.turrets.PointDefenseTurret;
import mindustry.world.blocks.defense.turrets.PowerTurret;
import mindustry.world.consumers.ConsumeCoolant;
import mindustry.world.consumers.ConsumeLiquid;
import mindustry.world.draw.DrawTurret;
import mindustry.world.meta.BuildVisibility;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;
import newhorizon.NewHorizon;
import newhorizon.content.*;
import newhorizon.content.bullets.AirRaidBullets;
import newhorizon.content.bullets.SpecialBullets;
import newhorizon.content.bullets.TurretBullets;
import static newhorizon.content.bullets.TurretBullets.*;
import newhorizon.expand.block.turrets.CaptureableTurret;
import newhorizon.expand.block.drawer.ArcCharge;
import newhorizon.expand.block.drawer.DrawArrowSequence;
import newhorizon.expand.block.drawer.FlipRegionPart;
import newhorizon.expand.block.turrets.ContinuousOverheatTurret;
import newhorizon.expand.block.turrets.FiringSlowTurret;
import newhorizon.expand.block.turrets.MultTractorBeamTurret;
import newhorizon.expand.block.turrets.SpeedupTurret;
import newhorizon.expand.block.turrets.Webber;
import newhorizon.expand.block.turrets.AdaptedShootHelix;
import newhorizon.expand.bullets.type.ChainBulletType;
import newhorizon.expand.bullets.type.DelayedPointBulletType;
import newhorizon.expand.bullets.behavior.common.AccelBehavior;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.expand.bullets.drawer.AdaptLaserDrawer;
import newhorizon.expand.game.NHPartProgress;
import newhorizon.expand.game.NHUnitSorts;
import newhorizon.util.func.NHFunc;
import newhorizon.util.func.NHInterp;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.EffectWrapper;
import newhorizon.util.graphic.OptionalMultiEffect;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.lineAngle;
import static arc.math.Angles.randLenVectors;
import static mindustry.Vars.tilesize;
import static mindustry.entities.part.DrawPart.PartProgress.smoothReload;
import static mindustry.type.ItemStack.with;

public class TurretBlock {
    public static Block
            thermo,
            beam, pulse,
            antiBulletTurret, antibody, argmot, gravity, interferon, multipleLauncher, slavio, synchro, webber,
            bombard, dendrite, electro, hive, prism, railGun, vortex,
            atomSeparator, bloodStar, concentration,
            executor,
            ancientArtillery, endOfEra,
            eternity;

    public static void load() {
        thermo = new PowerTurret("thermo-turret") {{
            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.titanium, 20,
                    NHItems.silicon, 25
            ));

            size = 1;
            health = 500;
            range = 160f;
            reload = 60f;
            inaccuracy = 3f;
            shootCone = 50f;
            rotateSpeed = 8f;
            velocityRnd = 0.15f;

            shootEffect = FxBuilder.shootCirclePractice(2f);
            smokeEffect = Fx.none;
            shootSound = NHSounds.shootBlaster3;

            shootType = new NHBasicBulletType() {{
                behavior(
                        new DamageConfig(25f) {{
                            knockback = 0.5f;
                            shieldDamageMultiplier = 40f / 25f;
                        }},
                        new MotionConfig(6.5f, 30f),
                        new DrawConfig(5f, 20f) {{
                            drawSize = 120f;
                            backColor = Pal.lancerLaser;
                            frontColor = Color.white;
                            hitColor = Pal.lancerLaser;
                        }},
                        new HomingConfig() {{
                            homingDelay = 5f;
                            homingPower = 0.2f;
                            homingRange = 80f;
                        }},
                        new MultiTrailBehavior() {{
                            VanillaTrailType trail = vanilla();
                            trail.width = 1.25f;
                            trail.length = 4;
                            trail.color = Pal.lancerLaser;
                            trail.chance = 0.2f;
                            trail.effect = new Effect(10f, e -> {
                                color(e.color);
                                Fill.circle(e.x, e.y, e.rotation * e.fout());
                            });
                        }}
                );
                hitEffect = despawnEffect = new Effect(12f, e -> {
                    Draw.color(Pal.lancerLaser, Color.white, e.fout() * 0.75f);
                    Lines.stroke(e.fout() * 1.5f);
                    Angles.randLenVectors(e.id, 3, e.finpow() * 17f, e.rotation, 360f, (x, y) -> {
                        float ang = Mathf.angle(x, y);
                        Lines.lineAngle(e.x + x, e.y + y, ang, e.fout() * 4f + 1f);
                    });
                });
            }};

            shoot = new ShootSpread() {{
                shots = 4;
                shotDelay = 0f;
            }};

            consumePower(100f / 60f);
        }};

        beam = new FiringSlowTurret("beam") {{
            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.titanium, 60,
                    NHItems.juniorProcessor, 60
            ));

            size = 2;
            health = 1200;
            reload = 60f;
            range = 120f;
            recoil = 0.5f;
            rotateSpeed = 2.5f;
            cooldownTime = 40f;
            shootCone = 30f;
            inaccuracy = 6f;
            shootY = 5f;
            maxAmmo = 30;
            ammoPerShot = 3;

            smokeEffect = Fx.shootBigSmoke2;
            shootSound = NHSounds.laser5;
            outlineColor = Pal.darkOutline;
            heatColor = Pal.turretHeat.cpy().lerp(Pal.redderDust, 0.5f).mul(1.1f);

            ammo(Items.silicon, new NHLaserBulletType() {{
                behavior(
                        new LaserLightningBehavior(true),
                        new DamageConfig() {{
                            damage = 60f;
                            shieldDamageMultiplier = 150f / 60f;
                        }},
                        MotionConfig.lifetimeOnly(30f),
                        new PierceConfig() {{
                            pierce = true;
                            pierceCap = 3;
                            removeAfterPierce = false;
                        }}
                );
                AdaptLaserDrawer laser = new AdaptLaserDrawer();
                laser.drawLightning = true;
                behavior(laser);

                length = 150f;
                width = 8f;
                lengthFalloff = 0.8f;
                sideLength = 25f;
                sideWidth = 0.7f;
                sideAngle = 30f;

                hitColor = Pal.bulletYellow;
                shootEffect = FxBuilder.square(hitColor, 15f, 2, 8f, 2f);
                colors = new Color[]{Pal.bulletYellowBack.cpy().mul(1f, 1f, 1f, 0.35f), Pal.bulletYellowBack, Color.white};
            }});
            shoot = new ShootPattern() {{
                shots = 3;
                shotDelay = 3f;
            }};
            drawer = new DrawTurret() {{
                parts.add(new RegionPart("-barrel") {{
                    under = true;
                    outline = true;
                    moveY = -1.25f;
                    progress = PartProgress.recoil;
                }});
            }};
            consumePowerCond(2.5f, TurretBuild::isActive);
            coolant = consumeCoolant(0.2f);
            coolantMultiplier = 2.5f;

            fireRotateFract = 0f;
        }};

        pulse = new FiringSlowTurret("pulse") {{
            requirements(Category.turret, with(
                    NHItems.titanium, 50,
                    NHItems.silicon, 75
            ));

            size = 2;
            health = 1200;
            range = 160;
            reload = 75f;
            recoil = 1.5f;
            shake = 3f;
            shootCone = 30f;
            inaccuracy = 4f;
            maxAmmo = 150;
            ammoPerShot = 10;
            minWarmup = 0.15f;
            fireRotateFract = 0.2f;

            outlineColor = Pal.darkOutline;
            smokeEffect = Fx.shootBigSmoke;
            shootSound = NHSounds.shootBlaster2;

            ammo(
                    NHItems.titanium, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig() {{
                                    damage = 45f;
                                    shieldDamageMultiplier = (float) 20 / 45;
                                }},
                                new MotionConfig(5f, 40f),
                                new ShootConfig() {{
                                    ammoMultiplier = 4f;
                                }},
                                new MultiTrailBehavior() {{
                                    VanillaTrailType trail = vanilla();
                                    trail.length = 5;
                                    trail.color = Items.titanium.color.cpy().lerp(Color.white, 0.1f);
                                }},
                                new DrawConfig() {{
                                    sprite = "bullet";
                                    width = 8f;
                                    height = 25f;
                                    backColor = Items.titanium.color.cpy().lerp(Color.white, 0.1f);
                                    frontColor = backColor.cpy().lerp(Color.white, 0.35f);
                                    hitColor = lightColor = trailColor = Items.titanium.color.cpy().lerp(Color.white, 0.1f);
                                }}
                        );
                        hitEffect = FxBuilder.crossBlast(Items.titanium.color.cpy().lerp(Color.white, 0.1f), 33f);
                        shootEffect = despawnEffect = FxBuilder.square(Items.titanium.color.cpy().lerp(Color.white, 0.1f), 20f, 3, 12f, 2f);
                        shoot = new ShootPattern() {{
                            shots = 6;
                            shotDelay = 3f;
                        }};
                    }},
                    NHItems.plastanium, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig() {{
                                    damage = 45f;
                                    shieldDamageMultiplier = (float) 15 / 45;
                                }},
                                new SplashConfig() {{
                                    splashDamage = 30f;
                                    splashDamageRadius = 20f;
                                }},
                                new MotionConfig(5f, 40f),
                                new ShootConfig() {{
                                    ammoMultiplier = 4f;
                                }},
                                new MultiTrailBehavior() {{
                                    VanillaTrailType trail = vanilla();
                                    trail.length = 5;
                                    trail.color = Items.plastanium.color.cpy().lerp(Color.white, 0.1f);
                                }},
                                new DrawConfig() {{
                                    sprite = "bullet";
                                    width = 8f;
                                    height = 25f;
                                    backColor = Items.plastanium.color.cpy().lerp(Color.white, 0.1f);
                                    frontColor = backColor.cpy().lerp(Color.white, 0.35f);
                                    hitColor = lightColor = trailColor = Items.plastanium.color.cpy().lerp(Color.white, 0.1f);
                                }}
                        );
                        hitEffect = FxBuilder.hitSpark(Items.plastanium.color.cpy().lerp(Color.white, 0.1f), 30, 6, 32, 1.4f, 7f);
                        shootEffect = despawnEffect = FxBuilder.square(Items.plastanium.color.cpy().lerp(Color.white, 0.1f), 20f, 3, 20f, 2f);
                        shoot = new ShootPattern() {{
                            shots = 4;
                            shotDelay = 4f;
                        }};
                    }},
                    NHItems.zeta, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig() {{
                                    damage = 100f;
                                    shieldDamageMultiplier = (float) 80 / 100;
                                }},
                                new SplashConfig() {{
                                    splashDamage = 100f;
                                    splashDamageRadius = 32f;
                                }},
                                new MotionConfig(5f, 40f),
                                new ShootConfig() {{
                                    ammoMultiplier = 4f;
                                }},
                                new StatusConfig() {{
                                    status = StatusEffects.shocked;
                                    statusDuration = 60f;
                                }},
                                new MultiTrailBehavior() {{
                                    VanillaTrailType trail = vanilla();
                                    trail.length = 5;
                                    trail.color = NHColor.zetaBulletFront;
                                }},
                                new FragHitBehavior() {{
                                    fragBullets = 4;
                                    fragBullet = new NHBasicBulletType() {{
                                        behavior(
                                                new DamageConfig() {{
                                                    damage = 20f;
                                                    buildingDamageMultiplier = 0.01f;
                                                    knockback = 0.75f;
                                                }},
                                                new MotionConfig(6.5f, 10f) {{
                                                    keepVelocity = false;
                                                }},
                                                new HomingConfig() {{
                                                    homingPower = 0.02f;
                                                    homingRange = 120f;
                                                    homingDelay = 5f;
                                                }},
                                                new StatusConfig() {{
                                                    status = StatusEffects.shocked;
                                                    statusDuration = 30f;
                                                }},
                                                new MultiTrailBehavior() {{
                                                    TracerTrailType tracer = tracer();
                                                    tracer.randRange = 3f;
                                                    tracer.updateSpacing = 0.2f;
                                                    tracer.width = 1.15f;
                                                    tracer.length = 10;
                                                    tracer.color = NHColor.zetaBulletBack;
                                                    tracer.effect = FxPresets.trailToGray;
                                                    tracer.chance = 0.1f;
                                                    tracer.param = 1f;
                                                }},
                                                new DrawConfig() {{
                                                    sprite = "bullet";
                                                    width = 4f;
                                                    height = 9f;
                                                    drawSize = 40f;
                                                    shrinkX = 0f;
                                                    shrinkY = 0f;
                                                    backColor = NHColor.zetaBulletBack;
                                                    frontColor = NHColor.zetaBulletFront;
                                                    hitColor = lightColor = NHColor.zetaBulletFront;
                                                    trailColor = NHColor.zetaBulletBack;
                                                }}
                                        );
                                        despawnEffect = FxBuilder.square(NHColor.zetaBulletBack, 18f, 3, 12f, 3);
                                        hitEffect = FxBuilder.hitSpark(NHColor.zetaBulletBack, 45f, 8, 15, 1, 4);
                                    }};
                                }},
                                new DrawConfig() {{
                                    sprite = "bullet";
                                    width = 8f;
                                    height = 25f;
                                    backColor = NHColor.zetaBulletBack;
                                    frontColor = NHColor.zetaBulletFront;
                                    hitColor = lightColor = lightningColor = trailColor = NHColor.zetaBulletFront;
                                }}
                        );
                        hitEffect = shootEffect = despawnEffect = FxBuilder.square(NHColor.zetaBulletFront, 40f, 4, 32f, 3.5f);
                        shootPattern = new ShootPattern() {{
                            shots = 3;
                            shotDelay = 5f;
                        }};
                    }}
            );
            drawer = new DrawTurret() {{
                parts.add(new RegionPart("-barrel") {{
                    under = true;
                    outline = true;
                    moveY = -3f;
                    progress = PartProgress.recoil;
                }});
            }};

            coolant = consumeCoolant(0.1f);

            limitRange();
        }};

        antiBulletTurret = new PointDefenseTurret("anti-bullet-turret") {{
            health = 1080;
            size = 3;

            coolant = consumeCoolant(0.1f);

            color = lightColor = NHColor.lightSkyBack;
            beamEffect = Fx.chainLightning;
            hitEffect = FxPresets.square45_4_45;
            shootEffect = FxBuilder.shootLineSmall(color);
            shootSound = NHSounds.shootGauss2;

            range = 280f;

            hasPower = true;
            consumePowerCond(8f, (PointDefenseBuild b) -> b.target != null);

            shootLength = 5f;
            bulletDamage = 150f;
            reload = 6f;

            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.multipleSteel, 90,
                    NHItems.juniorProcessor, 60,
                    NHItems.presstanium, 120,
                    NHItems.zeta, 120,
                    Items.graphite, 80
            ));
        }};

        antibody = new ItemTurret("antibody") {{
            requirements(Category.turret, with(NHItems.presstanium, 220, Items.tungsten, 150, NHItems.juniorProcessor, 80, Items.phaseFabric, 50));

            size = 3;
            health = 1800;
            armor = 10f;

            range = 200f;
            trackingRange = range * 1.4f;

            warmupMaintainTime = 22f;
            shootWarmupSpeed /= 2f;
            minWarmup = 0.9f;

            squareSprite = false;
            drawer = new DrawTurret("reinforced-") {{
                parts.add(new RegionPart("-top") {{
                    under = turretShading = true;
                    outline = true;
                }}, new RegionPart("-side") {{
                    mirror = true;
                    moveY = 2.75f;
                    moveX = 5.5f;
                    moveRot = -45f;
                    progress = PartProgress.warmup;
                }});
            }};

            reload = 60f;

            shoot = new ShootMulti(new ShootPattern(), new ShootPattern() {{
                shots = 2;
                shotDelay = 4f;
            }}, new ShootBarrel() {{
                shots = 4;
                shotDelay = 4f;
                firstShotDelay = 8f;
                barrels = new float[]{5.35f, -14f, -45f, -5.35f, -14f, 45f};
            }});

            rotateSpeed = 3f;
            coolant = consume(new ConsumeLiquid(NHLiquids.quantumLiquid, 10f / 60f));
            coolantMultiplier = 2f;

            inaccuracy = 3f;

            shootSound = NHSounds.shootCoil1;
            outlineColor = Pal.darkOutline;

            ammo(NHItems.zeta, new NHBasicBulletType() {{
                behavior(
                        new AccelBehavior(0.35f, 7f, 0f, 0.775f, NHInterp.inOut),
                        new DamageConfig() {{
                            damage = 60f;
                            hitShake = 2f;
                            despawnShake = 2f;

                        }},
                        new MotionConfig(2.85f, 55f),
                        new DrawConfig() {{
                            sprite = "bullet";
                            width = 6f;
                            height = 18f;
                            backColor = NHColor.ancient;
                            frontColor = NHColor.ancientLight;
                        }},
                        new StatusConfig() {{
                            status = NHStatusEffects.emp2;
                            statusDuration = 120f;
                        }},
                        new HomingConfig() {{
                            homingDelay = 2f;
                            homingPower = 0.035f;
                            homingRange = 120f;
                        }},
                        new CollideConfig() {{
                            despawnHit = true;
                        }}
                );
                lightningColor = trailColor = hitColor = lightColor = NHColor.ancient;

                    hitEffect = FxPresets.hitSpark;
                    despawnEffect = FxPresets.square45_4_45;
                    shootEffect = new Effect(18f, e -> {
                        color(backColor, frontColor, e.fout() * 0.75f);

                        randLenVectors(e.id, 9, e.finpow() * 23f, e.rotation, 20f, (x, y) -> {
                            DrawFunc.arrow(e.x + x, e.y + y, e.fslope() * 1.1f + e.fout() * 1.15f,
                                    e.fout() * 5.5f + 0.75f, -e.fout() * 0.6f - 0.2f, Mathf.angle(x, y));
                        });
                    });
                    smokeEffect = Fx.none;

                    trailEffect = FxPresets.trailToGray;

                    trailLength = 6;
                    trailWidth = 2f;

                    fragBullets = 1;
                    fragBullet = new ShrapnelBulletType() {{
                        width = 6;
                        length = 60;
                        lifetime = 22f;
                        damage = 70f;
                        status = NHStatusEffects.emp2;
                        serrationLenScl = 2f;
                        serrationWidth = 2f;
                        serrations = 3;
                        statusDuration = 120f;
                        fromColor = NHColor.ancientLight;
                        hitColor = lightColor = lightningColor = toColor = NHColor.ancient;
                        shootEffect = FxBuilder.lightningHitSmall(NHColor.ancient);
                        smokeEffect = FxPresets.circleSplash;
                    }};
                }

                public void createFrags(Bullet b, float x, float y) {
                    if (fragBullet != null && (fragOnAbsorb || !b.absorbed)) {
                        float a = b.rotation();
                        for (int i = 0; i < fragBullets; i++) {
                            fragBullet.create(b, x, y, a);
                        }
                    }
                }
            });

            maxAmmo = 40;
        }};

        argmot = new SpeedupTurret("argmot") {{
            requirements(Category.turret, with(NHItems.juniorProcessor, 80, NHItems.presstanium, 120, Items.tungsten, 80));

            shoot = new ShootAlternate() {{
                spread = 7f;
            }};

            drawer = new DrawTurret() {{
                parts.add(new RegionPart() {{
                    drawRegion = false;
                    mirror = true;
                    moveY = -2.75f;
                    progress = PartProgress.recoil;
                    children.add(new RegionPart("-shooter") {{
                        heatLayerOffset = 0.001f;
                        heatColor = NHColor.thurmixRed.cpy().a(0.85f);
                        progress = PartProgress.warmup;
                        mirror = outline = true;
                        moveX = 2f;
                        moveY = 2f;
                        moveRot = 11.25f;
                    }});
                }}, new RegionPart("-up") {{
                    layerOffset = 0.3f;

                    turretHeatLayer += layerOffset + 0.1f;

                    heatColor = NHColor.thurmixRed.cpy().a(0.85f);
                    outline = false;
                }});
            }};

            warmupMaintainTime = 120f;

            rotateSpeed = 3f;
            health = 960;
            maxSpeedupScl = 4f;
            speedupPerShoot = 0.2f;
            overheatTime = 600f;
            overheatCoolAmount = 2f;
            hasLiquids = true;
            coolant = new ConsumeCoolant(0.15f) {{
                booster = false;
                optional = false;
            }};
            size = 3;
            range = 200;
            reload = 60f;
            shootCone = 24f;
            shootSound = NHSounds.shootCoil1;
            shootType = new NHPointBulletType() {{
                behavior(
                        new PosLightningBehavior(),
                        new DamageConfig() {{
                            damage = 150f;
                            shieldDamageMultiplier = 0.2f;
                        }},
                        new RangeConfig() {{
                            maxRange = 250f;
                            rangeOverride = 250f;
                        }}
                );
                hitColor = NHColor.lightSkyBack;
                hitEffect = FxPresets.hitSpark;
                despawnEffect = Fx.none;
                shootEffect = Fx.none;
                smokeEffect = Fx.shootBigSmoke2;
                lightningColor = NHColor.lightSkyBack;
            }};

            consumePowerCond(5f, TurretBuild::isActive);
        }};

        gravity = new MultTractorBeamTurret("gravity") {{
            size = 3;
            requirements(Category.turret, ItemStack.with(NHItems.juniorProcessor, 15, Items.tungsten, 80, NHItems.presstanium, 45));
            health = 1020;
            maxAttract = 8;
            shootCone = 60f;
            range = 300f;
            hasPower = true;
            force = 40f;
            scaledForce = 8f;
            shootLength = size * tilesize / 2f - 3;
            damage = 0.15f;
            rotateSpeed = 6f;
            consumePowerCond(6f, (MultTractorBeamBuild e) -> e.target != null);
        }};

        interferon = new PowerTurret("interferon") {{
            size = 3;
            recoil = 1f;
            reload = 120f;
            health = 1800;
            armor = 8;

            shoot = new ShootSine() {{
                scl = 16f;
                mag = 8f;
            }};

            shootSound = Sounds.explosion;
            outlineColor = Pal.darkOutline;
            warmupMaintainTime = 45f;
            minWarmup = 0.9f;
            shootWarmupSpeed /= 2f;
            cooldownTime = 65f;

            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.presstanium, 250,
                    NHItems.juniorProcessor, 120,
                    Items.carbide, 90,
                    NHItems.multipleSteel, 300
            ));
            shootY -= 6f;
            shootType = new NHBasicBulletType() {{
                behavior(
                        new MotionConfig(1.5f, 110f) {{
                            keepVelocity = false;
                            scaleLife = false;
                        }},
                        new DrawConfig() {{
                            sprite = NHBullets.MISSILE_LARGE;
                            width = 7f;
                            height = 22f;
                            backColor = NHColor.ancientLightMid;
                            frontColor = NHColor.ancientLight;
                        }},
                        new DamageConfig() {{
                            damage = 45f;
                            hitShake = 1f;
                            despawnShake = 5f;

                        }},
                        new SplashConfig() {{
                            splashDamage = 45f;
                            splashDamageRadius = 50f;
                        }},
                        new LightningConfig() {{
                            lightningColor = NHColor.ancientLightMid;
                            lightning = 1;
                            lightningLength = 8;
                            lightningLengthRand = 8;
                            lightningDamage = 45f;
                        }},
                        new SoundConfig() {{
                            hitSound = Sounds.beamPlasma;
                            despawnSound = Sounds.beamPlasma;
                        }},
                        new StatusConfig() {{
                            status = NHStatusEffects.emp1;
                            statusDuration = 120f;
                        }},
                        new TrailConfig() {{
                            trailColor = NHColor.ancientLightMid;
                            trailWidth = 3f;
                            trailLength = 16;
                        }},
                        new CollideConfig() {{
                            collidesAir = true;
                            collidesGround = true;
                            despawnHit = true;
                        }}
                );
                hitColor = NHColor.ancientLightMid;
                shootEffect = EffectWrapper.wrap(FxBuilder.shootLine(33, 33), hitColor);
                smokeEffect = EffectWrapper.wrap(FxPresets.hitSparkHuge, hitColor);
                hitEffect = FxPresets.hitSpark;
                despawnEffect = FxBuilder.blast(hitColor, 42f);
                LightningLinkerPreset preset = LightningLinkerPreset.apply(this);

                lightColor = NHColor.ancientLightMid;

                preset.hitSpacing = 3f;

                preset.effectLightningChance /= 3f;
                preset.effectLightningLength = 17;

                preset.effectLingtning = 1;

                preset.maxHit = 8;

                preset.size = 5f;
                preset.drawCircle = false;

                preset.linkRange = 60f;

                preset.spreadEffect = EffectWrapper.wrap(FxPresets.hitSpark, hitColor);
            }};

            squareSprite = false;
            drawer = new DrawTurret("reinforced-") {{
                parts.add(
                        new RegionPart("-handle") {{
                            x = -5f;
                            moveX = 5f;
                            mirror = true;
                            under = turretShading = true;

                            progress = PartProgress.warmup;
                        }},
                        new RegionPart("-turret-base") {{
                            under = turretShading = true;
                        }},
                        new RegionPart("-barrel") {{
                            under = turretShading = true;
                            moveY = -4f;
                            progress = PartProgress.recoil;
                        }}
                );
            }};

            hasLiquids = true;
            coolant = new ConsumeCoolant(0.15f);
            consumePowerCond(12f, TurretBuild::isActive);
            range = 160f;
            trackingRange = range * 1.4f;
            inaccuracy = 1.25f;
        }};

        multipleLauncher = new ItemTurret("multiple-launcher") {{
            size = 3;
            health = 1250;
            coolant = consumeCoolant(0.2f);
            requirements(Category.turret, ItemStack.with(NHItems.presstanium, 45, NHItems.metalOxhydrigen, 45, NHItems.juniorProcessor, 30));
            canOverdrive = false;
            drawer = new DrawTurret() {{
                parts.add(new RegionPart("-shooter") {{
                    mirror = true;
                    progress = PartProgress.warmup.compress(0, 0.75f);
                    moveX = 0.75f;
                    moveY = -1.5f;
                }});
            }};

            ammo(
                    Items.titanium, TurretBullets.multipleLauncher_titanium,
                    Items.thorium, TurretBullets.multipleLauncher_thorium,
                    NHItems.zeta, TurretBullets.multipleLauncher_zeta,
                    Items.graphite, TurretBullets.multipleLauncher_graphite,
                    NHItems.presstanium, TurretBullets.multipleLauncher_presstanium
            );
            smokeEffect = Fx.shootSmallFlame;
            shootEffect = Fx.shootBig2;
            recoil = 3f;
            range = 280f;
            reload = 90f;

            shoot = new ShootBarrel() {{
                barrels = new float[]{
                        -4, -2, 0,
                        0, -3, 0,
                        4, -2, 0
                };

                shotDelay = 2f;
                shots = 15;
            }};

            maxAmmo = 160;
            ammoPerShot = 15;
            ammoEjectBack = 6f;
            inaccuracy = 9f;

            xRand = tilesize * size / 6.5f;
            //shootSound = Sounds.missile;
            coolantMultiplier = 0.85f;
        }};

        slavio = new ItemTurret("slavio") {{
            requirements(Category.turret, with(NHItems.juniorProcessor, 120, NHItems.presstanium, 150, Items.carbide, 150, NHItems.metalOxhydrigen, 80));

            ammo(
                    NHItems.zeta, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig() {{
                                    damage = 30f;
                                    shieldDamageMultiplier = 0.6f;
                                    despawnShake = 7f;

                                }},
                                new SplashConfig() {{
                                    splashDamage = 160f;
                                    splashDamageRadius = 16f;
                                }},
                                new MotionConfig(5.2f, 80f),
                                new ShootConfig() {{
                                    ammoMultiplier = 3f;
                                }},
                                new DrawConfig() {{
                                    sprite = "mine-bullet";
                                    backSprite = "missile-large-back";
                                    width = 5.6f;
                                    height = 9f;
                                    shrinkY = 0.3f;
                                    backColor = Pal.bulletYellowBack;
                                    frontColor = NHItems.zeta.color;
                                }},
                                new TrailConfig() {{
                                    trailColor = Pal.bulletYellowBack;
                                    trailChance = 0.44f;
                                    trailLength = 12;
                                    trailWidth = 2f;
                                    trailEffect = FxPresets.triSpark;
                                    trailRotation = true;
                                }},
                                new HomingConfig() {{
                                    homingDelay = 0f;
                                    homingRange = 40f;
                                    homingPower = 0.05f;
                                }}
                        );
                        hitColor = Pal.bulletYellowBack;
                        shootEffect = Fx.shootBig2;
                        smokeEffect = Fx.shootSmokeDisperse;
                        hitEffect = despawnEffect = FxPresets.hitSpark;
                    }},
                    NHItems.metalOxhydrigen, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig() {{
                                    damage = 10f;
                                    shieldDamageMultiplier = 0.5f;
                                    despawnShake = 7f;

                                }},
                                new SplashConfig() {{
                                    splashDamage = 60f;
                                    splashDamageRadius = 20f;
                                }},
                                new MotionConfig(7f, 60f),
                                new ShootConfig() {{
                                    ammoMultiplier = 4f;
                                    reloadMultiplier = 1.35f;
                                }},
                                new DrawConfig() {{
                                    sprite = "mine-bullet";
                                    backSprite = "missile-large-back";
                                    width = 6f;
                                    height = 11f;
                                    shrinkY = 0.3f;
                                    backColor = NHColor.lightSkyBack;
                                    frontColor = NHColor.lightSky;
                                }},
                                new TrailConfig() {{
                                    trailColor = NHColor.lightSkyBack;
                                    trailChance = 0.44f;
                                    trailLength = 12;
                                    trailWidth = 2f;
                                    trailEffect = FxPresets.triSpark;
                                    trailRotation = true;
                                }},
                                new HomingConfig() {{
                                    homingDelay = 20f;
                                    homingRange = 100f;
                                    homingPower = 0.05f;
                                }}
                        );
                        hitColor = NHColor.lightSkyBack;
                        shootEffect = Fx.shootBig2;
                        smokeEffect = Fx.shootSmokeDisperse;
                        hitEffect = despawnEffect = FxPresets.hitSpark;
                    }},
                    Items.surgeAlloy, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig() {{
                                    damage = 10f;
                                    shieldDamageMultiplier = 0.8f;
                                    despawnShake = 7f;

                                }},
                                new SplashConfig() {{
                                    splashDamage = 120f;
                                    splashDamageRadius = 20f;
                                }},
                                new StatusConfig() {{
                                    status = StatusEffects.shocked;
                                }},
                                new MotionConfig(8f, 60f),
                                new ShootConfig() {{
                                    ammoMultiplier = 2f;
                                    reloadMultiplier = 1.5f;
                                }},
                                new DrawConfig() {{
                                    sprite = "mine-bullet";
                                    backSprite = "missile-large-back";
                                    width = 6f;
                                    height = 11f;
                                    shrinkY = 0.3f;
                                    backColor = Pal.surgeAmmoBack;
                                    frontColor = Pal.surgeAmmoBack;
                                }},
                                new LightningConfig() {{
                                    lightning = 4;
                                    lightningLength = 6;
                                    lightningDamage = 25f;
                                }},
                                new TrailConfig() {{
                                    trailColor = Pal.surgeAmmoBack;
                                    trailChance = 0.44f;
                                    trailLength = 12;
                                    trailWidth = 2f;
                                    trailEffect = FxPresets.triSpark;
                                    trailRotation = true;
                                }},
                                new HomingConfig() {{
                                    homingDelay = 20f;
                                    homingRange = 100f;
                                    homingPower = 0.05f;
                                }}
                        );
                        hitColor = Pal.surgeAmmoBack;
                        shootEffect = Fx.shootBig2;
                        smokeEffect = Fx.shootSmokeDisperse;
                        hitEffect = despawnEffect = FxPresets.hitSpark;
                    }}
            );
            shoot = new ShootAlternate() {{
                spread = 4.8f;
                shotDelay = 4;
                shots = 4;
                barrels = 4;
            }};

            reload = 40f;
            shootY = 12f;
            rotateSpeed = 5f;
            shootCone = 15f;
            consumeAmmoOnce = true;
            shootSound = NHSounds.shootScatter1;

            unitSort = NHUnitSorts.noShield;

            drawer = new DrawTurret() {{
                parts.addAll(
                        new RegionPart("-barrel") {{
                            moveY = -2f;
                            progress = PartProgress.recoil;
                        }},
                        new RegionPart("-bottom") {{
                            mirror = true;
                            under = true;
                            moveX = -0.5f;
                            moveY = -2f;
                            moveRot = 45f;
                        }},
                        new RegionPart("-bottom") {{
                            mirror = true;
                            under = true;
                            moveX = -2f;
                            moveY = 0.5f;
                        }},
                        new RegionPart("-front") {{
                            mirror = true;
                            under = true;
                            moveY = -1f;
                            moveX = -1f;
                        }}
                );
            }};

            shootWarmupSpeed = 0.08f;

            minWarmup = 0.8f;

            scaledHealth = 300;
            range = 320f;
            trackingRange = range * 1.4f;
            size = 3;

            limitRange(-5f);

            coolant = consumeCoolant(0.25f);
            coolantMultiplier = 2.5f;
        }};

        synchro = new ItemTurret("synchro") {{
            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.juniorProcessor, 60,
                    NHItems.presstanium, 80,
                    Items.tungsten, 50
            ));

            size = 3;
            health = 240 * size * size;
            reload = 12f;
            inaccuracy = 4.5f;

            recoil = 0.5f;

            drawer = new DrawTurret() {{
                parts.add(new RegionPart("-shooter") {{
                    under = true;
                    outline = true;
                    moveY = -3f;
                    progress = PartProgress.recoil;
                }});
            }};

            coolant = consumeCoolant(0.2f);
            coolantMultiplier = 2.5f;

            velocityRnd = 0.175f;
            unitSort = NHUnitSorts.noShield;

            range = 250f;

            shootSound = NHSounds.shootPulse4;

            shoot = new ShootMulti(
                    new ShootPattern(),
                    new ShootBarrel() {{
                        barrels = new float[]{-6.5f, 3f, 0f};
                    }},
                    new ShootBarrel() {{
                        barrels = new float[]{6.5f, 3f, 0f};
                    }}
            );

            ammo(
                    NHItems.titanium, new NHBasicBulletType() {{
                        behavior(
                                new MotionConfig(8f, 35f),
                                new DamageConfig() {{
                                    damage = 60f;
                                    shieldDamageMultiplier = 0.5f;
                                    buildingDamageMultiplier = 1f;
                                }},
                                new DrawConfig() {{
                                    sprite = "bullet";
                                    width = 8f;
                                    height = 42f;
                                    shrinkX = 0f;
                                    backColor = NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f);
                                    frontColor = (NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f)).cpy().lerp(Color.white, 0.35f);
                                }},
                                new TrailConfig() {{
                                    trailColor = NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f);
                                    trailWidth = 1.7f;
                                    trailLength = 9;
                                }},
                                new PierceConfig() {{
                                    pierceCap = 3;
                                }},
                                new ShootConfig() {{
                                    ammoMultiplier = 4f;
                                }}
                        );
                        lightColor = lightningColor = NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f);
                        hitColor = NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f);
                        shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
                        smokeEffect = Fx.shootBigSmoke;
                        despawnEffect = FxBuilder.square(backColor, 85f, 5, 52, 5);
                        hitEffect = FxPresets.hitSparkLarge;
                    }},
                    NHItems.tungsten, new NHBasicBulletType() {{
                        behavior(
                                new MotionConfig(7f, 44f),
                                new DamageConfig() {{
                                    damage = 80f;
                                    shieldDamageMultiplier = 0.5f;
                                    buildingDamageMultiplier = 1f;
                                }},
                                new DrawConfig() {{
                                    sprite = "bullet";
                                    width = 8f;
                                    height = 42f;
                                    shrinkX = 0f;
                                    backColor = Items.tungsten.color;
                                    frontColor = (Items.tungsten.color).cpy().lerp(Color.white, 0.35f);
                                }},
                                new TrailConfig() {{
                                    trailColor = Items.tungsten.color;
                                    trailWidth = 1.7f;
                                    trailLength = 9;
                                }},
                                new PierceConfig() {{
                                    pierceCap = 4;
                                }},
                                new ShootConfig() {{
                                    ammoMultiplier = 6f;
                                    reloadMultiplier = 0.75f;
                                }},
                                new RangeConfig() {{
                                    rangeChange = 40f;
                                }}
                        );
                        lightColor = lightningColor = Items.tungsten.color;
                        hitColor = Items.tungsten.color;
                        shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
                        smokeEffect = Fx.shootBigSmoke;
                        despawnEffect = FxBuilder.square(backColor, 85f, 5, 52, 5);
                        hitEffect = FxPresets.hitSparkLarge;
                    }},
                    NHItems.zeta, new NHBasicBulletType() {{
                        behavior(
                                new MotionConfig(8f, 35f),
                                new DamageConfig() {{
                                    damage = 120f;
                                    shieldDamageMultiplier = 0.7f;
                                    buildingDamageMultiplier = 1f;
                                }},
                                new DrawConfig() {{
                                    sprite = "bullet";
                                    width = 8f;
                                    height = 42f;
                                    shrinkX = 0f;
                                    backColor = NHColor.zetaBulletBack;
                                    frontColor = NHColor.zetaBulletFront;
                                }},
                                new TrailConfig() {{
                                    trailColor = NHColor.zetaBulletBack;
                                    trailWidth = 1.7f;
                                    trailLength = 9;
                                }},
                                new PierceConfig() {{
                                    pierceCap = 6;
                                }},
                                new ShootConfig() {{
                                    ammoMultiplier = 6f;
                                }},
                                new StatusConfig() {{
                                    status = NHStatusEffects.emp2;
                                    statusDuration = 180f;
                                }},
                                new FragHitBehavior() {{
                                    fragBullets = 4;
                                    fragBullet = new NHBasicBulletType() {{
                                        behavior(
                                                new DamageConfig() {{
                                                    damage = 35f;
                                                    buildingDamageMultiplier = 0.01f;
                                                    knockback = 0.75f;
                                                }},
                                                new MotionConfig(6.5f, 10f) {{
                                                    keepVelocity = false;
                                                }},
                                                new HomingConfig() {{
                                                    homingPower = 0.02f;
                                                    homingRange = 120f;
                                                    homingDelay = 5f;
                                                }},
                                                new StatusConfig() {{
                                                    status = StatusEffects.shocked;
                                                    statusDuration = 30f;
                                                }},
                                                new MultiTrailBehavior() {{
                                                    TracerTrailType tracer = tracer();
                                                    tracer.randRange = 3f;
                                                    tracer.updateSpacing = 0.2f;
                                                    tracer.width = 1.15f;
                                                    tracer.length = 10;
                                                    tracer.color = NHColor.zetaBulletBack;
                                                    tracer.effect = FxPresets.trailToGray;
                                                    tracer.chance = 0.1f;
                                                    tracer.param = 1f;
                                                }},
                                                new DrawConfig() {{
                                                    sprite = "bullet";
                                                    width = 4f;
                                                    height = 9f;
                                                    drawSize = 40f;
                                                    shrinkX = 0f;
                                                    shrinkY = 0f;
                                                    backColor = NHColor.zetaBulletBack;
                                                    frontColor = NHColor.zetaBulletFront;
                                                    hitColor = lightColor = NHColor.zetaBulletFront;
                                                    trailColor = NHColor.zetaBulletBack;
                                                }}
                                        );
                                        despawnEffect = FxBuilder.square(NHColor.zetaBulletBack, 18f, 3, 12f, 3);
                                        hitEffect = FxBuilder.hitSpark(NHColor.zetaBulletBack, 45f, 8, 15, 1, 4);
                                    }};
                                }}
                        );
                        lightColor = lightningColor = NHColor.zetaBulletBack;
                        hitColor = NHColor.zetaBulletBack;
                        shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
                        smokeEffect = Fx.shootBigSmoke;
                        despawnEffect = hitEffect = FxBuilder.square(backColor, 55f, 4, 42, 4);
                    }},
                    NHItems.fusionEnergy, new NHBasicBulletType() {{
                        behavior(
                                new MotionConfig(7f, 43f),
                                new DamageConfig() {{
                                    damage = 180f;
                                    shieldDamageMultiplier = 0.8f;
                                    buildingDamageMultiplier = 1f;
                                }},
                                new DrawConfig() {{
                                    sprite = "bullet";
                                    width = 8f;
                                    height = 42f;
                                    shrinkX = 0f;
                                    backColor = NHItems.fusionEnergy.color;
                                    frontColor = Color.white;
                                }},
                                new TrailConfig() {{
                                    trailColor = NHItems.fusionEnergy.color;
                                    trailWidth = 1.7f;
                                    trailLength = 9;
                                }},
                                new PierceConfig() {{
                                    pierceCap = 3;
                                }},
                                new ShootConfig() {{
                                    ammoMultiplier = 4f;
                                    reloadMultiplier = 0.75f;
                                }},
                                new RangeConfig() {{
                                    rangeChange = 40f;
                                }},
                                new SplashConfig() {{
                                    splashDamage = 75f;
                                    splashDamageRadius = 32f;
                                }},
                                new StatusConfig() {{
                                    status = StatusEffects.melting;
                                    statusDuration = 180f;
                                }}
                        );
                        lightColor = lightningColor = NHItems.fusionEnergy.color;
                        hitColor = NHItems.fusionEnergy.color;
                        shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
                        smokeEffect = Fx.shootBigSmoke;
                        despawnEffect = hitEffect =
                                new OptionalMultiEffect(FxBuilder.circleOut(backColor, splashDamageRadius * 1.25f), FxPresets.hitSparkLarge);
                        makeFire = true;
                    }}
            );

            ammoPerShot = 1;
            maxAmmo = 40;
        }};

        webber = new Webber("webber") {{
            size = 3;

            moveInterp = Interp.pow3In;
            status = NHStatusEffects.scrambler;
            shootLength = 22f;
            laserColor = NHColor.thermoPst;
            requirements(Category.turret, ItemStack.with(
                    NHItems.multipleSteel, 50,
                    Items.plastanium, 85,
                    NHItems.seniorProcessor, 35,
                    NHItems.presstanium, 80
            ));
            hasPower = true;
            cal = d -> 4 * Interp.pow3Out.apply(d) - 3;
            scaledForce = 0;
            force = 45f;
            range = 280f;
            damage = 0.3f;
            scaledHealth = 160f;
            rotateSpeed = 10f;
            consumePower(12f);
        }};

        bombard = new ItemTurret("bombard") {{
            requirements(Category.turret, with(
                    NHItems.surgeAlloy, 150,
                    NHItems.phaseFabric, 120,
                    NHItems.presstanium, 200,
                    NHItems.metalOxhydrigen, 250,
                    NHItems.juniorProcessor, 80
            ));

            drawer = new DrawTurret() {{
                parts.add(new RegionPart("-mid") {{
                    moveY = -3;

                    layerOffset = 0.01f;

                    outline = true;

                    progress = PartProgress.recoil;
                }});
                parts.add(new RegionPart("-barrel") {{
                    moveX = 5.5f;

                    layerOffset = 0.01f;

                    mirror = outline = true;

                    moves.add(new PartMove(PartProgress.recoil, 0, -4, 0, 0, 0));
                }});
            }};

            size = 4;
            shootY = 12f;
            maxAmmo = 80;
            reload = 90f;
            health = 2600;
            recoil = 0.74f;
            inaccuracy = 2;
            range = 500f;
            minWarmup = 0.9f;
            liquidCapacity = 90;
            rotateSpeed = 1.22f;
            velocityRnd = 0.088f;
            coolantMultiplier = 3f;
            trackingRange = 60 * 8f;
            shootWarmupSpeed = 0.05f;

            targetAir = false;
            squareSprite = false;

            unitSort = NHUnitSorts.slowest;
            shootSound = Sounds.shootArtillery;
            outlineColor = Pal.darkOutline;

            ammo(
                    NHItems.metalOxhydrigen, new NHBasicBulletType() {{
                        behavior(
                                new ArtilleryTrailBehavior(),
                                new DamageConfig() {{
                                    damage = 150f;
                                    shieldDamageMultiplier = 180f / 150f;
                                    buildingDamageMultiplier = 0.2f;
                                    hitShake = 1f;

                                }},
                                new SplashConfig() {{
                                    splashDamage = 150f;
                                    splashDamageRadius = 48f;
                                    scaledSplashDamage = true;
                                }},
                                new MotionConfig(6f, 111f) {{
                                    scaleLife = true;
                                }},
                                new CollideConfig() {{
                                    collides = false;
                                    collidesAir = false;
                                    collidesTiles = false;
                                }},
                                new DrawConfig() {{
                                    sprite = "mine-bullet";
                                    width = height = 15;
                                    shrinkX = shrinkY = 0.3f;
                                    shrinkInterp = Interp.slope;
                                    backColor = NHItems.metalOxhydrigen.color;
                                    frontColor = NHItems.metalOxhydrigen.color.cpy().lerp(Color.white, 0.3f);
                                }},
                                new TrailConfig() {{
                                    trailColor = NHItems.metalOxhydrigen.color;
                                    trailLength = 22;
                                    trailWidth = 2.25f;
                                    trailParam = 1.2f;
                                    trailInterp = Interp.slope;
                                    trailEffect = Fx.artilleryTrail;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }},
                                new LightningConfig() {{
                                    lightningColor = NHItems.metalOxhydrigen.color;
                                }}
                        );
                        hitColor = NHItems.metalOxhydrigen.color;
                        hitEffect = FxPresets.hitSparkLarge;
                        despawnEffect = FxPresets.square45_6_45;
                        shootEffect = FxBuilder.shootCircle(32);
                        lightColor = NHItems.metalOxhydrigen.color;
                    }},
                    NHItems.carbide, new NHBasicBulletType() {{
                        behavior(
                                new ArtilleryTrailBehavior(),
                                new DamageConfig() {{
                                    damage = 330f;
                                    shieldDamageMultiplier = 220f / 330f;
                                    buildingDamageMultiplier = 0.2f;
                                    hitShake = 1f;

                                }},
                                new SplashConfig() {{
                                    splashDamage = 330f;
                                    splashDamageRadius = 40f;
                                    scaledSplashDamage = true;
                                }},
                                new MotionConfig(5f, 134f) {{
                                    scaleLife = true;
                                }},
                                new ShootConfig() {{
                                    reloadMultiplier = 0.8f;
                                }},
                                new CollideConfig() {{
                                    collides = false;
                                    collidesAir = false;
                                    collidesTiles = false;
                                }},
                                new DrawConfig() {{
                                    sprite = "mine-bullet";
                                    width = height = 18;
                                    shrinkX = shrinkY = 0.3f;
                                    shrinkInterp = Interp.slope;
                                    backColor = NHItems.carbide.color;
                                    frontColor = NHItems.carbide.color.cpy().lerp(Color.white, 0.1f);
                                }},
                                new TrailConfig() {{
                                    trailColor = NHItems.carbide.color;
                                    trailLength = 25;
                                    trailWidth = 2.5f;
                                    trailParam = 1.2f;
                                    trailInterp = Interp.slope;
                                    trailEffect = Fx.artilleryTrail;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }},
                                new LightningConfig() {{
                                    lightningColor = NHItems.carbide.color;
                                }}
                        );
                        hitColor = NHItems.carbide.color;
                        hitEffect = FxPresets.hitSparkLarge;
                        despawnEffect = FxPresets.square45_6_45;
                        shootEffect = FxBuilder.shootCircle(32);
                        lightColor = NHItems.carbide.color;
                    }},
                    NHItems.fusionEnergy, new NHBasicBulletType() {{
                        behavior(
                                new LinearBrakeBehavior(),
                                new ArtilleryTrailBehavior(),
                                new DamageConfig() {{
                                    damage = 350f;
                                    shieldDamageMultiplier = 500f / 350f;
                                    buildingDamageMultiplier = 0.2f;
                                    hitShake = 1f;

                                }},
                                new SplashConfig() {{
                                    splashDamage = 350f;
                                    splashDamageRadius = 96f;
                                    scaledSplashDamage = true;
                                }},
                                new MotionConfig(6f, 120f) {{
                                    scaleLife = true;
                                }},
                                new ShootConfig() {{
                                    inaccuracy = 4f;
                                    reloadMultiplier = 0.4f;
                                }},
                                new RangeConfig() {{
                                    rangeChange = 30f;
                                }},
                                new CollideConfig() {{
                                    collides = false;
                                    collidesAir = false;
                                    collidesTiles = false;
                                }},
                                new DrawConfig() {{
                                    sprite = "mine-bullet";
                                    width = height = 18;
                                    shrinkX = shrinkY = 0.3f;
                                    shrinkInterp = Interp.slope;
                                    backColor = NHItems.fusionEnergy.color;
                                    frontColor = Color.white;
                                }},
                                new TrailConfig() {{
                                    trailColor = NHItems.fusionEnergy.color;
                                    trailLength = 25;
                                    trailWidth = 2.5f;
                                    trailParam = 1.2f;
                                    trailInterp = Interp.slope;
                                    trailEffect = Fx.artilleryTrail;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }},
                                new LightningConfig() {{
                                    lightningColor = NHItems.fusionEnergy.color;
                                }}
                        );
                        hitColor = NHItems.fusionEnergy.color;
                        hitEffect = FxPresets.square45_8_45;
                        shootEffect = FxBuilder.shootCircle(32);
                        smokeEffect = Fx.shootSmokeDisperse;
                        lightColor = NHItems.fusionEnergy.color;
                        despawnEffect = FxBuilder.blast(NHItems.fusionEnergy.color, splashDamageRadius * 0.52f);
                    }},
                    NHItems.thermoCoreNegative, new NHBasicBulletType() {{
                        behavior(
                                new LinearBrakeBehavior(),
                                new ArtilleryTrailBehavior(),
                                new DamageConfig() {{
                                    damage = 1000f;
                                    shieldDamageMultiplier = 900f / 1000f;
                                    buildingDamageMultiplier = 0.2f;
                                    hitShake = 1f;

                                }},
                                new SplashConfig() {{
                                    splashDamage = 1000f;
                                    splashDamageRadius = 80f;
                                    scaledSplashDamage = true;
                                }},
                                new MotionConfig(6f, 125f) {{
                                    scaleLife = true;
                                }},
                                new ShootConfig() {{
                                    inaccuracy = 4f;
                                    reloadMultiplier = 0.4f;
                                }},
                                new RangeConfig() {{
                                    rangeChange = 60f;
                                }},
                                new LightningConfig() {{
                                    lightningColor = NHItems.thermoCoreNegative.color;
                                    lightning = 3;
                                    lightningCone = 360f;
                                    lightningLengthRand = 12;
                                    lightningLength = 4;
                                    lightningDamage = 50f;
                                }},
                                new CollideConfig() {{
                                    collides = false;
                                    collidesAir = false;
                                    collidesTiles = false;
                                }},
                                new DrawConfig() {{
                                    sprite = "mine-bullet";
                                    width = height = 22;
                                    shrinkX = shrinkY = 0.3f;
                                    shrinkInterp = Interp.slope;
                                    backColor = NHItems.thermoCoreNegative.color;
                                    frontColor = Color.white;
                                }},
                                new TrailConfig() {{
                                    trailColor = NHItems.thermoCoreNegative.color;
                                    trailLength = 15;
                                    trailWidth = 2.5f;
                                    trailParam = 1.2f;
                                    trailEffect = Fx.artilleryTrail;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }}
                        );
                        hitColor = NHItems.thermoCoreNegative.color;
                        hitEffect = FxPresets.hitSparkHuge;
                        shootEffect = FxBuilder.shootCircle(32);
                        smokeEffect = Fx.shootSmokeDisperse;
                        MultiTrailBehavior trail = new MultiTrailBehavior();
                        TracerTrailType tracer = trail.tracer();
                        tracer.randRange = 8f;
                        tracer.updateSpacing = 1f;
                        behavior(trail);

                        lightColor = NHItems.thermoCoreNegative.color;
                        despawnEffect = new OptionalMultiEffect(
                                FxPresets.crossBlast_45,
                                FxBuilder.blast(NHItems.thermoCoreNegative.color, splashDamageRadius * 0.65f)
                        );
                    }}
            );
            ammoTypes.get(NHItems.metalOxhydrigen).shootPattern = new ShootMulti(new ShootBarrel() {{
                barrels = new float[]{
                        5f, -3f, 0,
                        -5f, -3f, 0,
                        11f, -2f, 0,
                        -11f, -2f, 0
                };
                shots = 4;
            }}, new ShootPattern() {{
                shots = 3;
                shotDelay = 12f;
            }});
            ammoTypes.get(NHItems.carbide).shootPattern = new ShootMulti(new ShootBarrel() {{
                barrels = new float[]{
                        5.5f, -3f, 0,
                        -5.5f, -3f, 0,
                        0, -3, 0,
                        11f, -2f, 0,
                        -11f, -2f, 0
                };
                shots = 5;
            }}, new ShootPattern() {{
                shots = 2;
                shotDelay = 20f;
            }});
            ammoTypes.get(NHItems.fusionEnergy).shootPattern = new ShootBarrel() {{
                barrels = new float[]{
                        -5f, -2f, 0,
                        11f, -3f, 0,
                        -11f, -3f, 0,
                        5f, -2f, 0,
                };
                shots = 8;
                shotDelay = 5f;
            }};
            ammoTypes.get(NHItems.thermoCoreNegative).shootPattern = new ShootBarrel() {{
                barrels = new float[]{
                        -5f, -2f, 0,
                        11f, -3f, 0,
                        -11f, -3f, 0,
                        5f, -2f, 0,
                };
                shots = 4;
                shotDelay = 9f;
            }};
            shoot = new ShootBarrel() {{
                barrels = new float[]{
                        5f, -3f, 0,
                        -5f, -3f, 0,
                        11f, -2f, 0,
                        -11f, -2f, 0
                };
                shots = 4;
            }};

            coolant = new ConsumeCoolant(0.6f);
        }};

        dendrite = new ItemTurret("dendrite") {{
            health = 6000;
            armor = 15;
            range = 360f;
            trackingRange = range * 1.4f;

            recoil = 6f;
            size = 4;
            shake = 12f;
            reload = 60f;

            rotateSpeed = 2.4f;

            shootSound = NHSounds.shootFlak6;

            ammo(
                    NHItems.ancimembrane, new NHBasicBulletType() {{
                        behavior(
                                new AccelBehavior(8.8f, -8.15f, 0.1f, 0.925f, Interp.pow2Out),
                                new IntervalPierceBehavior(10f, 0.9f),
                                new DamageConfig() {{
                                    damage = 580f;
                                    knockback = 3f;
                                    impact = true;
                                }},
                                new MotionConfig(4f, 92f),
                                new ShootConfig() {{
                                    reloadMultiplier = 0.5f;
                                }},
                                new StatusConfig() {{
                                    status = NHStatusEffects.entangled;
                                    statusDuration = 120f;
                                }},
                                new LightningConfig() {{
                                    lightningColor = NHColor.ancient;
                                    lightning = 2;
                                    lightningLengthRand = 5;
                                    lightningLength = 3;
                                }},
                                new CollideConfig() {{
                                    absorbable = false;
                                }},
                                new LightRenderConfig() {{
                                    hitSize = 12f;
                                    lightColor = NHColor.ancient;
                                }},
                                new DrawConfig() {{
                                    sprite = "circle-bullet";
                                    width = 155f;
                                    height = 7f;
                                    shrinkX = 0.45f;
                                    shrinkY = -2.48f;
                                    shrinkInterp = Interp.reverse;
                                    backColor = NHColor.ancient;
                                    frontColor = NHColor.ancientLight;
                                }},
                                new TrailConfig() {{
                                    trailColor = NHColor.ancient;
                                    trailWidth = 2.2f;
                                    trailLength = 12;
                                    trailParam = 1f;
                                    trailChance = 0.1f;
                                    trailEffect = FxPresets.trailToGray;
                                }}
                        );
                        MultiTrailBehavior trail = new MultiTrailBehavior();
                        TracerTrailType tracer = trail.tracer();
                        tracer.randRange = 3f;
                        tracer.updateSpacing = 0.5f;
                        behavior(trail);

                        lightningDamage = damage / 10f;

                        hitColor = NHColor.ancient;
                        smokeEffect = FxPresets.hugeSmokeGray;
                        shootEffect = new EffectWrapper(FxBuilder.shootLine(30f, 120f), backColor);
                        hitEffect = FxPresets.square45_6_45;
                        despawnEffect = new Effect(35f, 70f, e -> {
                            Draw.color(e.color, Color.white, e.fout() * 0.7f);
                            for (int i : Mathf.signs) {
                                Drawf.tri(e.x, e.y, height * 1.5f * e.fout(), width * 0.885f * e.fout(), e.rotation + i * 90);
                                Drawf.tri(e.x, e.y, height * 0.8f * e.fout(), width * 0.252f * e.fout(), e.rotation + 90 + i * 90);
                            }
                        });
                    }},
                    NHItems.setonAlloy, new NHBasicBulletType() {{
                        behavior(
                                new AccelBehavior(6f, -4f, 0.1f, 0.85f),
                                new DamageConfig() {{
                                    damage = 280f;
                                    knockback = 2f;
                                    hitShake = 5f;
                                    despawnShake = 5f;
                                }},
                                new MotionConfig(2.85f, 92f),
                                new ShootConfig() {{
                                    ammoMultiplier = 6f;
                                    reloadMultiplier = 1.75f;
                                }},
                                new HomingConfig() {{
                                    homingDelay = 20f;
                                    homingPower = 0.05f;
                                    homingRange = 120f;
                                }},
                                new StatusConfig() {{
                                    status = NHStatusEffects.blackWall;
                                    statusDuration = 120f;
                                }},
                                new PierceConfig() {{
                                    pierceBuilding = true;
                                    pierceCap = 8;
                                }},
                                new CollideConfig() {{
                                    despawnHit = true;
                                }},
                                new LightningConfig() {{
                                    lightningColor = NHColor.ancient;
                                    lightning = 1;
                                    lightningCone = 360f;
                                    lightningLengthRand = 12;
                                    lightningLength = 4;
                                }},
                                new LightRenderConfig() {{
                                    lightColor = NHColor.ancient;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosionDull;
                                    despawnSound = Sounds.explosionDull;
                                }},
                                new DrawConfig() {{
                                    width = 10f;
                                    height = 35f;
                                    drawSize = 300f;
                                    shrinkX = shrinkY = 0;
                                    backColor = NHColor.ancient;
                                    frontColor = NHColor.ancientLight;
                                }},
                                new TrailConfig() {{
                                    trailColor = NHColor.ancient;
                                    trailLength = 15;
                                    trailWidth = 2f;
                                    trailEffect = FxPresets.trailToGray;
                                }}
                        );
                        lightningDamage = damage * 0.8f;

                        hitColor = NHColor.ancient;
                        hitEffect = FxPresets.hitSparkLarge;
                        despawnEffect = FxPresets.square45_6_45;
                        shootEffect = new EffectWrapper(FxBuilder.shootLine(22, 20f), backColor);
                        smokeEffect = FxPresets.hugeSmokeGray;
                    }}
            );

            ammoTypes.get(NHItems.ancimembrane).shootPattern = new ShootSpread() {{
                shots = 15;
                spread = 8;
            }};
            ammoTypes.get(NHItems.setonAlloy).shootPattern = new ShootAlternate() {{
                shots = 3;
                shotDelay = 5;
                spread = 11f;
            }};

            shootCone = 35f;
            ammoPerShot = 6;
            maxAmmo = 30;
            cooldownTime = 65f;

            squareSprite = false;
            drawer = new DrawTurret("reinforced-") {{
                parts.add(
                        new RegionPart("-top") {{
                            layerOffset = 0.1f;
                            heatLayerOffset = 0;
                        }},
                        new RegionPart("-back") {{
                            mirror = true;
                            layerOffset = 0.1f;

                            moveX = 1.5f;
                            moveY = -1.5f;
                            progress = PartProgress.recoil;
                            heatLayerOffset = 0;
                        }},
                        new RegionPart("-panel") {{
                            layerOffset = 0.1f;

                            moveX = 0;
                            moveY = 2.75f;

                            heatProgress = PartProgress.warmup;
                            progress = NHPartProgress.recoilWarmup;
                            heatLayerOffset = 0;
                        }}
                );
            }};

            warmupMaintainTime = 45f;
            shootWarmupSpeed = 0.04f;
            minWarmup = 0.85f;

            outlineColor = Pal.darkOutline;
            canOverdrive = false;
            coolant = consume(new ConsumeLiquid(NHLiquids.quantumLiquid, 15f / 60f));
            coolantMultiplier = 2f;
            consumePowerCond(12f, TurretBuild::isActive);
            unitSort = UnitSorts.weakest;
            requirements(Category.turret, with(
                    NHItems.seniorProcessor, 200,
                    NHItems.ancimembrane, 200,
                    NHItems.zeta, 250,
                    NHItems.metalOxhydrigen, 150
            ));
        }};

        electro = new ItemTurret("electro") {{
            requirements(Category.turret, with(
                    NHItems.juniorProcessor, 200,
                    Items.carbide, 150,
                    Items.surgeAlloy, 100,
                    NHItems.phaseFabric, 100
            ));
            canOverdrive = false;

            health = 3200;
            outlineColor = Pal.darkOutline;
            velocityRnd = 0.2f;

            ammo(
                    NHItems.juniorProcessor, new NHBasicBulletType() {{
                        behavior(
                                new ArtilleryBehavior(),
                                new DamageConfig() {{
                                    damage = 40f;
                                    hitShake = 1.2f;
                                    despawnShake = 1.2f;

                                }},
                                new MotionConfig(6f, 120f) {{
                                    scaleLife = true;
                                }},
                                new StatusConfig() {{
                                    status = NHStatusEffects.emp2;
                                }},
                                new HomingConfig() {{
                                    homingRange = 20f;
                                    homingPower = 0.12f;
                                }},
                                new TrailConfig() {{
                                    trailChance = 0.8f;
                                    trailEffect = FxPresets.triSpark1;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.none;
                                }}
                        );
                        sprite = "shell";
                        hitEffect = Fx.none;
                        despawnEffect = Fx.none;
                        shootEffect = Fx.shootBig;
                        fragBullet = new NHBasicBulletType() {{
                            behavior(
                                    new DamageConfig() {{
                                        damage = 40f;
                                        buildingDamageMultiplier = 0f;
                                    }},
                                    new MotionConfig(0f, 120f),
                                    new CollideConfig() {{
                                        collides = false;
                                        hittable = false;
                                        absorbable = false;
                                    }},
                                    new LightningConfig() {{
                                        lightningColor = Pal.techBlue;
                                    }},
                                    new DamageFieldBehavior() {{
                                        radius = 12f;
                                        radiusGrowth = 0.25f;
                                        status = NHStatusEffects.emp2;
                                        sparkFx = FxPresets.triSpark1;
                                    }},
                                    new DamageFieldDrawer()
                            );
                            hitEffect = despawnEffect = Fx.none;
                        }};
                        fragBullets = 1;

                        backColor = lightColor = lightningColor = trailColor = hitColor = Pal.techBlue;
                    }},
                    NHItems.seniorProcessor, new NHBasicBulletType() {{
                        behavior(
                                new ArtilleryBehavior(),
                                new DamageConfig() {{
                                    damage = 75f;
                                    hitShake = 2f;
                                    despawnShake = 2f;

                                }},
                                new MotionConfig(6.5f, 150f) {{
                                    scaleLife = true;
                                }},
                                new RangeConfig() {{
                                    rangeChange = 45f;
                                }},
                                new StatusConfig() {{
                                    status = NHStatusEffects.emp3;
                                }},
                                new HomingConfig() {{
                                    homingRange = 22f;
                                    homingPower = 0.13f;
                                }},
                                new TrailConfig() {{
                                    trailChance = 0.8f;
                                    trailEffect = FxPresets.triSpark2;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.none;
                                }}
                        );
                        sprite = "shell";
                        hitEffect = new OptionalMultiEffect(
                                FxBuilder.subEffect(130f, 85f, 12, 30f, Interp.pow2Out, (i, x, y, rot, fin) -> {
                                    float fout = Interp.pow2Out.apply(1 - fin);
                                    float finpow = Interp.pow3Out.apply(fin);
                                    Tmp.v1.trns(rot, 25 * finpow);
                                    Draw.color(NHItems.seniorProcessor.color);
                                    for (int s : Mathf.signs) {
                                        Drawf.tri(x, y, 14 * fout, 30 * Mathf.curve(finpow, 0, 0.3f) * FxBuilder.fout(fin, 0.15f), rot + s * 90);
                                    }
                                })
                        );
                        despawnEffect = Fx.none;
                        shootEffect = Fx.shootBig;
                        fragBullet = new NHBasicBulletType() {{
                            behavior(
                                    new DamageConfig() {{
                                        damage = 75f;
                                        buildingDamageMultiplier = 0f;
                                    }},
                                    new MotionConfig(0f, 120f),
                                    new CollideConfig() {{
                                        collides = false;
                                        hittable = false;
                                        absorbable = false;
                                    }},
                                    new LightningConfig() {{
                                        lightningColor = NHItems.seniorProcessor.color;
                                    }},
                                    new DamageFieldBehavior() {{
                                        radius = 16f;
                                        radiusGrowth = 0.28f;
                                        status = NHStatusEffects.emp3;
                                        sparkFx = FxPresets.triSpark2;
                                    }},
                                    new DamageFieldDrawer()
                            );
                            hitEffect = despawnEffect = Fx.none;
                        }};
                        fragBullets = 1;

                        backColor = lightColor = lightningColor = trailColor = hitColor = NHItems.seniorProcessor.color;
                    }}
            );

            reload = 120f;
            shootY = 10f;
            rotateSpeed = 2f;
            shootCone = 15f;
            consumeAmmoOnce = true;
            shootSound = NHSounds.shootThermo2;

            consumePower(1000 / 60f);

            drawer = new DrawTurret("reinforced-") {{
                parts.addAll(
                        new RegionPart("-blade") {{
                            mirror = true;
                            moveX = 1f;
                            moveY = -1.5f;
                            progress = PartProgress.warmup;

                            heatColor = Pal.techBlue;
                            heatLightOpacity = 0.2f;
                        }},
                        new RegionPart("-barrel") {{
                            moveY = -3f;
                            progress = PartProgress.recoil;

                            heatColor = Pal.techBlue;
                            heatLightOpacity = 0.2f;
                        }},
                        new RegionPart("-bottom") {{
                            mirror = true;
                            under = true;
                            moveY = -0.8f;
                            moveX = 0.8f;
                            progress = PartProgress.recoil;

                            heatColor = Pal.techBlue;
                            heatLightOpacity = 0.2f;
                        }},
                        new RegionPart("-upper") {{
                            mirror = true;
                            under = true;
                        }}
                );
            }};

            minWarmup = 0.8f;

            shootWarmupSpeed = 0.08f;

            scaledHealth = 300;
            range = 350f;
            size = 4;

            shootEffect = FxBuilder.square(NHColor.ancient, 55f, 12, 60, 6);

            limitRange(-5f);
        }};

        hive = new ItemTurret("hive") {{
            size = 4;
            health = 3200;
            armor = 10;

            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.multipleSteel, 300,
                    NHItems.seniorProcessor, 60,
                    NHItems.juniorProcessor, 120,
                    NHItems.presstanium, 200,
                    Items.graphite, 150
            ));
            outlineColor = Pal.darkOutline;

            warmupMaintainTime = 90f;
            shootWarmupSpeed /= 2f;

            reload = 150;
            targetGround = false;

            range = 8 * 70;
            trackingRange = range * 1.4f;
            xRand = 6f;
            velocityRnd = 0.105f;

            shootY = 8;

            rotateSpeed = 3;
            cooldownTime = 60f;
            recoil = 1.25f;

            Color heatC = Pal.turretHeat.cpy().lerp(Color.red, 0.33f);
            heatColor = heatC;

            shake = 1.1f;
            shootSound = Sounds.shootMissileLarge;

            shoot = new AdaptedShootHelix() {{
                flip = true;
                shots = 10;
                mag = 1.65f;
                scl = 6f;
                shotDelay = 3.5f;
                offset = 9.75f * Mathf.PI2;
                rotSpeedOffset = 0.015f;
                rotSpeedBegin = 0.925f;
            }};

            canOverdrive = true;

            ammo(
                    NHItems.juniorProcessor, new NHBasicBulletType() {{
                        behavior(
                                new AccelBehavior(1.4f, 8f, 0.005f, 0.75f),
                                new DamageConfig() {{
                                    damage = 75f;
                                    hitShake = 1.1f;


                                }},
                                new MotionConfig(5.2f, 100f),
                                new SplashConfig() {{
                                    splashDamageRadius = 12f;
                                }},
                                new ShootConfig() {{
                                    ammoMultiplier = 8f;
                                    inaccuracy = 0.3f;
                                }},
                                new StatusConfig() {{
                                    status = NHStatusEffects.emp2;
                                    statusDuration = 180f;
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
                                    lightningType = SpecialBullets.lightningAir;
                                }},
                                new CollideConfig() {{
                                    collideFloor = false;
                                    collidesGround = false;
                                    collidesTiles = false;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosionDull;
                                    despawnSound = Sounds.explosionDull;
                                    hitSoundVolume = 0.6f;
                                }},
                                new DrawConfig() {{
                                    sprite = NHBullets.STRIKE;
                                    width = 7f;
                                    height = 13f;
                                    shrinkY = 0f;
                                    backColor = Pal.bulletYellowBack;
                                    frontColor = Pal.bulletYellow;
                                }},
                                new TrailConfig() {{
                                    trailColor = NHColor.trail;
                                    trailWidth = 1f;
                                    trailLength = 15;
                                }}
                        );
                        hitColor = Pal.bulletYellowBack;
                        despawnEffect = Fx.smoke;
                        hitEffect = FxPresets.hitSpark;
                        shootEffect = EffectWrapper.wrap(Fx.shootBigSmoke2, 180, true);
                        smokeEffect = FxPresets.hugeSmokeGray;
                        splashDamage = damage / 3f;
                        lightningDamage = damage / 2f;
                        hitSoundPitch -= 0.11f;
                        lightColor = Pal.bulletYellow;
                    }},
                    NHItems.seniorProcessor, new NHBasicBulletType() {{
                        behavior(
                                new AccelBehavior(0.6f, 6f, 0.005f, 0.75f),
                                new DamageConfig() {{
                                    damage = 200f;
                                    hitShake = 6.1f;
                                    despawnShake = 6.1f;
                                }},
                                new MotionConfig(5.2f, 142f),
                                new SplashConfig() {{
                                    splashDamageRadius = 64f;
                                    scaledSplashDamage = true;
                                }},
                                new ShootConfig() {{
                                    reloadMultiplier = 0.25f;
                                    inaccuracy = 0.3f;
                                }},
                                new RangeConfig() {{
                                    rangeChange = 80f;
                                }},
                                new StatusConfig() {{
                                    status = NHStatusEffects.emp3;
                                    statusDuration = 640f;
                                }},
                                new HomingConfig() {{
                                    weaveMag = 2f;
                                    weaveScale = 8f;
                                    homingDelay = 5f;
                                    homingPower = 0.325f;
                                    homingRange = 320f;
                                }},
                                new LightningConfig() {{
                                    lightningColor = Pal.bulletYellowBack;
                                    lightning = 4;
                                    lightningLength = 12;
                                    lightningLengthRand = 18;
                                    lightningType = SpecialBullets.lightningAir;
                                }},
                                new CollideConfig() {{
                                    collideFloor = false;
                                    collidesGround = false;
                                    collidesTiles = false;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                    despawnSound = Sounds.explosion;
                                }},
                                new DrawConfig() {{
                                    sprite = NHBullets.STRIKE;
                                    width = 14f;
                                    height = 28f;
                                    shrinkY = 0f;
                                    backColor = Pal.bulletYellowBack;
                                    frontColor = Pal.bulletYellow;
                                }},
                                new TrailConfig() {{
                                    trailColor = NHColor.trail;
                                    trailWidth = 2f;
                                    trailLength = 18;
                                }}
                        );
                        splashDamage = damage / 5f;
                        lightningDamage = damage / 2f;
                        lightColor = Pal.bulletYellow;

                        hitColor = Pal.bulletYellowBack;
                        despawnEffect = FxBuilder.blast(backColor, 64f);
                        hitEffect = FxBuilder.subEffect(90f, 120f, 18, 60f, Interp.pow2Out, (i, x, y, rot, fin) -> {
                            float fout = 1 - fin;
                            Draw.color(hitColor, Color.white, fin * 0.7f);
                            float f = NHFunc.rand(i).random(5, 8) * Mathf.curve(fin, 0, 0.1f) * fout;
                            Fill.circle(x, y, f);
                            Drawf.light(x, y, f * 1.25f, hitColor, 0.7f);
                        });
                        shootEffect = EffectWrapper.wrap(FxPresets.circleSplash, hitColor);
                        smokeEffect = EffectWrapper.wrap(FxPresets.missileShoot, Color.gray.cpy().a(0.84f));
                    }}
            );
            ammoPerShot = 4;
            maxAmmo = 120;

            AdaptedShootHelix shootS = (AdaptedShootHelix) shoot.copy();
            shootS.flip = false;
            shootS.shots = 4;
            shootS.shotDelay = 6;
            shootS.mag /= 2;
            shootS.scl *= 2;
            shootS.offset = shootS.scl * Mathf.PI2;
            ammoTypes.get(NHItems.juniorProcessor).shootPattern = shoot;
            ammoTypes.get(NHItems.seniorProcessor).shootPattern = shootS;

            float mainMoveX = 2.5f;
            drawer = new DrawTurret("reinforced-") {{
                parts.add(new RegionPart("-barrel-main") {{
                    mirror = true;
                    moveX = mainMoveX;
                    heatColor = heatC;
                    heatLightOpacity = 0.86f;
                }});

                parts.add(new RegionPart("-charger") {{
                    mirror = true;
                    moveX = mainMoveX;

                    moves.add(new PartMove() {{
                        y = -1f;
                        x = 1f;
                        progress = PartProgress.warmup.compress(0.3f, 0.86f);
                    }});
                }});

                parts.add(new RegionPart("-back") {{
                    mirror = true;

                    moveX = mainMoveX;

                    moves.add(new PartMove() {{
                        y = -1f;
                        x = 1.5f;
                        progress = PartProgress.warmup.compress(0.4f, 0.95f);
                    }});
                }});
            }};

            liquidCapacity = 120;
            coolantMultiplier = 2.4f;
            coolant = new ConsumeLiquid(Liquids.water, 0.5f);

            squareSprite = false;
        }};

        prism = new ItemTurret("prism") {{
            size = 4;
            recoil = 2f;
            health = 6500;

            armor = 25;

            unitSort = UnitSorts.strongest;

            outlineColor = Pal.darkOutline;

            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.irayrondPanel, 100,
                    NHItems.seniorProcessor, 120,
                    Items.tungsten, 350,
                    NHItems.zeta, 500
            ));
            shootY = 4f;

            minWarmup = 0.9f;
            warmupMaintainTime = 25f;
            shootWarmupSpeed /= 2f;

            shootSound = Sounds.shootSmite;

            rotateSpeed = 1.1f;

            cooldownTime = 90f;

            squareSprite = false;
            drawer = new DrawTurret("reinforced-") {{
                heatColor = Color.red;

                parts.add(new RegionPart("-top") {{
                    under = turretShading = true;
                    layerOffset = outlineLayerOffset = -0.0015f;
                    heatLayerOffset = -0.0005f;
                }}, new RegionPart("-barrel") {{
                    heatColor = Color.red;
                    mirror = true;
                    layerOffset = 0.001f;
                    outlineLayerOffset = -0.0025f;
                    moveY = 1f;
                    moveX = 1.5f;
                    moveRot = 8f;

                    progress = PartProgress.warmup.blend(smoothReload, 0.5f);

                    children.add(new RegionPart("") {{
                        name = NewHorizon.name("prism-barrel-charger");
                        mirror = true;
                        layerOffset = 0.001f;
                        outlineLayerOffset = -0.0025f;
                        moveX = 0.75f;
                        moveY = -0.75f;
                        progress = PartProgress.warmup;
                    }});

                    progress = NHPartProgress.recoilWarmup;
                }});
            }};

            reload = 420f;
            shootCone = 5f;

            ammoPerShot = 16;
            maxAmmo = 80;

            ammo(
                    NHItems.fusionEnergy, new DelayedPointBulletType() {{
                        behavior(
                                new DamageConfig(1200f) {{
                                    hitShake = despawnShake = 2f;

                                }},
                                new LightningConfig(3, 40f) {{
                                    lightningColor = NHColor.lightSkyMiddle;
                                    lightningLength = lightningLengthRand = 8;
                                }},
                                new RangeConfig() {{
                                    rangeOverride = 600;
                                }},
                                new ShootConfig() {{
                                    ammoMultiplier = 1;
                                }},
                                new StatusConfig(NHStatusEffects.ultFireBurn, 600f),
                                new LightRenderConfig(NHColor.lightSkyMiddle),
                                new TrailConfig() {{
                                    trailColor = NHColor.lightSkyMiddle;
                                    trailEffect = new Effect(30f, 50f, e -> {
                                        Draw.color(e.color, Color.white, e.fout() * 0.6f);

                                        float f = e.finpow();
                                        Rand rand = Fx.rand;
                                        rand.setSeed(e.id + 1);
                                        Angles.randLenVectors(e.id, 6, 16, 0, 360, (x, y) -> {
                                            Fill.poly(e.x + x * f, e.y + y * f, 3, rand.random(3, 5) * e.fout(),
                                                    rand.random(360) + rand.random(80, 220) * e.fin(Interp.pow3Out));
                                            Drawf.light(e.x + x * f, e.y + y * f, 8, e.color, 0.7f);
                                        });
                                    });
                                }}
                        );
                        hitColor = NHColor.lightSkyBack;
                        despawnEffect = FxPresets.lightningHitLarge;
                        hitEffect = FxPresets.hitSparkHuge;
                        shootEffect = EffectWrapper.wrap(FxBuilder.shootLine(32f, 12f), hitColor);
                        smokeEffect = EffectWrapper.wrap(FxPresets.square45_6_45, hitColor);
                        width = 15f;
                        errorCorrectionRadius = 32;

                        trailSpacing *= 2f;

                        fragBullets = 2;

                        fragBullet = new ChainBulletType(700) {{
                            length = 0;
                            collidesAir = collidesGround = true;
                            quietShoot = true;
                            hitColor = NHColor.lightSkyBack;
                            lightColor = lightningColor = trailColor = NHColor.lightSkyMiddle;
                            thick = 7.3f;
                            maxHit = 5;
                            hitEffect = FxPresets.lightningHitSmall;
                            effectController = (t, f) -> {
                                DelayedPointBulletType.laser.at(f.getX(), f.getY(), thick, hitColor, new Vec2().set(t));
                            };
                        }};
                    }},
                    NHItems.thermoCorePositive, new DelayedPointBulletType() {{
                        behavior(
                                new DamageConfig(500f) {{
                                    hitShake = despawnShake = 5f;

                                }},
                                new SplashConfig(800f, 120f),
                                new LightningConfig(5, 80f) {{
                                    lightningColor = NHColor.thermoPst;
                                    lightningLength = lightningLengthRand = 18;
                                }},
                                new RangeConfig() {{
                                    rangeOverride = 600;
                                }},
                                new ShootConfig() {{
                                    ammoMultiplier = 1;
                                    reloadMultiplier = 0.75f;
                                }},
                                new StatusConfig(NHStatusEffects.scrambler, 600f),
                                new SoundConfig() {{
                                    hitSound = despawnSound = NHSounds.shock;
                                    hitSoundVolume = 2;
                                }},
                                new LightRenderConfig(NHColor.thermoPst),
                                new TrailConfig() {{
                                    trailColor = NHColor.thermoPst;
                                    trailEffect = FxPresets.square45_4_45;
                                }}
                        );
                        hitColor = NHColor.thermoPst;
                        hitEffect = FxPresets.square45_6_45;
                        shootEffect = EffectWrapper.wrap(FxBuilder.shootLine(32f, 12f), hitColor);
                        smokeEffect = EffectWrapper.wrap(FxPresets.square45_6_45, hitColor);
                        width = 15f;

                        trailSpacing *= 2f;

                        despawnEffect = new OptionalMultiEffect(
                                FxBuilder.smoothColorCircle(hitColor, splashDamageRadius + 50f, 95f),
                                FxBuilder.circleOut(95f, splashDamageRadius + 50f, 2),
                                FxBuilder.spreadOutSpark(160f, splashDamageRadius + 40f, 72, 4, 72f, 13f, 4f, Interp.pow3Out)
                        );

                        fragBullets = 2;
                        fragBullet = TurretBullets.hyperBlast_linker;
                        fragLifeMax = 1.3f;
                        fragLifeMin = 0.6f;
                        fragVelocityMax = 0.55f;
                        fragVelocityMin = 0.2f;
                    }}
            );

            shake = 4;
            hasLiquids = true;
            liquidCapacity = 80f;
            coolant = new ConsumeCoolant(0.5f);
            coolantMultiplier = 2.25f;
            range = 520f;
            trackingRange = range * 1.4f;
        }};

        railGun = new ItemTurret("rail-gun") {
            {
                unitSort = (u, x, y) -> -u.speed();

                maxAmmo = 40;
                ammoPerShot = 8;

                squareSprite = false;
                drawer = new DrawTurret("reinforced-") {{
                    parts.add(
                            new RegionPart("-acceler") {{
                                mirror = false;
                                // under = turretShading = true;
                                moveX = 0;
                                moveY = -5f;

                                progress = PartProgress.recoil;
                            }},
                            new RegionPart("-top") {{
                                outline = true;
                                heatLight = false;
                                mirror = false;
                                // under = turretShading = true;
                                moveX = 0;
                                moveY = 0;
                            }}
                    );
                }};

                ammo(
                        NHItems.irayrondPanel, TurretBullets.railGun_irayrondPanel,
                        NHItems.setonAlloy, TurretBullets.railGun_setonAlloy,
                        NHItems.nodexPlate, TurretBullets.railGun_nodexPlate
                );

                consumePowerCond(12f, TurretBuild::isActive);

                shoot = new ShootPattern() {{
                    shots = 1;
                    firstShotDelay = 90f;
                }};

                moveWhileCharging = false;
                shootCone = 6f;

                size = 4;
                health = 4550;
                armor = 15f;
                reload = 200f;
                recoil = 1f;
                shake = 8f;
                range = 620f;
                trackingRange = range * 1.4f;
                minRange = 160f;
                rotateSpeed = 1.5f;

                buildType = () -> new ItemTurretBuild() {
                    @Override
                    public void drawSelect() {
                        super.drawSelect();
                        Drawf.dashCircle(x, y, minRange, Pal.redderDust);
                    }

                    @Override
                    protected boolean validateTarget() {
                        return (!Units.invalidateTarget(target, canHeal() ? Team.derelict : team, x, y) && !within(target, minRange))
                                || isControlled() || logicControlled();
                    }
                };

                shootSound = NHSounds.shootRailgun1;
//			heatColor = NHItems.irayrondPanel.color;

                outlineColor = Pal.darkOutline;
                accurateDelay = true;

                coolantMultiplier = 0.55f;
                cooldownTime = 90f;
                coolant = consumeCoolant(0.3f);

                requirements(Category.turret, with(
                        NHItems.setonAlloy, 150,
                        NHItems.seniorProcessor, 200,
                        NHItems.zeta, 500,
                        Items.phaseFabric, 125
                ));
            }

            @Override
            public void drawPlace(int x, int y, int rotation, boolean valid) {
                super.drawPlace(x, y, rotation, valid);

                Drawf.dashCircle(x * tilesize + offset, y * tilesize + offset, minRange, Pal.redderDust);
            }

            @Override
            public void setStats() {
                super.setStats();
                stats.add(Stat.shootRange, minRange / tilesize, StatUnit.blocks);
            }
        };

        vortex = new ItemTurret("vortex") {{
            requirements(Category.turret, with(
                    NHItems.multipleSteel, 120,
                    NHItems.seniorProcessor, 80,
                    NHItems.presstanium, 200,
                    NHItems.phaseFabric, 100,
                    NHItems.zeta, 320
            ));

            drawer = new DrawTurret() {{
                parts.add(new RegionPart("-side") {{
                    moveX = 2f;
                    under = true;
                    outline = true;
                    mirror = true;
                    progress = PartProgress.warmup;
                }});

                parts.add(new RegionPart("-barrel") {{
                    moveY = -1.75f;
                    progress = PartProgress.recoil;
                }});
            }};

            size = 4;
            shootY = 12f;
            maxAmmo = 80;
            reload = 15f;
            health = 2600;
            recoil = 0.74f;
            shootCone = 30f;
            range = 45 * 8f;
            minWarmup = 0.9f;
            liquidCapacity = 90;
            rotateSpeed = 1.22f;
            coolantMultiplier = 3f;
            shootWarmupSpeed = 0.07f;

            shootSound = NHSounds.laser4;
            outlineColor = Pal.darkOutline;

            ammo(
                    NHItems.multipleSteel, new NHBasicBulletType() {{
                        behavior(
                                new ArtilleryTrailBehavior(),
                                new DamageConfig(160f) {{
                                    shieldDamageMultiplier = 100f / 160f;
                                    buildingDamageMultiplier = 0.25f;
                                    hitShake = 1f;
                                }},
                                new SplashConfig() {{
                                    splashDamage = 160f;
                                    splashDamageRadius = 40f;
                                }},
                                new MotionConfig(7.5f, 50f),
                                new CollideConfig() {{
                                    collides = true;
                                    collidesAir = true;
                                }},
                                new PierceConfig() {{
                                    pierceCap = 3;
                                }},
                                new DrawConfig() {{
                                    sprite = "bullet";
                                    width = 12;
                                    height = 20;
                                    shrinkX = 0.3f;
                                    backColor = NHItems.multipleSteel.color;
                                    frontColor = NHColor.lightSkyFront;
                                }},
                                new TrailConfig() {{
                                    trailColor = NHItems.multipleSteel.color;
                                    trailEffect = FxPresets.polyTrail;
                                    trailLength = 15;
                                    trailParam = 1.2f;
                                    trailWidth = 2.5f;
                                    trailInterval = 4f;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }}
                        );
                        hitColor = NHItems.multipleSteel.color;
                        hitEffect = FxPresets.hitSparkLarge;
                        shootEffect = FxBuilder.shootCircle(32);
                        despawnEffect = FxPresets.square45_6_45;
                        lightColor = NHItems.multipleSteel.color;
                    }},
                    NHItems.phaseFabric, new NHBasicBulletType() {{
                        behavior(
                                new ArtilleryTrailBehavior(),
                                new DamageConfig(80f) {{
                                    shieldDamageMultiplier = 150f / 80f;
                                    buildingDamageMultiplier = 0.25f;
                                    hitShake = 1f;
                                }},
                                new SplashConfig() {{
                                    splashDamage = 80f;
                                    splashDamageRadius = 24f;
                                }},
                                new MotionConfig(8f, 45f),
                                new CollideConfig() {{
                                    collides = true;
                                    collidesAir = true;
                                }},
                                new PierceConfig() {{
                                    pierceCap = 4;
                                }},
                                new DrawConfig() {{
                                    sprite = "bullet";
                                    width = 12;
                                    height = 20;
                                    shrinkX = 0.3f;
                                    backColor = Items.phaseFabric.color;
                                    frontColor = Color.white;
                                }},
                                new TrailConfig() {{
                                    trailColor = Items.phaseFabric.color;
                                    trailEffect = FxPresets.polyTrail;
                                    trailLength = 15;
                                    trailParam = 1.2f;
                                    trailWidth = 2.5f;
                                    trailInterval = 4f;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }}
                        );
                        hitColor = Items.phaseFabric.color;
                        hitEffect = FxPresets.hitSparkLarge;
                        shootEffect = FxBuilder.shootCircle(32);
                        despawnEffect = FxPresets.square45_6_45;
                        smokeEffect = Fx.shootSmokeDisperse;
                        lightColor = Items.phaseFabric.color;
                    }},
                    NHItems.irayrondPanel, new NHBasicBulletType() {{
                        behavior(
                                new ArtilleryTrailBehavior(),
                                new DamageConfig(200f) {{
                                    shieldDamageMultiplier = 120f / 200f;
                                    buildingDamageMultiplier = 0.25f;
                                    hitShake = 1f;
                                }},
                                new SplashConfig() {{
                                    splashDamage = 200f;
                                    splashDamageRadius = 40f;
                                }},
                                new MotionConfig(10f, 40f),
                                new CollideConfig() {{
                                    collides = true;
                                    collidesAir = true;
                                }},
                                new PierceConfig() {{
                                    pierceCap = 4;
                                }},
                                new DrawConfig() {{
                                    sprite = "bullet";
                                    width = 15;
                                    height = 22;
                                    shrinkX = 0.3f;
                                    backColor = NHItems.irayrondPanel.color;
                                    frontColor = Color.white;
                                }},
                                new TrailConfig() {{
                                    trailColor = NHItems.irayrondPanel.color;
                                    trailEffect = FxPresets.polyTrail;
                                    trailLength = 15;
                                    trailParam = 1.2f;
                                    trailWidth = 2.5f;
                                    trailInterval = 4f;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }}
                        );
                        hitColor = NHItems.irayrondPanel.color;
                        hitEffect = FxPresets.hitSparkLarge;
                        shootEffect = FxBuilder.shootCircle(32);
                        despawnEffect = FxPresets.square45_6_45;
                        smokeEffect = Fx.shootSmokeDisperse;
                        lightColor = NHItems.irayrondPanel.color;
                    }}
            );
            ammoTypes.get(NHItems.multipleSteel).shootPattern = new ShootHelix() {
                {
                    mag = 2f;
                    scl = 3f;
                    offset = Mathf.PI / 2f;
                }

                @Override
                public void shoot(int totalShots, BulletHandler handler, @Nullable Runnable barrelIncrementer) {
                    for (int i = 0; i < shots; i++) {
                        for (int sign : Mathf.signs) {
                            handler.shoot(5.5f * sign, 0, 0, firstShotDelay + shotDelay * i);
                            handler.shoot(5.5f * sign, 0, 0, firstShotDelay + shotDelay * i,
                                    b -> b.moveRelative(0f, Mathf.sin(b.time + offset, scl, mag * sign)));
                        }
                    }
                }
            };
            ammoTypes.get(NHItems.phaseFabric).shootPattern = new ShootHelix() {
                {
                    mag = 2f;
                    scl = 3f;
                    offset = Mathf.PI / 2f;
                }

                @Override
                public void shoot(int totalShots, BulletHandler handler, @Nullable Runnable barrelIncrementer) {
                    for (int i = 0; i < shots; i++) {
                        for (int sign : Mathf.signs) {
                            handler.shoot(5.5f * sign, 0, 0, firstShotDelay + shotDelay * i,
                                    b -> b.moveRelative(0f, Mathf.sin(b.time + offset, scl, mag * sign)));
                            handler.shoot(5.5f * sign, 0, 0, firstShotDelay + shotDelay * i,
                                    b -> b.moveRelative(0f, Mathf.sin(b.time * 1.5f + offset, scl / 1.5f, mag * sign * 2f)));
                        }
                    }
                }
            };
            ammoTypes.get(NHItems.irayrondPanel).shootPattern = new ShootHelix() {
                {
                    mag = 2f;
                    scl = 2f;
                    offset = Mathf.PI * 0.75f;
                }

                @Override
                public void shoot(int totalShots, BulletHandler handler, @Nullable Runnable barrelIncrementer) {
                    for (int i = 0; i < shots; i++) {
                        for (int sign : Mathf.signs) {
                            handler.shoot(5.5f * sign, 0, 0, firstShotDelay + shotDelay * i);
                            handler.shoot(5.5f * sign, 0, 0, firstShotDelay + shotDelay * i,
                                    b -> b.moveRelative(0f, Mathf.sin(b.time + offset, scl, mag * sign)));
                            handler.shoot(5.5f * sign, 0, 0, firstShotDelay + shotDelay * i,
                                    b -> b.moveRelative(0f, Mathf.sin(b.time + offset, scl / 1.5f, mag * sign * 2f)));
                        }
                    }
                }
            };

            coolant = new ConsumeCoolant(0.6f);
        }};

        atomSeparator = new LaserTurret("atom-separator") {{
            health = 12000;
            range = 360f;
            shootEffect = FxPresets.hugeSmokeGray;
            shootCone = 20f;
            recoil = 6f;
            size = 5;
            shake = 4f;
            reload = 60f;

            canOverdrive = false;
            accurateDelay = false;
            rotateSpeed = 3f;
            firingMoveFract = 0.15f;
            shootDuration = 200f;
            shootSound = Sounds.shootMeltdown;
            loopSound = NHSounds.loopLaser3;
            loopSoundVolume = 2f;
            shootType = TurretBullets.atomSeparator_beam;

            coolant = consumeCoolant(1f);
            consumePower(50f);
            unitSort = NHUnitSorts.slowest;
            requirements(Category.turret, with(
                    NHItems.seniorProcessor, 200,
                    NHItems.irayrondPanel, 200,
                    NHItems.zeta, 150,
                    NHItems.presstanium, 250,
                    NHItems.metalOxhydrigen, 150
            ));
        }};

        bloodStar = new ItemTurret("blood-star") {{
            size = 5;
            coolant = consumeCoolant(0.2f);
            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.irayrondPanel, 230,
                    NHItems.zeta, 300,
                    NHItems.seniorProcessor, 200,
                    NHItems.presstanium, 300
            ));
            recoil = 5f;
            reload = 150f;
            range = 520f;
            unitSort = (u, x, y) -> -u.hitSize();
            shootSound = NHSounds.shootFlak1;
            inaccuracy = 0f;
            //shoot = new ShootPattern() {{
            //    firstShotDelay = FxPresets.darkEnergyChargeBegin.lifetime;
            //}};

            heatColor = Items.surgeAlloy.color.cpy().lerp(Color.white, 0.2f);
            consumePowerCond(12f, TurretBuild::isActive);
            coolantMultiplier = 3f;

            health = 8000;

            ammo(
                    NHItems.thermoCorePositive, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig() {{
                                    damage = 600f;
                                    hitShake = despawnShake = 6f;


                                }},
                                new HomingConfig() {{
                                    homingPower = 0.08f;
                                    homingRange = 100f;
                                }},
                                new StatusConfig() {{
                                    status = NHStatusEffects.emp3;
                                    statusDuration = 90f;
                                }},
                                new DrawConfig() {{
                                    sprite = "large-bomb";
                                    width = height = 40;
                                    drawSize = 60f;
                                    shrinkX = shrinkY = 0;
                                    backColor = bloodStarHeat;
                                    frontColor = Color.white;
                                    spin = 3f;
                                }},
                                new LightRenderConfig() {{
                                    lightColor = bloodStarHeat;
                                }},
                                new TrailConfig() {{
                                    trailColor = bloodStarHeat;
                                    trailEffect = FxPresets.hitSparkLarge;
                                    trailInterval = 3f;
                                    trailLength = 40;
                                    trailWidth = 2.5f;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.blockExplodeExplosiveAlt;
                                }},
                                new MotionConfig(4f, 140f),
                                new LightningConfig() {{
                                    lightningColor = bloodStarHeat;
                                    lightning = 6;
                                    lightningLength = 12;
                                    lightningLengthRand = 12;
                                    lightningDamage = 0.5f * damage;
                                    lightningCone = 360;
                                }},
                                new SplashConfig() {{
                                    splashDamage = 0.5f * damage;
                                    splashDamageRadius = 60f;
                                }}
                        );
                        hitColor = bloodStarHeat;
                        hitEffect = new Effect(50, e -> {
                            Draw.color(backColor);
                            Fill.circle(e.x, e.y, e.fout() * height / 1.5f);
                            Lines.stroke(e.fout() * 3f);
                            Lines.circle(e.x, e.y, e.fin() * 80);
                            Lines.stroke(e.fout() * 2f);
                            Lines.circle(e.x, e.y, e.fin() * 50);
                            Angles.randLenVectors(e.id, 35, 18 + 100 * e.fin(), (x, y) ->
                                    lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 12 + 4)
                            );

                            Draw.color(frontColor);
                            Fill.circle(e.x, e.y, e.fout() * height / 2f);
                        });
                        shootEffect = FxBuilder.instShoot(backColor, frontColor);
                        despawnEffect = new OptionalMultiEffect(
                                FxBuilder.crossBlast(backColor, 120f),
                                FxBuilder.instHit(backColor, 3, 80f),
                                FxBuilder.spreadOutSpark(120f, splashDamageRadius + 30f, 36, 4, 42f, 17f, 4f, Interp.pow3Out)
                        );
                        smokeEffect = Fx.shootBigSmoke2;

                        intervalBullets = 2;
                        bulletInterval = 3f;
                        intervalBullet = new NHPointBulletType() {{
                            behavior(
                                    new LightningBehavior(),
                                    new DamageConfig() {{
                                        damage = 60;
                                    }},
                                    new LightningConfig() {{
                                        lightningColor = bloodStarHeat;
                                        lightningLength = 4;
                                        lightningLengthRand = 15;
                                    }}
                            );
                            trailColor = hitColor = lightColor = bloodStarHeat;
                        }};

                        behavior(new BulletBehavior() {
                            @Override
                            public void draw(BulletType type, Bullet b) {
                                float f = Mathf.curve(b.fout(), 0, 0.05f);
                                float f2 = Mathf.curve(b.fin(), 0, 0.1f);
                                Draw.color(((BasicBulletType) type).backColor);

                                float fi = Mathf.randomSeed(b.id, 360f);

                                for (int i : Mathf.signs) {
                                    DrawFunc.tri(b.x, b.y, 3 * f2 * f, 60 * f2 * f, fi + (i + 1) * 90 + Time.time * 2);
                                    DrawFunc.tri(b.x, b.y, 3 * f2 * f, 35 * f2 * f, fi + (i + 1) * 90 - Time.time * 2 + 90);
                                }
                            }

                            @Override
                            public boolean replaceDraw() {
                                return true;
                            }
                        });
                    }
            });
            ammoTypes.get(NHItems.thermoCorePositive).shootPattern = new ShootSpread() {{
                firstShotDelay = 90f;
                shots = 3;
                shootCone = 30f;
                shotDelay = 15f;
            }};
        }};

        concentration = new ContinuousOverheatTurret("concentration") {{
            requirements(Category.turret, with(
                    Items.carbide, 500,
                    NHItems.setonAlloy, 300,
                    NHItems.seniorProcessor, 200
            ));

            shootType = new NHPointBulletType() {{
                behavior(
                        new DamageConfig() {{
                            damage = 500;
                            shieldDamageMultiplier = 2f;
                            buildingDamageMultiplier = 0.5f;
                        }},
                        new UpgradePointLaserBehavior(),
                        new UpgradePointLaserDrawer(),
                        new StatusConfig() {{
                            status = NHStatusEffects.emp3;
                            statusDuration = 60;
                        }},
                        new RangeConfig() {{
                            range = 75 * 8;
                        }}
                );
                hitEffect = FxPresets.hitSpark;
                damageInterval = 6;
                sprite = "laser-white";

                oscScl /= 1.77f;
                oscMag /= 1.33f;
                hitShake = 2;

                trailLength = 8;
            }};

            drawer = new DrawTurret() {{
                parts.add(new RegionPart("-charger") {{
                    mirror = true;
                    under = true;
                    moveRot = 10;
                    moveX = 4.677f;
                    moveY = 6.8f;
                }});
                parts.add(new RegionPart("-side") {{
                    mirror = true;
                    under = true;
                    moveRot = 10;
                    moveX = 2.75f;
                    moveY = 2;
                }});
                parts.add(new RegionPart("-barrel") {{
                    moveY = -7.5f;
                    progress = progress.curve(Interp.pow2Out);
                }});
            }};

            shootSound = Sounds.none;
            loopSoundVolume = 1f;
            loopSound = NHSounds.largeBeam;

            shootWarmupSpeed = 0.08f;
            shootCone = 360f;

            aimChangeSpeed = 1.75f;
            rotateSpeed = 1.45f;
            canOverdrive = false;

            shootY = 16f;
            minWarmup = 0.8f;
            warmupMaintainTime = 45;
            shootWarmupSpeed /= 2;
            outlineColor = Pal.darkOutline;
            size = 5;
            range = 75 * 8f;
            scaledHealth = 300;
            armor = 10;

            unitSort = NHUnitSorts.slowest;

            consumePower(16);
            consumeLiquid(NHLiquids.xenFluid, 12f / 60f);
        }};

        executor = new ItemTurret("executor") {{
            size = 6;
            health = 15200;
            armor = 10;
            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.irayrondPanel, 650,
                    Items.tungsten, 375,
                    NHItems.seniorProcessor, 150,
                    NHItems.multipleSteel, 400
            ));
            ammo(
                    NHItems.thermoCorePositive, TurretBullets.executor_thermoCorePositive,
                    NHItems.thermoCoreNegative, TurretBullets.executor_thermoCoreNegative,
                    NHItems.fusionEnergy, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig() {{
                                    damage = 520f;
                                    hitShake = despawnShake = 4f;


                                }},
                                new HomingConfig() {{
                                    homingPower = 0.07f;
                                    homingRange = 520f;
                                    homingDelay = 18f;
                                }},
                                new PierceConfig() {{
                                    pierce = true;
                                    pierceBuilding = true;
                                    pierceCap = 3;
                                }},
                                new MotionConfig(5f, 60f),
                                new ShootConfig() {{
                                    ammoMultiplier = 2f;
                                }},
                                new DrawConfig() {{
                                    sprite = NHBullets.CIRCLE_BOLT;
                                    width = height = 10f;
                                    drawSize = 500f;
                                    shrinkX = shrinkY = 0f;
                                    backColor = NHItems.fusionEnergy.color.cpy().lerp(Color.valueOf("ffb347"), 0.6f);
                                    frontColor = Color.white;
                                }},
                                new LightRenderConfig() {{
                                    lightRadius = 65f;
                                    lightOpacity = 0.65f;
                                    lightColor = NHItems.fusionEnergy.color.cpy().lerp(Color.valueOf("ffb347"), 0.6f);
                                }},
                                new TrailConfig() {{
                                    trailColor = NHItems.fusionEnergy.color.cpy().lerp(Color.valueOf("ffb347"), 0.6f);
                                    trailEffect = Fx.none;
                                    trailChance = 0f;
                                    trailLength = 18;
                                    trailWidth = 2.4f;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                    despawnSound = Sounds.explosion;
                                }},
                                new AccelBehavior(3.5f, 7f, 0.05f, 0.7f),
                                new SplashConfig() {{
                                    splashDamage = damage * 0.35f;
                                    splashDamageRadius = 36f;
                                    scaledSplashDamage = true;
                                }},
                                new LightningConfig() {{
                                    lightningColor = NHItems.fusionEnergy.color.cpy().lerp(Color.valueOf("ffb347"), 0.6f);
                                    lightning = 2;
                                    lightningLength = 6;
                                    lightningLengthRand = 10;
                                    lightningDamage = damage * 0.5f;
                                    lightningCone = 360f;
                                }}
                        );
                        shootEffect = FxBuilder.shootCircleSmall(backColor);
                        smokeEffect = Fx.none;
                        hitEffect = FxPresets.hitSparkHuge;
                        despawnEffect = FxBuilder.crossBlast(backColor);
                    }},
                    NHItems.darkEnergy, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig() {{
                                    damage = 380f;
                                    hitShake = despawnShake = 5f;


                                }},
                                new HomingConfig() {{
                                    homingPower = 0.14f;
                                    homingRange = 620f;
                                    homingDelay = 22f;
                                }},
                                new PierceConfig() {{
                                    pierce = true;
                                    pierceCap = 3;
                                }},
                                new MotionConfig(4.6f, 92f),
                                new ShootConfig() {{
                                    ammoMultiplier = 3f;
                                }},
                                new DrawConfig() {{
                                    sprite = "bullet";
                                    width = 12f;
                                    height = 30f;
                                    drawSize = 600f;
                                    shrinkX = shrinkY = 0f;
                                    backColor = NHItems.darkEnergy.color;
                                    frontColor = NHColor.darkEnrFront;
                                }},
                                new LightRenderConfig() {{
                                    lightRadius = 70f;
                                    lightOpacity = 0.65f;
                                    lightColor = NHItems.darkEnergy.color;
                                }},
                                new TrailConfig() {{
                                    trailColor = NHItems.darkEnergy.color;
                                    trailEffect = Fx.none;
                                    trailChance = 0f;
                                    trailLength = 22;
                                    trailWidth = 1.8f;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                    despawnSound = Sounds.explosion;
                                }},
                                new AccelBehavior(3.4f, 7f, 0.08f, 0.78f),
                                new SplashConfig() {{
                                    splashDamage = damage * 0.6f;
                                    splashDamageRadius = 68f;
                                    scaledSplashDamage = true;
                                }},
                                new LightningConfig() {{
                                    lightningColor = NHItems.darkEnergy.color;
                                    lightning = 3;
                                    lightningLength = 8;
                                    lightningLengthRand = 14;
                                    lightningDamage = damage * 0.55f;
                                    lightningCone = 360f;
                                }}
                        );
                        shootEffect = FxBuilder.shootCircleSmall(backColor);
                        smokeEffect = Fx.none;
                        hitEffect = FxBuilder.lightningHitLarge(backColor);
                        despawnEffect = FxBuilder.crossBlast(backColor);
                    }}
            );

            shoot = new ShootBarrel() {{
                shots = 3;
                barrels = new float[]{
                        -11, 2, 0,
                        0, 2, 0,
                        11, 2, 0
                };
                shotDelay = 4f;
            }};

            canOverdrive = false;
            maxAmmo = 80;
            ammoPerShot = 8;
            xRand = 1;
            velocityRnd = 0.08f;
            reload = 16;
            shootCone = 50f;
            rotateSpeed = 2.5f;
            range = 440f;
            inaccuracy = 1;
            heatColor = TurretBullets.executor_thermoCorePositive.lightColor;
            recoil = 4f;
            shootSound = NHSounds.shootThermo4;
            coolant = new ConsumeCoolant(0.25f);
        }};

        ancientArtillery = new CaptureableTurret("ancient-artillery") {
            {
                size = 8;
                destructible = false;

                health = 45000;
                armor = 120;

                lightColor = NHColor.ancientLightMid;
                clipSize = 8 * 24;

                outlineColor = Pal.darkOutline;
                requirements(Category.turret, BuildVisibility.shown, with(
                        NHItems.ancimembrane, 1200,
                        NHItems.seniorProcessor, 300
                ));

                warmupMaintainTime = 90f;
                shootWarmupSpeed /= 5f;
                minWarmup = 0.9f;
                shootCone = 15f;
                rotateSpeed = 0.325f;
                canOverdrive = false;
                ammo(NHItems.fusionEnergy, TurretBullets.ancientArtillery_fusionEnergy);
                ammoTypes.get(NHItems.fusionEnergy).shootPattern = new ShootPattern();

                ammoPerShot = 12;
                maxAmmo = 180;

                range = 1200;
                trackingRange = range * 1.2f;
                reload = 120;

                unitSort = NHUnitSorts.slowest;

                shake = 7;
                recoil = 3;
                shootY = -13.5f;
                shootSound = NHSounds.shootFlak1;

                consumePowerCond(5, TurretBuild::isActive);

                enableDrawStatus = false;

                drawer = new DrawTurret("ancient-artillery") {{
                    parts.addAll(
                            new RegionPart("-additional") {{
                                drawRegion = false;
                                heatColor = Color.red;
                                heatProgress = PartProgress.warmup;
                                heatLightOpacity = 0.55f;
                            }},
                            new FlipRegionPart("-armor") {{
                                outline = mirror = true;
                                layerOffset = 0.2f;
                                x = 100 / 4f;
                                moveY = 16f;
                                moveX = 8f;
                                moveRot = -45;
                                moves.add(new PartMove(PartProgress.recoil, 0, -6, 0));
                            }},
                            new FlipRegionPart("-back") {{
                                outline = mirror = true;
                                layerOffset = 0.3f;
                                x = 116 / 4f;
                                y = -98 / 4f;
                                moveY = -2f;
                                moveX = 5f;

                                moves.add(new PartMove(PartProgress.recoil, 0, -4, 0));
                            }},
                            new FlipRegionPart("-cover") {{
                                outline = true;
                                layerOffset = 0.3f;
                                turretHeatLayer = Layer.turretHeat + layerOffset;
                                heatColor = Color.red;
                                heatProgress = PartProgress.warmup;
                                heatLightOpacity = 0.55f;
                            }},
                            new FlipRegionPart("-barrel") {{
                                outline = mirror = true;
                                layerOffset = 0.2f;
                                x = 2f;

                                turretHeatLayer = Layer.turretHeat + layerOffset;
                                heatColor = Color.red;
                                heatProgress = PartProgress.warmup;
                                heatLightOpacity = 0.55f;

                                moves.add(new PartMove(PartProgress.recoil, -1.75f, -8, -2.12f));
                                moveY = 6f;
                                moveX = 7.75f;
                                moveRot = 3.6f;
                            }},
                            new FlipRegionPart("-tail") {{
                                outline = mirror = true;
                                layerOffset = 0.2f;
                                x = 10f;
                                y = -27.5f;
                                moveY = -4f;
                                moveX = 2f;
                            }},
                            new DrawArrowSequence() {{
                                x = 0;
                                y = 2f;
                                arrows = 9;
                                color = NHColor.ancientLightMid;
                                colorTo = Color.red;
                                colorToFinScl = 0.12f;
                            }},
                            new HaloPart() {{
                                y = -52f;
                                layer = Layer.bullet;
                                color = NHColor.ancient;
                                colorTo = NHColor.ancientLightMid;
                                hollow = true;
                                tri = false;

                                shapes = 1;

                                sides = 16;
                                stroke = -1f;
                                strokeTo = 3.4f;
                                radius = 8f;
                                radiusTo = 14.5f;

                                haloRadius = 0;

                                haloRotateSpeed = 2f;
                            }},
                            new HaloPart() {{
                                y = -52f;
                                layer = Layer.bullet;
                                color = NHColor.ancient;
                                colorTo = NHColor.ancientLightMid;
                                tri = true;
                                shapes = 2;
                                radius = -1;
                                radiusTo = 4.2f;
                                triLength = 6;
                                triLengthTo = 18;

                                haloRadius = 14;
                                haloRadiusTo = 25;
                                haloRotateSpeed = 1.5f;
                            }},
                            new HaloPart() {{
                                y = -52f;
                                layer = Layer.bullet;
                                color = NHColor.ancient;
                                colorTo = NHColor.ancientLightMid;
                                tri = true;
                                shapes = 2;
                                radius = -1;
                                radiusTo = 4.2f;
                                triLength = 0;
                                triLengthTo = 4;

                                haloRadius = 14;
                                haloRadiusTo = 25;
                                shapeRotation = 180;
                                haloRotateSpeed = 1.5f;
                            }},

                            new HaloPart() {{
                                y = -52f;
                                layer = Layer.bullet;
                                color = NHColor.ancient;
                                colorTo = NHColor.ancientLightMid;
                                tri = true;
                                shapes = 2;
                                radius = -1;
                                radiusTo = 5f;
                                triLength = 10;
                                triLengthTo = 24;

                                haloRadius = 15;
                                haloRadiusTo = 28;
                                haloRotateSpeed = -1f;
                            }},
                            new HaloPart() {{
                                y = -52f;
                                layer = Layer.bullet;
                                color = NHColor.ancient;
                                colorTo = NHColor.ancientLightMid;
                                tri = true;
                                shapes = 2;
                                radius = -1;
                                radiusTo = 5f;
                                triLength = 0;
                                triLengthTo = 6;

                                haloRadius = 15;
                                haloRadiusTo = 28;
                                shapeRotation = 180;
                                haloRotateSpeed = -1f;
                            }}
                    );
                }};
            }

            @Override
            public void loadIcon() {
                super.loadIcon();
                uiIcon = Core.atlas.find(name + "-icon", name);
            }
        };

        endOfEra = new ItemTurret("end-of-era") {{
            recoil = 5f;
            armor = 15;

            shootCone = 15f;
            squareSprite = false;

            unitSort = UnitSorts.strongest;

            warmupMaintainTime = 50f;
            coolant = consume(new ConsumeLiquid(NHLiquids.antiMatter, 20f / 60f));
            coolantMultiplier = 2.5f;

            moveWhileCharging = false;
            canOverdrive = false;

            shootWarmupSpeed = 0.035f;

            drawer = new DrawTurret() {{
                parts.add(new RegionPart("-charger") {{
                    under = mirror = true;
                    layerOffset = -0.002f;
                    moveX = 14f;
                    moveY = -9f;
                    moveRot = -45f;
                    y = -4f;
                    x = 16f;

                    progress = PartProgress.warmup;
                }}, new RegionPart() {{
                    drawRegion = false;
                    mirror = true;
                    heatColor = Color.clear;
                    progress = PartProgress.recoil.min(PartProgress.warmup);
                    moveY = -10f;
                    children.add(new RegionPart("-wing") {{
                        under = mirror = true;
                        moveRot = 12.5f;
                        moveY = 14f;
                        moveX = 4f;
                        heatColor = NHColor.darkEnrColor;
                        progress = PartProgress.warmup;
                    }});
                }}, new RegionPart("-shooter") {{
                    outline = true;
                    layerOffset = 0.001f;
                    moveY = -12f;
                    heatColor = NHColor.darkEnrColor;
                    progress = PartProgress.warmup.blend(PartProgress.recoil, 0.5f);
                }});
            }};

            shoot = new ShootPattern() {{
                firstShotDelay = FxPresets.darkEnergyChargeBegin.lifetime;
            }};

            outlineColor = Pal.darkOutline;

            chargeSound = NHSounds.railGunCharge;

            requirements(Category.turret, BuildVisibility.shown, with(NHItems.nodexPlate, 1500));
            ammo(
                    NHItems.darkEnergy, TurretBullets.endOfEra_darkEnergy,
                    NHItems.nodexPlate, new BulletType() {{
                        hittable = false;
                        hitColor = lightColor = trailColor = NHColor.darkEnrFront;
                        ammoMultiplier = 1f;
                        spawnUnit = AirRaidBullets.endOfEra_airRaidMissile;
                        chargeEffect = FxBuilder.railShoot(NHColor.darkEnrColor, 800f, 18, FxPresets.darkEnergyChargeBegin.lifetime, 25);
                        shootEffect = FxBuilder.instShoot(NHColor.darkEnrColor, NHColor.darkEnrFront);
                        smokeEffect = new Effect(180f, 300f, b -> {
                            float intensity = 2f;

                            Rand rand = Fx.rand;

                            color(b.color, 0.7f);
                            for (int i = 0; i < 4; i++) {
                                rand.setSeed(b.id * 2 + i);
                                float lenScl = rand.random(0.5f, 1f);
                                int fi = i;
                                b.scaled(b.lifetime * lenScl, e -> {
                                    randLenVectors(e.id + fi - 1, e.fin(Interp.pow4Out), (int) (2 * intensity), 35f * intensity,
                                            e.rotation, 20, (x, y, in, out) -> {
                                                float fout = e.fout(Interp.pow5Out) * rand.random(0.5f, 1f);
                                                float rad = fout * ((2f + intensity) * 1.75f);

                                                Fill.circle(e.x + x, e.y + y, rad);
                                                Drawf.light(e.x + x, e.y + y, rad * 2.5f, b.color, 0.5f);
                                            });
                                });
                            }
                        });
                    }}
            );
            ammoTypes.get(NHItems.nodexPlate).shootPattern = new ShootBarrel() {{
                barrels = new float[]{
                        22, -12, 25,
                        -22, -12, -25,
                        0, -22, 0
                };
                firstShotDelay = FxPresets.darkEnergyChargeBegin.lifetime;
                shots = 3;
                shotDelay = 12f;
            }};

            shootCone = 12f;
            rotateSpeed = 0.75f;
            ammoPerShot = 4;
            maxAmmo = 20;
            size = 8;
            health = 28000;
            armor = 15f;
            hasItems = true;
            heatColor = NHColor.darkEnrColor;
            consumePower(30f);
            reload = 420f;
            range = 800f;
            trackingRange = range * 1.4f;
            inaccuracy = 0f;
            shootSound = Sounds.shootMeltdown;
        }};

        eternity = new ItemTurret("eternity") {{
            armor = 30;
            size = 16;
            outlineRadius = 7;
            range = 1200;
            heatColor = NHColor.darkEnrColor;
            unitSort = NHUnitSorts.regionalHPMaximum_All;

            coolant = consume(new ConsumeLiquid(NHLiquids.antiMatter, 1));
            liquidCapacity = 120;
            coolantMultiplier = 2.5f;

            buildCostMultiplier *= 2;
            canOverdrive = false;
            drawer = new DrawTurret() {{
                parts.add(
                        new RegionPart("-side") {{
                            under = mirror = true;
                            layerOffset = -0.1f;
                            moveX = 6f;
                            progress = PartProgress.smoothReload.inv().curve(Interp.pow3Out);
                        }},
                        new RegionPart("-side-down") {{
                            mirror = true;
                            layerOffset = -0.5f;
                            moveX = 10f;
                            moveY = 45f;
                            y = 10f;
                            progress = PartProgress.smoothReload.inv().curve(Interp.pow3Out);
                        }},
                        new RegionPart("-side-down") {{
                            mirror = true;
                            layerOffset = -0.35f;
                            moveX = -9f;
                            moveY = 7f;
                            y = -2f;
                            x = 8;
                            progress = PartProgress.smoothReload.inv().curve(Interp.pow3Out);
                        }},
                        new RegionPart("-side-down") {{
                            under = mirror = true;
                            layerOffset = -0.2f;
                            moveY = -33f;
                            y = -33f;
                            x = 14;
                            progress = PartProgress.smoothReload.inv().curve(Interp.pow3Out);
                        }}
                );

                parts.add(new ArcCharge() {{
                    progress = PartProgress.smoothReload.inv().curve(Interp.pow5Out);
                    color = NHColor.darkEnrColor;
                    chargeY = t -> -35f;
                    shootY = t -> 90 * curve.apply(1 - t.smoothReload);
                }});
            }};
            buildType = () -> new ItemTurretBuild() {

                private static final float ORB_LIFE = 48f;      // ticks
                private static final float CURVE_LIFE = 96f;    // ticks
                private static final float SPAWN_MIN = 0.01f;
                private static final float SPAWN_MAX = 0.24f;
                private static final float CURVE_SHRINK = 2.4f;
                private static final float BACK_OFFSET = 35f;

                private final float orbMaxDist = size * tilesize * 0.95f;
                private final Vec2 orbStart = new Vec2();
                private final Vec2 orbEnd = new Vec2();
                private final CurveFxData[] curveData = new CurveFxData[32];
                private final Vec2[] lightningData = new Vec2[16];
                private int curveIndex, lightningIndex;

                {
                    for (int i = 0; i < curveData.length; i++) curveData[i] = new CurveFxData();
                    for (int i = 0; i < lightningData.length; i++) lightningData[i] = new Vec2();
                }

                private boolean orbActive() {
                    boolean powered = power != null && power.status > 0.0001f;
                    return powered && hasAmmo();
                }

                private final Effect curveFx = new Effect(CURVE_LIFE, e -> {
                    if (!(e.data instanceof CurveFxData data)) return;

                    float lf = Mathf.clamp(e.fin());
                    float shrink = Mathf.pow(0.08f, lf * CURVE_SHRINK);
                    float orbFin = Mathf.clamp(lf * (CURVE_LIFE / ORB_LIFE));

                    Vec2 start = Tmp.v1.set(data.s);
                    Vec2 end = Tmp.v2.set(
                            Mathf.lerp(data.s.x, data.e.x, orbFin),
                            Mathf.lerp(data.s.y, data.e.y, orbFin)
                    );

                    Vec2 off = Tmp.v3.set(data.ctrlSeed).scl(shrink);
                    float maxOff = start.dst(end) * 1.8f;
                    if (off.len() > maxOff) off.setLength(maxOff);

                    Vec2 ctrl = Tmp.v4.set(start).lerp(end, 0.5f).add(off);

                    float orbSize = data.orbSize * (1f - orbFin * 0.4f);
                    Draw.z(Layer.effect - 0.01f);
                    Draw.color(data.color, 0.45f);
                    Fill.circle(end.x, end.y, orbSize * 2.2f);
                    Draw.color(data.color);
                    Fill.circle(end.x, end.y, orbSize);
                    Draw.color(Color.white, 0.7f * (1f - orbFin));
                    Fill.circle(end.x, end.y, orbSize * 0.55f);

                    Draw.z(Layer.effect + 0.01f);
                    Draw.color(data.color, Mathf.lerp(1f, 0.18f, lf));
                    Lines.stroke(2f * (1f - lf * 0.5f));
                    Lines.curve(start.x, start.y, ctrl.x, ctrl.y, ctrl.x, ctrl.y, end.x, end.y, 20);
                });

                private class CurveFxData {
                    final Vec2 s = new Vec2();
                    final Vec2 e = new Vec2();
                    final Vec2 ctrlSeed = new Vec2();
                    Color color;
                    float orbSize;

                    void set(Vec2 start, Vec2 end, Color color) {
                        this.s.set(start);
                        this.e.set(end);
                        this.color = color;
                        this.orbSize = 2.5f + Mathf.random() * 2f;

                        float dist = s.dst(e);
                        float amp = Math.max(5f, dist * 0.25f + Mathf.random() * 10f) * 8f;
                        float ang = Mathf.random(360f);
                        float mag = Mathf.random(5f, amp);
                        this.ctrlSeed.set(Angles.trnsx(ang, mag), Angles.trnsy(ang, mag));
                    }
                }

                @Override
                public void update() {
                    super.update();
                    if (Vars.state.isPaused()) return;
                    if (!orbActive()) return;

                    updateAnchors();

                    float fin = Mathf.clamp(reloadCounter / reload, 0f, 1f);
                    float chance = Mathf.lerp(SPAWN_MIN, SPAWN_MAX, fin);

                    if (Mathf.chanceDelta(chance)) {
                        CurveFxData data = curveData[curveIndex++ % curveData.length];
                        data.set(orbStart, orbEnd, heatColor);
                        curveFx.at(x, y, 0f, heatColor, data);
                    }

                    updateRingLightning(fin);
                }

                private void updateAnchors() {
                    float up = Mathf.mod(rotation, 360f);

                    orbStart.set(
                            x + Angles.trnsx(up + 180f, BACK_OFFSET),
                            y + Angles.trnsy(up + 180f, BACK_OFFSET)
                    );

                    float fin = Mathf.clamp(reloadCounter / reload, 0f, 1f);
                    float dist = orbMaxDist * fin;

                    orbEnd.set(
                            orbStart.x + Angles.trnsx(up, dist),
                            orbStart.y + Angles.trnsy(up, dist)
                    );
                }

                @Override
                public void draw() {
                    super.draw();
                    if (!orbActive()) return;

                    float fin = Mathf.clamp(reloadCounter / reload, 0f, 1f);
                    if (fin <= 0.01f) return;

                    drawAnchorOrb(orbStart, fin);
                    drawAnchorOrb(orbEnd, fin);
                }

                private void drawAnchorOrb(Vec2 p, float fin) {
                    Draw.z(Layer.effect);
                    float glow = 8f * fin + Mathf.absin(Time.time, 2f, 2f * fin);
                    float core = 4f * fin;

                    Draw.color(heatColor, 0.3f);
                    Fill.circle(p.x, p.y, glow);

                    Draw.color(heatColor);
                    Fill.circle(p.x, p.y, core);

                    Draw.color(Color.white, 0.6f);
                    Fill.circle(p.x, p.y, core * 0.6f);
                }

                private void updateRingLightning(float fin) {
                    float innerR = size * tilesize * 0.74f * Interp.circleOut.apply(fin);
                    float outerR = size * tilesize * 0.96f * Interp.circleOut.apply(fin);

                    if (Mathf.chanceDelta(0.12f * fin)) {
                        Vec2 v = Tmp.v1.trns(Mathf.random(360f), innerR).add(x, y);
                        Vec2 data = lightningData[lightningIndex++ % lightningData.length];
                        data.set(v);
                        FxPresets.chainLightningFade.at(orbEnd.x, orbEnd.y, 12f, heatColor, data);
                    }
                    if (Mathf.chanceDelta(0.08f * fin)) {
                        Vec2 v = Tmp.v1.trns(Mathf.random(360f), outerR).add(x, y);
                        Vec2 data = lightningData[lightningIndex++ % lightningData.length];
                        data.set(v);
                        FxPresets.chainLightningFade.at(orbEnd.x, orbEnd.y, 18f, heatColor, data);
                    }
                }

                @Override
                public void onRemoved() {
                    super.onRemoved();
                }
            };
            shoot = new ShootPattern();
            inaccuracy = 0;

            ammoPerShot = 40;
            coolantMultiplier = 0.8f;
            rotateSpeed = 0.25f;

            float chargeCircleFrontRad = 12f;

            shootEffect = new Effect(120f, 2000f, e -> {
                float scl = 1f;
                if (e.data instanceof Float) scl *= (float) e.data;
                Draw.color(heatColor, Color.white, e.fout() * 0.25f);

                float rand = Mathf.randomSeed(e.id, 60f);
                float extend = Mathf.curve(e.fin(Interp.pow10Out), 0.075f, 1f) * scl;
                float rot = e.fout(Interp.pow10In);

                for (int i : Mathf.signs) {
                    DrawFunc.tri(e.x, e.y, chargeCircleFrontRad * 1.2f * e.foutpowdown() * scl, 200 + 500 * extend,
                            e.rotation + (90 + rand) * rot + 90 * i - 45);
                }

                for (int i : Mathf.signs) {
                    DrawFunc.tri(e.x, e.y, chargeCircleFrontRad * 1.2f * e.foutpowdown() * scl, 200 + 500 * extend,
                            e.rotation + (90 + rand) * rot + 90 * i + 45);
                }
            });

            smokeEffect = new Effect(50, e -> {
                Draw.color(heatColor);
                Lines.stroke(e.fout() * 5f);
                Lines.circle(e.x, e.y, e.fin() * 300);
                Lines.stroke(e.fout() * 3f);
                Lines.circle(e.x, e.y, e.fin() * 180);
                Lines.stroke(e.fout() * 3.2f);
                Angles.randLenVectors(e.id, 30, 18 + 80 * e.fin(), (x, y) -> {
                    lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 14 + 5);
                });
                Draw.color(Color.white);
                Drawf.light(e.x, e.y, e.fout() * 120, heatColor, 0.7f);
            });

            recoil = 18f;
            shake = 80f;
            shootSound = Sounds.shootCorvus;
            health = 800000;
            shootCone = 5f;
            maxAmmo = 80;
            consumePowerCond(800f, TurretBuild::isActive);
            reload = 1800f;

            ammo(NHItems.darkEnergy, TurretBullets.eternity_darkEnergy);

            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.hadronicomp, 2500,
                    NHItems.hyperProcessor, 2500,
                    NHItems.darkEnergy, 2000
            ));
        }};

    }
}
