package newhorizon.content.blocks;


import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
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
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.ShrapnelBulletType;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.part.HaloPart;
import mindustry.entities.part.RegionPart;
import mindustry.entities.pattern.*;
import mindustry.game.Team;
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
import newhorizon.expand.block.drawer.ArcCharge;
import newhorizon.expand.block.drawer.DrawArrowSequence;
import newhorizon.expand.block.drawer.FlipRegionPart;
import newhorizon.expand.block.turrets.*;
import newhorizon.expand.bullets.behavior.basic.ArtilleryBehavior;
import newhorizon.expand.bullets.behavior.basic.ArtilleryTrailBehavior;
import newhorizon.expand.bullets.behavior.basic.IntervalPierceBehavior;
import newhorizon.expand.bullets.behavior.basic.LinearBrakeBehavior;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.behavior.laser.LaserLightningBehavior;
import newhorizon.expand.bullets.behavior.point.LightningBehavior;
import newhorizon.expand.bullets.behavior.point.PosLightningBehavior;
import newhorizon.expand.bullets.behavior.point.UpgradePointLaserBehavior;
import newhorizon.expand.bullets.config.*;
import newhorizon.expand.bullets.drawer.AdaptLaserDrawer;
import newhorizon.expand.bullets.drawer.DamageFieldDrawer;
import newhorizon.expand.bullets.drawer.SpinBladeDrawer;
import newhorizon.expand.bullets.drawer.UpgradePointLaserDrawer;
import newhorizon.expand.bullets.trail.EffectTrailType;
import newhorizon.expand.bullets.trail.TracerTrailType;
import newhorizon.expand.bullets.trail.VanillaTrailType;
import newhorizon.expand.bullets.type.DelayedPointBulletType;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.expand.bullets.type.NHLaserBulletType;
import newhorizon.expand.bullets.type.NHPointBulletType;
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
import static newhorizon.content.bullets.TurretBullets.bloodStarHeat;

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
                        new HomingConfig(5f, 0.2f, 80f),
                        new TrailBehavior() {{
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
            fireRotateFract = 0f;

            smokeEffect = Fx.shootBigSmoke2;
            shootSound = NHSounds.laser5;
            outlineColor = Pal.darkOutline;
            heatColor = Pal.turretHeat.cpy().lerp(Pal.redderDust, 0.5f).mul(1.1f);

            ammo(Items.silicon, new NHLaserBulletType() {{
                behavior(
                        new DamageConfig(60f) {{
                            shieldDamageMultiplier = 150f / 60f;
                        }},
                        new LifetimeConfig(30f),
                        new PierceConfig(true, 3) {{
                            removeAfterPierce = false;
                        }},
                        new LaserLightningBehavior(true)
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
                                new DamageConfig(45f) {{
                                    shieldDamageMultiplier = (float) 20 / 45;
                                }},
                                new MotionConfig(5f, 40f),
                                new ShootConfig(0f, 4f),
                                new DrawConfig(8f, 25f) {{
                                    backColor = Items.titanium.color.cpy().lerp(Color.white, 0.1f);
                                    frontColor = backColor.cpy().lerp(Color.white, 0.35f);
                                    hitColor = lightColor = trailColor = Items.titanium.color.cpy().lerp(Color.white, 0.1f);
                                }},
                                new TrailBehavior() {{
                                    VanillaTrailType trail = vanilla();
                                    trail.length = 5;
                                    trail.color = Items.titanium.color.cpy().lerp(Color.white, 0.1f);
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
                                new DamageConfig(45f) {{
                                    shieldDamageMultiplier = (float) 15 / 45;
                                }},
                                new MotionConfig(5f, 15f),
                                new ShootConfig(0f, 4f),
                                new DrawConfig(8f, 25f) {{
                                    frontColor = NHColor.presstaniumBulletFront;
                                    backColor = NHColor.presstaniumBulletBack;
                                    hitColor = lightColor = trailColor = NHColor.presstaniumBulletBack;
                                }},
                                new FragHitBehavior() {{
                                    fragBullets = 4;
                                    fragRandomSpread = 18f;
                                    fragBullet = new NHBasicBulletType() {{
                                        behavior(
                                                new DamageConfig(20f) {{
                                                    buildingDamageMultiplier = 0.01f;
                                                    knockback = 0.75f;
                                                }},
                                                new MotionConfig(6.5f, 20f) {{
                                                    keepVelocity = false;
                                                }},
                                                new DrawConfig(3f, 6f) {{
                                                    shrinkY = 0f;
                                                    frontColor = NHColor.presstaniumBulletFront;
                                                    backColor = NHColor.presstaniumBulletBack;
                                                    hitColor = lightColor = trailColor = NHColor.presstaniumBulletBack;
                                                }},
                                                new TrailBehavior() {{
                                                    VanillaTrailType trail = vanilla();
                                                    trail.length = 3;
                                                    trail.width = 1.2f;
                                                    trail.color = NHColor.presstaniumBulletBack;
                                                }}
                                        );
                                        despawnEffect = FxBuilder.square(NHColor.presstaniumBulletBack, 12f, 3, 12f, 3);
                                        hitEffect = FxBuilder.hitSpark(NHColor.presstaniumBulletBack, 32f, 4, 7, 1, 4);
                                    }};
                                }},
                                new TrailBehavior() {{
                                    VanillaTrailType trail = vanilla();
                                    trail.length = 5;
                                    trail.color = NHColor.presstaniumBulletBack;
                                }}
                        );
                        hitEffect = Fx.none;
                        shootEffect = FxBuilder.square(NHColor.presstaniumBulletBack, 20f, 3, 20f, 2f);
                        despawnEffect = new MultiEffect(
                                FxBuilder.square(NHColor.presstaniumBulletBack, 20f, 3, 12f, 2f),
                                FxBuilder.shootLine(NHColor.presstaniumBulletBack, 48f, 1, 5, 20f, 12f)
                        );
                        shoot = new ShootPattern() {{
                            shots = 4;
                            shotDelay = 4f;
                        }};
                    }},
                    NHItems.zeta, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig(100f) {{
                                    shieldDamageMultiplier = (float) 80 / 100;
                                }},
                                new SplashConfig(100f, 32f),
                                new MotionConfig(5f, 40f),
                                new ShootConfig(0f, 4f),
                                new StatusConfig(StatusEffects.shocked, 60f),
                                new DrawConfig(8f, 25f) {{
                                    backColor = NHColor.zetaBulletBack;
                                    frontColor = NHColor.zetaBulletFront;
                                    hitColor = lightColor = lightningColor = trailColor = NHColor.zetaBulletFront;
                                }},
                                new TrailBehavior() {{
                                    VanillaTrailType trail = vanilla();
                                    trail.length = 5;
                                    trail.color = NHColor.zetaBulletFront;
                                }},
                                new FragHitBehavior() {{
                                    fragBullets = 4;
                                    fragBullet = new NHBasicBulletType() {{
                                        behavior(
                                                new DamageConfig(20f) {{
                                                    buildingDamageMultiplier = 0.01f;
                                                    knockback = 0.75f;
                                                }},
                                        new MotionConfig(6.5f, 10f) {{
                                            keepVelocity = false;
                                        }},
                                                new HomingConfig(5f, 0.02f, 120f),
                                                new StatusConfig(StatusEffects.shocked, 30f),
                                                new DrawConfig(4f, 9f) {{
                                                    shrinkY = 0f;
                                                    backColor = NHColor.zetaBulletBack;
                                                    frontColor = NHColor.zetaBulletFront;
                                                    hitColor = lightColor = NHColor.zetaBulletFront;
                                                    trailColor = NHColor.zetaBulletBack;
                                                }},
                                                new TrailBehavior() {{
                                                    TracerTrailType tracer = tracer();
                                                    tracer.randRange = 3f;
                                                    tracer.updateSpacing = 0.2f;
                                                    tracer.width = 1.15f;
                                                    tracer.length = 10;
                                                    tracer.color = NHColor.zetaBulletBack;
                                                    tracer.effect = FxPresets.trailToGray;
                                                    tracer.chance = 0.1f;
                                                    tracer.param = 1f;
                                                }}
                                        );
                                        despawnEffect = FxBuilder.square(NHColor.zetaBulletBack, 18f, 3, 12f, 3);
                                        hitEffect = FxBuilder.hitSpark(NHColor.zetaBulletBack, 45f, 8, 15, 1, 4);
                                    }};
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
            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.multipleSteel, 90,
                    NHItems.juniorProcessor, 60,
                    NHItems.presstanium, 120,
                    NHItems.zeta, 120,
                    Items.graphite, 80
            ));

            size = 3;
            health = 1080;
            range = 280f;
            reload = 6f;
            shootLength = 5f;
            bulletDamage = 150f;

            hasPower = true;
            color = lightColor = NHColor.lightSkyBack;
            beamEffect = Fx.chainLightning;
            hitEffect = FxPresets.square45_4_45;
            shootEffect = FxBuilder.shootLineSmall(color);
            shootSound = NHSounds.shootGauss2;

            coolant = consumeCoolant(0.1f);
            consumePowerCond(8f, (PointDefenseBuild b) -> b.target != null);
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

            reload = 60f;
            rotateSpeed = 3f;
            coolantMultiplier = 2f;
            inaccuracy = 3f;
            maxAmmo = 40;

            squareSprite = false;
            shootSound = NHSounds.shootCoil1;
            outlineColor = Pal.darkOutline;

            ammo(NHItems.zeta, new NHBasicBulletType() {{
                behavior(
                        new DamageConfig(60f) {{
                            hitShake = 2f;
                            despawnShake = 2f;
                        }},
                        new MotionConfig(2.85f, 55f),
                        new DrawConfig(6f, 18f) {{
                            backColor = NHColor.ancient;
                            frontColor = NHColor.ancientLight;
                        }},
                        new StatusConfig(NHStatusEffects.emp2, 120f),
                        new HomingConfig(2f, 0.035f, 120f),
                        new CollideConfig() {{
                            despawnHit = true;
                        }},
                        new AccelBehavior(0.35f, 7f, 0f, 0.775f, NHInterp.inOut)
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

                    FragHitBehavior frag = new FragHitBehavior();
                    frag.fragBullet = fragBullet;
                    frag.fragBullets = fragBullets;
                    frag.fragSpread = 0f;
                    frag.fragRandomSpread = 0f;
                    frag.fragOffsetMin = frag.fragOffsetMax = 0f;
                    frag.fragVelocityMin = frag.fragVelocityMax = 1f;
                    frag.fragLifeMin = frag.fragLifeMax = 1f;
                    behavior(frag);
                }
            });

            maxAmmo = 40;

            shoot = new ShootMulti(new ShootPattern(), new ShootPattern() {{
                shots = 2;
                shotDelay = 4f;
            }}, new ShootBarrel() {{
                shots = 4;
                shotDelay = 4f;
                firstShotDelay = 8f;
                barrels = new float[]{5.35f, -14f, -45f, -5.35f, -14f, 45f};
            }});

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

            coolant = consume(new ConsumeLiquid(NHLiquids.quantumLiquid, 10f / 60f));
        }};

        argmot = new SpeedupTurret("argmot") {{
            requirements(Category.turret, with(NHItems.juniorProcessor, 80, NHItems.presstanium, 120, Items.tungsten, 80));

            size = 3;
            health = 960;
            range = 200;
            reload = 60f;
            shootCone = 24f;
            rotateSpeed = 3f;
            warmupMaintainTime = 120f;
            maxSpeedupScl = 4f;
            speedupPerShoot = 0.2f;
            overheatTime = 600f;
            overheatCoolAmount = 2f;

            hasLiquids = true;
            shootSound = NHSounds.shootCoil1;

            shootType = new NHPointBulletType() {{
                behavior(
                        new DamageConfig(150f) {{
                            shieldDamageMultiplier = 0.2f;
                        }},
                        new RangeConfig() {{
                            maxRange = 250f;
                            rangeOverride = 250f;
                        }},
                        new PosLightningBehavior()
                );
                hitColor = NHColor.lightSkyBack;
                hitEffect = FxPresets.hitSpark;
                despawnEffect = Fx.none;
                shootEffect = Fx.none;
                smokeEffect = Fx.shootBigSmoke2;
                lightningColor = NHColor.lightSkyBack;
            }};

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

            coolant = new ConsumeCoolant(0.15f) {{
                booster = false;
                optional = false;
            }};

            consumePowerCond(5f, TurretBuild::isActive);
        }};

        gravity = new MultTractorBeamTurret("gravity") {{
            requirements(Category.turret, ItemStack.with(NHItems.juniorProcessor, 15, Items.tungsten, 80, NHItems.presstanium, 45));

            size = 3;
            health = 1020;
            range = 300f;
            shootCone = 60f;
            rotateSpeed = 6f;
            maxAttract = 8;
            force = 40f;
            scaledForce = 8f;
            shootLength = size * tilesize / 2f - 3;
            damage = 0.15f;

            hasPower = true;

            consumePowerCond(6f, (MultTractorBeamBuild e) -> e.target != null);
        }};

        interferon = new PowerTurret("interferon") {{
            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.presstanium, 250,
                    NHItems.juniorProcessor, 120,
                    Items.carbide, 90,
                    NHItems.multipleSteel, 300
            ));

            size = 3;
            health = 1800;
            armor = 8;
            range = 160f;
            trackingRange = range * 1.4f;
            reload = 120f;
            recoil = 1f;
            inaccuracy = 1.25f;
            shootY -= 6f;
            warmupMaintainTime = 45f;
            minWarmup = 0.9f;
            shootWarmupSpeed /= 2f;
            cooldownTime = 65f;

            shootSound = Sounds.explosion;
            outlineColor = Pal.darkOutline;
            squareSprite = false;
            hasLiquids = true;
            shootType = new NHBasicBulletType() {{
                behavior(
                        new MotionConfig(1.5f, 110f) {{
                            keepVelocity = false;
                        }},
                        new DrawConfig(7f, 22f, NHBullets.MISSILE_LARGE) {{
                            backColor = NHColor.ancientLightMid;
                            frontColor = NHColor.ancientLight;
                        }},
                        new DamageConfig(45f) {{
                            hitShake = 1f;
                            despawnShake = 5f;
                        }},
                        new SplashConfig(45f, 50f),
                        new LightningConfig(1, 45f) {{
                            lightningColor = NHColor.ancientLightMid;
                            lightningLength = 8;
                            lightningLengthRand = 8;
                        }},
                        new SoundConfig() {{
                            hitSound = Sounds.beamPlasma;
                            despawnSound = Sounds.beamPlasma;
                        }},
                        new StatusConfig(NHStatusEffects.emp1, 120f),
                        new TrailConfig(16, 3f, NHColor.ancientLightMid),
                        new CollideConfig() {{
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

            shoot = new ShootSine() {{
                scl = 16f;
                mag = 8f;
            }};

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

            coolant = new ConsumeCoolant(0.15f);
            consumePowerCond(12f, TurretBuild::isActive);
        }};

        multipleLauncher = new ItemTurret("multiple-launcher") {{
            requirements(Category.turret, ItemStack.with(NHItems.presstanium, 45, NHItems.metalOxhydrigen, 45, NHItems.juniorProcessor, 30));

            size = 3;
            health = 1250;
            recoil = 3f;
            range = 280f;
            reload = 90f;
            maxAmmo = 160;
            ammoPerShot = 15;
            ammoEjectBack = 6f;
            inaccuracy = 9f;
            xRand = tilesize * size / 6.5f;
            coolantMultiplier = 0.85f;

            canOverdrive = false;
            smokeEffect = Fx.shootSmallFlame;
            shootEffect = Fx.shootBig2;
            //shootSound = Sounds.missile;

            ammo(
                    Items.titanium, TurretBullets.multipleLauncher_titanium,
                    Items.thorium, TurretBullets.multipleLauncher_thorium,
                    NHItems.zeta, TurretBullets.multipleLauncher_zeta,
                    Items.graphite, TurretBullets.multipleLauncher_graphite,
                    NHItems.presstanium, TurretBullets.multipleLauncher_presstanium
            );

            shoot = new ShootBarrel() {{
                barrels = new float[]{
                        -4, -2, 0,
                        0, -3, 0,
                        4, -2, 0
                };

                shotDelay = 2f;
                shots = 15;
            }};

            drawer = new DrawTurret() {{
                parts.add(new RegionPart("-shooter") {{
                    mirror = true;
                    progress = PartProgress.warmup.compress(0, 0.75f);
                    moveX = 0.75f;
                    moveY = -1.5f;
                }});
            }};

            coolant = consumeCoolant(0.2f);
        }};

        slavio = new ItemTurret("slavio") {{
            requirements(Category.turret, with(NHItems.juniorProcessor, 120, NHItems.presstanium, 150, Items.carbide, 150, NHItems.metalOxhydrigen, 80));

            size = 3;
            reload = 40f;
            shootY = 12f;
            rotateSpeed = 5f;
            shootCone = 15f;
            shootWarmupSpeed = 0.08f;
            minWarmup = 0.8f;
            scaledHealth = 300;
            range = 320f;
            trackingRange = range * 1.4f;
            coolantMultiplier = 2.5f;

            consumeAmmoOnce = true;
            shootSound = NHSounds.shootScatter1;
            unitSort = NHUnitSorts.noShield;

            ammo(
                    NHItems.zeta, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig(30f) {{
                                    shieldDamageMultiplier = 0.6f;
                                    despawnShake = 7f;
                                }},
                                new SplashConfig(160f, 16f),
                                new MotionConfig(5.2f, 80f),
                                new ShootConfig(0f, 3f),
                                new DrawConfig(5.6f, 9f, "mine-bullet") {{
                                    backSprite = "missile-large-back";
                                    shrinkY = 0.3f;
                                    backColor = Pal.bulletYellowBack;
                                    frontColor = NHItems.zeta.color;
                                }},
                                new TrailConfig(12, 2f, Pal.bulletYellowBack) {{
                                    trailChance = 0.44f;
                                    trailEffect = FxPresets.triSpark;
                                    trailRotation = true;
                                }},
                                new HomingConfig(0f, 0.05f, 40f)
                        );
                        hitColor = Pal.bulletYellowBack;
                        shootEffect = Fx.shootBig2;
                        smokeEffect = Fx.shootSmokeDisperse;
                        hitEffect = despawnEffect = FxPresets.hitSpark;
                    }},
                    NHItems.metalOxhydrigen, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig(10f) {{
                                    shieldDamageMultiplier = 0.5f;
                                    despawnShake = 7f;
                                }},
                                new SplashConfig(60f, 20f),
                                new MotionConfig(7f, 60f),
                                new ShootConfig(0f, 4f) {{
                                    reloadMultiplier = 1.35f;
                                }},
                                new DrawConfig(6f, 11f, "mine-bullet") {{
                                    backSprite = "missile-large-back";
                                    shrinkY = 0.3f;
                                    backColor = NHColor.lightSkyBack;
                                    frontColor = NHColor.lightSky;
                                }},
                                new TrailConfig(12, 2f, NHColor.lightSkyBack) {{
                                    trailChance = 0.44f;
                                    trailEffect = FxPresets.triSpark;
                                    trailRotation = true;
                                }},
                                new HomingConfig(20f, 0.05f, 100f)
                        );
                        hitColor = NHColor.lightSkyBack;
                        shootEffect = Fx.shootBig2;
                        smokeEffect = Fx.shootSmokeDisperse;
                        hitEffect = despawnEffect = FxPresets.hitSpark;
                    }},
                    Items.surgeAlloy, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig(10f) {{
                                    shieldDamageMultiplier = 0.8f;
                                    despawnShake = 7f;
                                }},
                                new SplashConfig(120f, 20f),
                                new StatusConfig() {{
                                    status = StatusEffects.shocked;
                                }},
                                new MotionConfig(8f, 60f),
                                new ShootConfig(0f, 2f) {{
                                    reloadMultiplier = 1.5f;
                                }},
                                new DrawConfig(6f, 11f, "mine-bullet") {{
                                    backSprite = "missile-large-back";
                                    shrinkY = 0.3f;
                                    backColor = Pal.surgeAmmoBack;
                                    frontColor = Pal.surgeAmmoBack;
                                }},
                                new LightningConfig(4, 25f) {{
                                    lightningLength = 6;
                                }},
                                new TrailConfig(12, 2f, Pal.surgeAmmoBack) {{
                                    trailChance = 0.44f;
                                    trailEffect = FxPresets.triSpark;
                                    trailRotation = true;
                                }},
                                new HomingConfig(20f, 0.05f, 100f)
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

            coolant = consumeCoolant(0.25f);

            limitRange(-5f);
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
            velocityRnd = 0.175f;
            range = 250f;
            coolantMultiplier = 2.5f;

            unitSort = NHUnitSorts.noShield;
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
                                new DamageConfig(60f) {{
                                    shieldDamageMultiplier = 0.5f;
                                    buildingDamageMultiplier = 1f;
                                }},
                                new DrawConfig(8f, 42f) {{
                                    backColor = NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f);
                                    frontColor = (NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f)).cpy().lerp(Color.white, 0.35f);
                                }},
                                new TrailConfig(9, 1.7f, NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f)),
                                new PierceConfig(3),
                                new ShootConfig(0f, 4f)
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
                                new DamageConfig(80f) {{
                                    shieldDamageMultiplier = 0.5f;
                                    buildingDamageMultiplier = 1f;
                                }},
                                new DrawConfig(8f, 42f) {{
                                    backColor = Items.tungsten.color;
                                    frontColor = (Items.tungsten.color).cpy().lerp(Color.white, 0.35f);
                                }},
                                new TrailConfig(9, 1.7f, Items.tungsten.color),
                                new PierceConfig(4),
                                new ShootConfig(0f, 6f) {{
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
                                new DamageConfig(120f) {{
                                    shieldDamageMultiplier = 0.7f;
                                    buildingDamageMultiplier = 1f;
                                }},
                                new DrawConfig(8f, 42f) {{
                                    backColor = NHColor.zetaBulletBack;
                                    frontColor = NHColor.zetaBulletFront;
                                }},
                                new TrailConfig(9, 1.7f, NHColor.zetaBulletBack),
                                new PierceConfig(6),
                                new ShootConfig(0f, 6f),
                                new StatusConfig(NHStatusEffects.emp2, 180f),
                                new FragHitBehavior() {{
                                    fragBullets = 4;
                                    fragBullet = new NHBasicBulletType() {{
                                        behavior(
                                                new DamageConfig(35f) {{
                                                    buildingDamageMultiplier = 0.01f;
                                                    knockback = 0.75f;
                                                }},
                                                new MotionConfig(6.5f, 10f) {{
                                                    keepVelocity = false;
                                                }},
                                                new HomingConfig(5f, 0.02f, 120f),
                                                new StatusConfig(StatusEffects.shocked, 30f),
                                                new DrawConfig(4f, 9f) {{
                                                    shrinkY = 0f;
                                                    backColor = NHColor.zetaBulletBack;
                                                    frontColor = NHColor.zetaBulletFront;
                                                    hitColor = lightColor = NHColor.zetaBulletFront;
                                                    trailColor = NHColor.zetaBulletBack;
                                                }},
                                                new TrailBehavior() {{
                                                    TracerTrailType tracer = tracer();
                                                    tracer.randRange = 3f;
                                                    tracer.updateSpacing = 0.2f;
                                                    tracer.width = 1.15f;
                                                    tracer.length = 10;
                                                    tracer.color = NHColor.zetaBulletBack;
                                                    tracer.effect = FxPresets.trailToGray;
                                                    tracer.chance = 0.1f;
                                                    tracer.param = 1f;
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
                                new DamageConfig(180f) {{
                                    shieldDamageMultiplier = 0.8f;
                                    buildingDamageMultiplier = 1f;
                                }},
                                new DrawConfig(8f, 42f) {{
                                    backColor = NHItems.fusionEnergy.color;
                                    frontColor = Color.white;
                                }},
                                new TrailConfig(9, 1.7f, NHItems.fusionEnergy.color),
                                new PierceConfig(3),
                                new ShootConfig(0f, 4f) {{
                                    reloadMultiplier = 0.75f;
                                }},
                                new RangeConfig() {{
                                    rangeChange = 40f;
                                }},
                                new SplashConfig(75f, 32f),
                                new StatusConfig(StatusEffects.melting, 180f)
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

            drawer = new DrawTurret() {{
                parts.add(new RegionPart("-shooter") {{
                    under = true;
                    outline = true;
                    moveY = -3f;
                    progress = PartProgress.recoil;
                }});
            }};

            coolant = consumeCoolant(0.2f);
        }};

        webber = new Webber("webber") {{
            requirements(Category.turret, ItemStack.with(
                    NHItems.multipleSteel, 50,
                    Items.plastanium, 85,
                    NHItems.seniorProcessor, 35,
                    NHItems.presstanium, 80
            ));

            size = 3;
            shootLength = 22f;
            scaledForce = 0;
            force = 45f;
            range = 280f;
            damage = 0.3f;
            scaledHealth = 160f;
            rotateSpeed = 10f;

            moveInterp = Interp.pow3In;
            status = NHStatusEffects.scrambler;
            laserColor = NHColor.thermoPst;
            hasPower = true;
            cal = d -> 4 * Interp.pow3Out.apply(d) - 3;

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
                                new DamageConfig(150f) {{
                                    shieldDamageMultiplier = 180f / 150f;
                                    buildingDamageMultiplier = 0.2f;
                                    hitShake = 1f;
                                }},
                                new SplashConfig(150f, 48f) {{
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
                                new DrawConfig(15f, 15f, "mine-bullet") {{
                                    shrinkX = shrinkY = 0.3f;
                                    shrinkInterp = Interp.slope;
                                    backColor = NHItems.metalOxhydrigen.color;
                                    frontColor = NHItems.metalOxhydrigen.color.cpy().lerp(Color.white, 0.3f);
                                }},
                                new TrailConfig(22, 2.25f, NHItems.metalOxhydrigen.color) {{
                                    trailParam = 1.2f;
                                    trailInterp = Interp.slope;
                                    trailEffect = Fx.artilleryTrail;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }},
                                new LightningConfig() {{
                                    lightningColor = NHItems.metalOxhydrigen.color;
                                }},
                                new ArtilleryTrailBehavior()
                        );
                        hitColor = NHItems.metalOxhydrigen.color;
                        hitEffect = FxPresets.hitSparkLarge;
                        despawnEffect = FxPresets.square45_6_45;
                        shootEffect = FxBuilder.shootCircle(32);
                        lightColor = NHItems.metalOxhydrigen.color;
                    }},
                    NHItems.carbide, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig(330f) {{
                                    shieldDamageMultiplier = 220f / 330f;
                                    buildingDamageMultiplier = 0.2f;
                                    hitShake = 1f;
                                }},
                                new SplashConfig(330f, 40f) {{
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
                                new DrawConfig(18f, 18f, "mine-bullet") {{
                                    shrinkX = shrinkY = 0.3f;
                                    shrinkInterp = Interp.slope;
                                    backColor = NHItems.carbide.color;
                                    frontColor = NHItems.carbide.color.cpy().lerp(Color.white, 0.1f);
                                }},
                                new TrailConfig(25, 2.5f, NHItems.carbide.color) {{
                                    trailParam = 1.2f;
                                    trailInterp = Interp.slope;
                                    trailEffect = Fx.artilleryTrail;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }},
                                new LightningConfig() {{
                                    lightningColor = NHItems.carbide.color;
                                }},
                                new ArtilleryTrailBehavior()
                        );
                        hitColor = NHItems.carbide.color;
                        hitEffect = FxPresets.hitSparkLarge;
                        despawnEffect = FxPresets.square45_6_45;
                        shootEffect = FxBuilder.shootCircle(32);
                        lightColor = NHItems.carbide.color;
                    }},
                    NHItems.fusionEnergy, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig(350f) {{
                                    shieldDamageMultiplier = 500f / 350f;
                                    buildingDamageMultiplier = 0.2f;
                                    hitShake = 1f;
                                }},
                                new SplashConfig(350f, 96f) {{
                                    scaledSplashDamage = true;
                                }},
                                new MotionConfig(6f, 120f) {{
                                    scaleLife = true;
                                }},
                                new ShootConfig(4f) {{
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
                                new DrawConfig(18f, 18f, "mine-bullet") {{
                                    shrinkX = shrinkY = 0.3f;
                                    shrinkInterp = Interp.slope;
                                    backColor = NHItems.fusionEnergy.color;
                                    frontColor = Color.white;
                                }},
                                new TrailConfig(25, 2.5f, NHItems.fusionEnergy.color) {{
                                    trailParam = 1.2f;
                                    trailInterp = Interp.slope;
                                    trailEffect = Fx.artilleryTrail;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }},
                                new LightningConfig() {{
                                    lightningColor = NHItems.fusionEnergy.color;
                                }},
                                new LinearBrakeBehavior(),
                                new ArtilleryTrailBehavior()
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
                                new DamageConfig(1000f) {{
                                    shieldDamageMultiplier = 900f / 1000f;
                                    buildingDamageMultiplier = 0.2f;
                                    hitShake = 1f;
                                }},
                                new SplashConfig(1000f, 80f) {{
                                    scaledSplashDamage = true;
                                }},
                                new MotionConfig(6f, 125f) {{
                                    scaleLife = true;
                                }},
                                new ShootConfig(4f) {{
                                    reloadMultiplier = 0.4f;
                                }},
                                new RangeConfig() {{
                                    rangeChange = 60f;
                                }},
                                new LightningConfig(3, 50f) {{
                                    lightningColor = NHItems.thermoCoreNegative.color;
                                    lightningLengthRand = 12;
                                    lightningLength = 4;
                                }},
                                new CollideConfig() {{
                                    collides = false;
                                    collidesAir = false;
                                    collidesTiles = false;
                                }},
                                new DrawConfig(22f, 22f, "mine-bullet") {{
                                    shrinkX = shrinkY = 0.3f;
                                    shrinkInterp = Interp.slope;
                                    backColor = NHItems.thermoCoreNegative.color;
                                    frontColor = Color.white;
                                }},
                                new TrailConfig(15, 2.5f, NHItems.thermoCoreNegative.color) {{
                                    trailParam = 1.2f;
                                    trailEffect = Fx.artilleryTrail;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }},
                                new LinearBrakeBehavior(),
                                new ArtilleryTrailBehavior()
                        );
                        hitColor = NHItems.thermoCoreNegative.color;
                        hitEffect = FxPresets.hitSparkHuge;
                        shootEffect = FxBuilder.shootCircle(32);
                        smokeEffect = Fx.shootSmokeDisperse;
                        TrailBehavior trail = new TrailBehavior();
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

            coolant = new ConsumeCoolant(0.6f);
        }};

        dendrite = new ItemTurret("dendrite") {{
            requirements(Category.turret, with(
                    NHItems.seniorProcessor, 200,
                    NHItems.ancimembrane, 200,
                    NHItems.zeta, 250,
                    NHItems.metalOxhydrigen, 150
            ));

            size = 4;
            health = 6000;
            armor = 15;
            range = 360f;
            trackingRange = range * 1.4f;
            reload = 60f;
            recoil = 6f;
            shake = 12f;
            rotateSpeed = 2.4f;
            shootCone = 35f;
            ammoPerShot = 6;
            maxAmmo = 30;
            cooldownTime = 65f;
            warmupMaintainTime = 45f;
            shootWarmupSpeed = 0.04f;
            minWarmup = 0.85f;
            coolantMultiplier = 2f;

            shootSound = NHSounds.shootFlak6;
            squareSprite = false;
            outlineColor = Pal.darkOutline;
            canOverdrive = false;
            unitSort = UnitSorts.weakest;

            ammo(
                    NHItems.ancimembrane, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig(580f) {{
                                    knockback = 3f;
                                    impact = true;
                                }},
                                new MotionConfig(4f, 92f),
                                new ShootConfig() {{
                                    reloadMultiplier = 0.5f;
                                }},
                                new StatusConfig(NHStatusEffects.entangled, 120f),
                                new LightningConfig() {{
                                    lightningColor = NHColor.ancient;
                                    lightning = 2;
                                    lightningLengthRand = 5;
                                    lightningLength = 3;
                                }},
                                new CollideConfig() {{
                                    absorbable = false;
                                }},
                                new LightConfig(12f) {{
                                    lightColor = NHColor.ancient;
                                }},
                                new DrawConfig(155f, 7f, "circle-bullet") {{
                                    shrinkX = 0.45f;
                                    shrinkY = -2.48f;
                                    shrinkInterp = Interp.reverse;
                                    backColor = NHColor.ancient;
                                    frontColor = NHColor.ancientLight;
                                }},
                                new TrailConfig(12, 2.2f, NHColor.ancient) {{
                                    trailParam = 1f;
                                    trailChance = 0.1f;
                                    trailEffect = FxPresets.trailToGray;
                                }},
                                new AccelBehavior(8.8f, -8.15f, 0.1f, 0.925f, Interp.pow2Out),
                                new IntervalPierceBehavior(10f, 0.9f)
                        );
                        TrailBehavior trail = new TrailBehavior();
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
                                new DamageConfig(280f) {{
                                    knockback = 2f;
                                    hitShake = 5f;
                                    despawnShake = 5f;
                                }},
                                new MotionConfig(2.85f, 92f),
                                new ShootConfig(0f, 6f) {{
                                    reloadMultiplier = 1.75f;
                                }},
                                new HomingConfig(20f, 0.05f, 120f),
                                new StatusConfig(NHStatusEffects.blackWall, 120f),
                                new PierceConfig(8) {{
                                    pierceBuilding = true;
                                }},
                                new CollideConfig() {{
                                    despawnHit = true;
                                }},
                                new LightningConfig() {{
                                    lightningColor = NHColor.ancient;
                                    lightning = 1;
                                    lightningLengthRand = 12;
                                    lightningLength = 4;
                                }},
                                new LightConfig(NHColor.ancient),
                                new SoundConfig() {{
                                    hitSound = Sounds.explosionDull;
                                    despawnSound = Sounds.explosionDull;
                                }},
                                new DrawConfig(10f, 35f) {{
                                    drawSize = 300f;
                                    shrinkX = shrinkY = 0;
                                    backColor = NHColor.ancient;
                                    frontColor = NHColor.ancientLight;
                                }},
                                new TrailConfig(15, 2f, NHColor.ancient) {{
                                    trailEffect = FxPresets.trailToGray;
                                }},
                                new AccelBehavior(6f, -4f, 0.1f, 0.85f)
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

            coolant = consume(new ConsumeLiquid(NHLiquids.quantumLiquid, 15f / 60f));
            consumePowerCond(12f, TurretBuild::isActive);
        }};

        electro = new ItemTurret("electro") {{
            requirements(Category.turret, with(
                    NHItems.juniorProcessor, 200,
                    Items.carbide, 150,
                    Items.surgeAlloy, 100,
                    NHItems.phaseFabric, 100
            ));

            size = 4;
            health = 3200;
            velocityRnd = 0.2f;
            reload = 120f;
            shootY = 10f;
            rotateSpeed = 2f;
            shootCone = 15f;
            minWarmup = 0.8f;
            shootWarmupSpeed = 0.08f;
            scaledHealth = 300;
            range = 350f;

            canOverdrive = false;
            consumeAmmoOnce = true;
            outlineColor = Pal.darkOutline;
            shootSound = NHSounds.shootThermo2;
            shootEffect = FxBuilder.square(NHColor.ancient, 55f, 12, 60, 6);

            ammo(
                    NHItems.juniorProcessor, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig(40f) {{
                                    hitShake = 1.2f;
                                    despawnShake = 1.2f;
                                }},
                                new MotionConfig(6f, 120f) {{
                                    scaleLife = true;
                                }},
                                new StatusConfig() {{
                                    status = NHStatusEffects.emp2;
                                }},
                                new HomingConfig(0.12f, 20f),
                                new TrailConfig() {{
                                    trailChance = 0.8f;
                                    trailEffect = FxPresets.triSpark1;
                                }},
                                new ArtilleryBehavior()
                        );
                        sprite = "shell";
                        hitEffect = Fx.none;
                        despawnEffect = Fx.none;
                        shootEffect = Fx.shootBig;
                        fragBullet = new NHBasicBulletType() {{
                            behavior(
                                    new DamageConfig(40f) {{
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
                                new DamageConfig(75f) {{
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
                                new HomingConfig(0.13f, 22f),
                                new TrailConfig() {{
                                    trailChance = 0.8f;
                                    trailEffect = FxPresets.triSpark2;
                                }},
                                new ArtilleryBehavior()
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
                                    new DamageConfig(75f) {{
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

            consumePower(1000 / 60f);

            limitRange(-5f);
        }};

        hive = new ItemTurret("hive") {{
            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.multipleSteel, 300,
                    NHItems.seniorProcessor, 60,
                    NHItems.juniorProcessor, 120,
                    NHItems.presstanium, 200,
                    Items.graphite, 150
            ));

            size = 4;
            health = 3200;
            armor = 10;
            reload = 150;
            range = 8 * 70;
            trackingRange = range * 1.4f;
            xRand = 6f;
            velocityRnd = 0.105f;
            shootY = 8;
            rotateSpeed = 3;
            cooldownTime = 60f;
            recoil = 1.25f;
            shake = 1.1f;
            warmupMaintainTime = 90f;
            shootWarmupSpeed /= 2f;
            ammoPerShot = 4;
            maxAmmo = 120;
            liquidCapacity = 120;
            coolantMultiplier = 2.4f;

            targetGround = false;
            outlineColor = Pal.darkOutline;
            Color heatC = Pal.turretHeat.cpy().lerp(Color.red, 0.33f);
            heatColor = heatC;
            shootSound = Sounds.shootMissileLarge;
            canOverdrive = true;
            squareSprite = false;

            ammo(
                    NHItems.juniorProcessor, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig(75f) {{
                                    hitShake = 1.1f;
                                }},
                                new MotionConfig(5.2f, 100f),
                                new SplashConfig() {{
                                    splashDamageRadius = 12f;
                                }},
                                new ShootConfig(0.3f, 8f),
                                new StatusConfig(NHStatusEffects.emp2, 180f),
                                new HomingConfig(5f, 0.25f, 160f) {{
                                    weaveMag = 3f;
                                    weaveScale = 3.55f;
                                }},
                                new LightningConfig() {{
                                    lightningColor = Pal.bulletYellowBack;
                                    lightning = 2;
                                    lightningLength = 3;
                                    lightningLengthRand = 12;
                                    lightningType = SpecialBullets.lightningAir;
                                }},
                                new CollideConfig() {{
                                    collidesGround = false;
                                    collidesTiles = false;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosionDull;
                                    despawnSound = Sounds.explosionDull;
                                    hitSoundVolume = 0.6f;
                                }},
                                new DrawConfig(7f, 13f, NHBullets.STRIKE) {{
                                    shrinkY = 0f;
                                    backColor = Pal.bulletYellowBack;
                                    frontColor = Pal.bulletYellow;
                                }},
                                new TrailConfig(15, 1f, NHColor.trail),
                                new AccelBehavior(1.4f, 8f, 0.005f, 0.75f)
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
                                new DamageConfig(200f) {{
                                    hitShake = 6.1f;
                                    despawnShake = 6.1f;
                                }},
                                new MotionConfig(5.2f, 142f),
                                new SplashConfig() {{
                                    splashDamageRadius = 64f;
                                    scaledSplashDamage = true;
                                }},
                                new ShootConfig(0.3f) {{
                                    reloadMultiplier = 0.25f;
                                }},
                                new RangeConfig() {{
                                    rangeChange = 80f;
                                }},
                                new StatusConfig(NHStatusEffects.emp3, 640f),
                                new HomingConfig(5f, 0.325f, 320f) {{
                                    weaveMag = 2f;
                                    weaveScale = 8f;
                                }},
                                new LightningConfig() {{
                                    lightningColor = Pal.bulletYellowBack;
                                    lightning = 4;
                                    lightningLength = 12;
                                    lightningLengthRand = 18;
                                    lightningType = SpecialBullets.lightningAir;
                                }},
                                new CollideConfig() {{
                                    collidesGround = false;
                                    collidesTiles = false;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                    despawnSound = Sounds.explosion;
                                }},
                                new DrawConfig(14f, 28f, NHBullets.STRIKE) {{
                                    shrinkY = 0f;
                                    backColor = Pal.bulletYellowBack;
                                    frontColor = Pal.bulletYellow;
                                }},
                                new TrailConfig(18, 2f, NHColor.trail),
                                new AccelBehavior(0.6f, 6f, 0.005f, 0.75f)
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

            coolant = new ConsumeLiquid(Liquids.water, 0.5f);
        }};

        prism = new ItemTurret("prism") {{
            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.irayrondPanel, 100,
                    NHItems.seniorProcessor, 120,
                    Items.tungsten, 350,
                    NHItems.zeta, 500
            ));

            size = 4;
            health = 6500;
            armor = 25;
            recoil = 2f;
            shootY = 4f;
            reload = 420f;
            shootCone = 5f;
            ammoPerShot = 16;
            maxAmmo = 80;
            minWarmup = 0.9f;
            warmupMaintainTime = 25f;
            shootWarmupSpeed /= 2f;
            rotateSpeed = 1.1f;
            cooldownTime = 90f;
            shake = 4;
            liquidCapacity = 80f;
            coolantMultiplier = 2.25f;
            range = 520f;
            trackingRange = range * 1.4f;

            unitSort = UnitSorts.strongest;
            outlineColor = Pal.darkOutline;
            shootSound = Sounds.shootSmite;
            squareSprite = false;
            hasLiquids = true;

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
                                new ShootConfig(0f, 1f),
                                new StatusConfig(NHStatusEffects.ultFireBurn, 600f),
                                new LightConfig(NHColor.lightSkyMiddle),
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

                        fragBullet = new NHBasicBulletType(0.01f, 700f) {{
                            effect(1f);
                            instantDisappear = true;
                            collidesAir = collidesGround = true;
                            hitColor = NHColor.lightSkyBack;
                            lightColor = lightningColor = trailColor = NHColor.lightSkyMiddle;
                            hitEffect = FxPresets.lightningHitSmall;

                            behavior(new ChainBehavior() {{
                                length = 0;
                                quietShoot = true;
                                thick = 7.3f;
                                maxHit = 5;
                                effectController = (t, f) -> {
                                    DelayedPointBulletType.laser.at(f.getX(), f.getY(), thick, hitColor, new Vec2().set(t));
                                };
                            }});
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
                                new ShootConfig(0f, 1f) {{
                                    reloadMultiplier = 0.75f;
                                }},
                                new StatusConfig(NHStatusEffects.scrambler, 600f),
                                new SoundConfig() {{
                                    hitSound = despawnSound = NHSounds.shock;
                                    hitSoundVolume = 2;
                                }},
                                new LightConfig(NHColor.thermoPst),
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

            coolant = new ConsumeCoolant(0.5f);
        }};

        railGun = new ItemTurret("rail-gun") {
            {
                requirements(Category.turret, with(
                        NHItems.setonAlloy, 150,
                        NHItems.seniorProcessor, 200,
                        NHItems.zeta, 500,
                        Items.phaseFabric, 125
                ));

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
                maxAmmo = 40;
                ammoPerShot = 8;
                shootCone = 6f;
                coolantMultiplier = 0.55f;
                cooldownTime = 90f;

                unitSort = (u, x, y) -> -u.speed();
                squareSprite = false;
                moveWhileCharging = false;
                shootSound = NHSounds.shootRailgun1;
                outlineColor = Pal.darkOutline;
                accurateDelay = true;

                ammo(
                        NHItems.irayrondPanel, TurretBullets.railGun_irayrondPanel,
                        NHItems.setonAlloy, TurretBullets.railGun_setonAlloy,
                        NHItems.nodexPlate, TurretBullets.railGun_nodexPlate
                );

                shoot = new ShootPattern() {{
                    shots = 1;
                    firstShotDelay = 90f;
                }};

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

                coolant = consumeCoolant(0.3f);
                consumePowerCond(12f, TurretBuild::isActive);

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
                                new DamageConfig(160f) {{
                                    shieldDamageMultiplier = 100f / 160f;
                                    buildingDamageMultiplier = 0.25f;
                                    hitShake = 1f;
                                }},
                                new SplashConfig(160f, 40f),
                                new MotionConfig(7.5f, 50f),
                                new PierceConfig(3),
                                new DrawConfig(12f, 20f) {{
                                    shrinkX = 0.3f;
                                    backColor = NHItems.multipleSteel.color;
                                    frontColor = NHColor.lightSkyFront;
                                }},
                                new TrailConfig(15, 2.5f, NHItems.multipleSteel.color) {{
                                    trailEffect = FxPresets.polyTrail;
                                    trailParam = 1.2f;
                                    trailInterval = 4f;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }},
                                new ArtilleryTrailBehavior()
                        );
                        hitColor = NHItems.multipleSteel.color;
                        hitEffect = FxPresets.hitSparkLarge;
                        shootEffect = FxBuilder.shootCircle(32);
                        despawnEffect = FxPresets.square45_6_45;
                        lightColor = NHItems.multipleSteel.color;
                    }},
                    NHItems.phaseFabric, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig(80f) {{
                                    shieldDamageMultiplier = 150f / 80f;
                                    buildingDamageMultiplier = 0.25f;
                                    hitShake = 1f;
                                }},
                                new SplashConfig(80f, 24f),
                                new MotionConfig(8f, 45f),
                                new PierceConfig(4),
                                new DrawConfig(12f, 20f) {{
                                    shrinkX = 0.3f;
                                    backColor = Items.phaseFabric.color;
                                    frontColor = Color.white;
                                }},
                                new TrailConfig(15, 2.5f, Items.phaseFabric.color) {{
                                    trailEffect = FxPresets.polyTrail;
                                    trailParam = 1.2f;
                                    trailInterval = 4f;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }},
                                new ArtilleryTrailBehavior()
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
                                new DamageConfig(200f) {{
                                    shieldDamageMultiplier = 120f / 200f;
                                    buildingDamageMultiplier = 0.25f;
                                    hitShake = 1f;
                                }},
                                new SplashConfig(200f, 40f),
                                new MotionConfig(10f, 40f),
                                new PierceConfig(4),
                                new DrawConfig(15f, 22f) {{
                                    shrinkX = 0.3f;
                                    backColor = NHItems.irayrondPanel.color;
                                    frontColor = Color.white;
                                }},
                                new TrailConfig(15, 2.5f, NHItems.irayrondPanel.color) {{
                                    trailEffect = FxPresets.polyTrail;
                                    trailParam = 1.2f;
                                    trailInterval = 4f;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                }},
                                new ArtilleryTrailBehavior()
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

            coolant = new ConsumeCoolant(0.6f);
        }};

        atomSeparator = new LaserTurret("atom-separator") {{
            requirements(Category.turret, with(
                    NHItems.seniorProcessor, 200,
                    NHItems.irayrondPanel, 200,
                    NHItems.zeta, 150,
                    NHItems.presstanium, 250,
                    NHItems.metalOxhydrigen, 150
            ));

            size = 5;
            health = 12000;
            range = 360f;
            reload = 60f;
            shootCone = 20f;
            recoil = 6f;
            shake = 4f;
            rotateSpeed = 3f;
            firingMoveFract = 0.15f;
            shootDuration = 200f;
            loopSoundVolume = 2f;

            canOverdrive = false;
            accurateDelay = false;
            shootEffect = FxPresets.hugeSmokeGray;
            shootSound = Sounds.shootMeltdown;
            loopSound = NHSounds.loopLaser3;
            unitSort = NHUnitSorts.slowest;

            shootType = TurretBullets.atomSeparator_beam;

            coolant = consumeCoolant(1f);
            consumePower(50f);
        }};

        bloodStar = new ItemTurret("blood-star") {{
            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.irayrondPanel, 230,
                    NHItems.zeta, 300,
                    NHItems.seniorProcessor, 200,
                    NHItems.presstanium, 300
            ));

            size = 5;
            health = 8000;
            recoil = 5f;
            reload = 150f;
            range = 520f;
            inaccuracy = 0f;
            coolantMultiplier = 3f;

            unitSort = (u, x, y) -> -u.hitSize();
            shootSound = NHSounds.shootFlak1;
            heatColor = Items.surgeAlloy.color.cpy().lerp(Color.white, 0.2f);

            ammo(
                    NHItems.thermoCorePositive, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig(600f) {{
                                    hitShake = despawnShake = 6f;
                                }},
                                new StatusConfig(NHStatusEffects.emp3, 90f),
                                new DrawConfig(20f, 20f, "large-bomb") {{
                                    drawSize = 60f;
                                    shrinkX = shrinkY = 0;
                                    backColor = bloodStarHeat;
                                    frontColor = Color.white;
                                    spin = 3f;
                                }},
                                new LightConfig(bloodStarHeat),
                                new SoundConfig() {{
                                    hitSound = Sounds.blockExplodeExplosiveAlt;
                                }},
                                new MotionConfig(5f, 100f),
                                new SplashConfig(300f, 60f),
                                new TrailBehavior() {{

                                    TracerTrailType tracer1 = tracer();
                                    TracerTrailType tracer2 = tracer();
                                    TracerTrailType tracer3 = tracer();
                                    TracerTrailType tracer4 = tracer();

                                    tracer1.color = tracer2.color = tracer3.color = tracer4.color = bloodStarHeat;
                                    tracer1.randRange = tracer2.randRange = tracer3.randRange = tracer4.randRange = 5f;
                                    tracer1.updateSpacing = tracer2.updateSpacing = tracer3.updateSpacing = tracer4.updateSpacing = 0.2f;

                                    tracer1.width = tracer2.width = tracer3.width = tracer4.width = 2.25f;
                                    tracer1.length = tracer2.length = tracer3.length = tracer4.length = 32f;

                                    tracer1.offsetY = -6f;
                                    tracer2.offsetY = 6f;
                                    tracer3.offsetY = -2f;
                                    tracer4.offsetY = 2f;

                                    EffectTrailType effectTrail = effect();
                                    effectTrail.color = bloodStarHeat;
                                    effectTrail.effect = FxPresets.hitSpark;
                                    effectTrail.interval = 3f;
                                }},
                                new SpinBladeDrawer()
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
                                    new DamageConfig(60f),
                                    new LightningConfig() {{
                                        lightningColor = bloodStarHeat;
                                        lightningLength = 4;
                                        lightningLengthRand = 15;
                                    }},
                                    new LightningBehavior()
                            );
                            trailColor = hitColor = lightColor = bloodStarHeat;
                        }};
                    }
            });

            coolant = consumeCoolant(0.2f);
            consumePowerCond(12f, TurretBuild::isActive);
        }};

        concentration = new ContinuousOverheatTurret("concentration") {{
            requirements(Category.turret, with(
                    Items.carbide, 500,
                    NHItems.setonAlloy, 300,
                    NHItems.seniorProcessor, 200
            ));

            size = 5;
            range = 75 * 8f;
            scaledHealth = 300;
            armor = 10;
            shootWarmupSpeed = 0.08f;
            shootCone = 360f;
            aimChangeSpeed = 1.75f;
            rotateSpeed = 1.45f;
            shootY = 16f;
            minWarmup = 0.8f;
            warmupMaintainTime = 45;
            shootWarmupSpeed /= 2;
            loopSoundVolume = 1f;

            canOverdrive = false;
            outlineColor = Pal.darkOutline;
            shootSound = Sounds.none;
            loopSound = NHSounds.largeBeam;
            unitSort = NHUnitSorts.slowest;

            shootType = new NHPointBulletType() {{
                behavior(
                        new DamageConfig(500f) {{
                            shieldDamageMultiplier = 2f;
                            buildingDamageMultiplier = 0.5f;
                        }},
                        new StatusConfig(NHStatusEffects.emp3, 60f),
                        new RangeConfig(75 * 8),
                        new UpgradePointLaserBehavior(),
                        new UpgradePointLaserDrawer()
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

            consumePower(16);
            consumeLiquid(NHLiquids.xenFluid, 12f / 60f);
        }};

        executor = new ItemTurret("executor") {{
            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.irayrondPanel, 650,
                    Items.tungsten, 375,
                    NHItems.seniorProcessor, 150,
                    NHItems.multipleSteel, 400
            ));

            size = 6;
            health = 15200;
            armor = 10;
            maxAmmo = 80;
            ammoPerShot = 8;
            xRand = 1;
            velocityRnd = 0.08f;
            reload = 16;
            shootCone = 50f;
            rotateSpeed = 2.5f;
            range = 440f;
            inaccuracy = 1;
            recoil = 4f;

            canOverdrive = false;
            heatColor = TurretBullets.executor_thermoCorePositive.lightColor;
            shootSound = NHSounds.shootThermo4;

            ammo(
                    NHItems.thermoCorePositive, TurretBullets.executor_thermoCorePositive,
                    NHItems.thermoCoreNegative, TurretBullets.executor_thermoCoreNegative,
                    NHItems.fusionEnergy, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig(520f) {{
                                    hitShake = despawnShake = 4f;
                                }},
                                new HomingConfig(18f, 0.07f, 520f),
                                new PierceConfig(true, 3) {{
                                    pierceBuilding = true;
                                }},
                                new MotionConfig(5f, 60f),
                                new ShootConfig(0f, 2f),
                                new DrawConfig(10f, 10f, NHBullets.CIRCLE_BOLT) {{
                                    drawSize = 500f;
                                    shrinkX = shrinkY = 0f;
                                    backColor = NHItems.fusionEnergy.color.cpy().lerp(Color.valueOf("ffb347"), 0.6f);
                                    frontColor = Color.white;
                                }},
                                new LightConfig(NHItems.fusionEnergy.color.cpy().lerp(Color.valueOf("ffb347"), 0.6f)) {{
                                    lightRadius = 65f;
                                    lightOpacity = 0.65f;
                                }},
                                new TrailConfig(18, 2.4f, NHItems.fusionEnergy.color.cpy().lerp(Color.valueOf("ffb347"), 0.6f)) {{
                                    trailEffect = Fx.none;
                                    trailChance = 0f;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                    despawnSound = Sounds.explosion;
                                }},
                                new SplashConfig(182f, 36f) {{
                                    scaledSplashDamage = true;
                                }},
                                new LightningConfig(2, 260f) {{
                                    lightningColor = NHItems.fusionEnergy.color.cpy().lerp(Color.valueOf("ffb347"), 0.6f);
                                    lightningLength = 6;
                                    lightningLengthRand = 10;
                                }},
                                new AccelBehavior(3.5f, 7f, 0.05f, 0.7f)
                        );
                        shootEffect = FxBuilder.shootCircleSmall(backColor);
                        smokeEffect = Fx.none;
                        hitEffect = FxPresets.hitSparkHuge;
                        despawnEffect = FxBuilder.crossBlast(backColor);
                    }},
                    NHItems.darkEnergy, new NHBasicBulletType() {{
                        behavior(
                                new DamageConfig(380f) {{
                                    hitShake = despawnShake = 5f;
                                }},
                                new HomingConfig(22f, 0.14f, 620f),
                                new PierceConfig(true, 3),
                                new MotionConfig(4.6f, 92f),
                                new ShootConfig(0f, 3f),
                                new DrawConfig(12f, 30f) {{
                                    drawSize = 600f;
                                    shrinkX = shrinkY = 0f;
                                    backColor = NHItems.darkEnergy.color;
                                    frontColor = NHColor.darkEnergyFront;
                                }},
                                new LightConfig(NHItems.darkEnergy.color) {{
                                    lightRadius = 70f;
                                    lightOpacity = 0.65f;
                                }},
                                new TrailConfig(22, 1.8f, NHItems.darkEnergy.color) {{
                                    trailEffect = Fx.none;
                                    trailChance = 0f;
                                }},
                                new SoundConfig() {{
                                    hitSound = Sounds.explosion;
                                    despawnSound = Sounds.explosion;
                                }},
                                new SplashConfig(228f, 68f) {{
                                    scaledSplashDamage = true;
                                }},
                                new LightningConfig(3, 209f) {{
                                    lightningColor = NHItems.darkEnergy.color;
                                    lightningLength = 8;
                                    lightningLengthRand = 14;
                                }},
                                new AccelBehavior(3.4f, 7f, 0.08f, 0.78f)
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

            coolant = new ConsumeCoolant(0.25f);
        }};

        ancientArtillery = new CaptureableTurret("ancient-artillery") {
            {
                requirements(Category.turret, BuildVisibility.shown, with(
                        NHItems.ancimembrane, 1200,
                        NHItems.seniorProcessor, 300
                ));

                size = 8;
                health = 45000;
                armor = 120;
                clipSize = 8 * 24;
                warmupMaintainTime = 90f;
                shootWarmupSpeed /= 5f;
                minWarmup = 0.9f;
                shootCone = 15f;
                rotateSpeed = 0.325f;
                ammoPerShot = 12;
                maxAmmo = 180;
                range = 1200;
                trackingRange = range * 1.2f;
                reload = 120;
                shake = 7;
                recoil = 3;
                shootY = -13.5f;

                destructible = false;
                lightColor = NHColor.ancientLightMid;
                outlineColor = Pal.darkOutline;
                canOverdrive = false;
                unitSort = NHUnitSorts.slowest;
                shootSound = NHSounds.shootFlak1;
                enableDrawStatus = false;

                ammo(NHItems.fusionEnergy, TurretBullets.ancientArtillery_fusionEnergy);
                ammoTypes.get(NHItems.fusionEnergy).shootPattern = new ShootPattern();

                consumePowerCond(5, TurretBuild::isActive);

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
            requirements(Category.turret, BuildVisibility.shown, with(NHItems.nodexPlate, 1500));

            recoil = 5f;
            shootCone = 12f;
            warmupMaintainTime = 50f;
            shootWarmupSpeed = 0.035f;
            coolantMultiplier = 2.5f;
            rotateSpeed = 0.75f;
            ammoPerShot = 4;
            maxAmmo = 20;
            size = 8;
            health = 28000;
            armor = 15f;
            reload = 420f;
            range = 800f;
            trackingRange = range * 1.4f;
            inaccuracy = 0f;

            squareSprite = false;
            unitSort = UnitSorts.strongest;
            moveWhileCharging = false;
            canOverdrive = false;
            outlineColor = Pal.darkOutline;
            chargeSound = NHSounds.railGunCharge;
            hasItems = true;
            heatColor = NHColor.darkEnergy;
            shootSound = Sounds.shootMeltdown;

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
                        heatColor = NHColor.darkEnergy;
                        progress = PartProgress.warmup;
                    }});
                }}, new RegionPart("-shooter") {{
                    outline = true;
                    layerOffset = 0.001f;
                    moveY = -12f;
                    heatColor = NHColor.darkEnergy;
                    progress = PartProgress.warmup.blend(PartProgress.recoil, 0.5f);
                }});
            }};

            shoot = new ShootPattern() {{
                firstShotDelay = FxPresets.darkEnergyChargeBegin.lifetime;
            }};

            ammo(
                    NHItems.darkEnergy, TurretBullets.endOfEra_darkEnergy,
                    NHItems.nodexPlate, new BulletType() {{
                        hittable = false;
                        hitColor = lightColor = trailColor = NHColor.darkEnergyFront;
                        ammoMultiplier = 1f;
                        spawnUnit = AirRaidBullets.endOfEra_airRaidMissile;
                        chargeEffect = FxBuilder.railShoot(NHColor.darkEnergy, 800f, 18, FxPresets.darkEnergyChargeBegin.lifetime, 25);
                        shootEffect = FxBuilder.instShoot(NHColor.darkEnergy, NHColor.darkEnergyFront);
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

            coolant = consume(new ConsumeLiquid(NHLiquids.antiMatter, 20f / 60f));
            consumePower(30f);
        }};

        eternity = new ItemTurret("eternity") {{
            requirements(Category.turret, BuildVisibility.shown, with(
                    NHItems.hadronicomp, 2500,
                    NHItems.hyperProcessor, 2500,
                    NHItems.darkEnergy, 2000
            ));

            armor = 30;
            size = 16;
            outlineRadius = 7;
            range = 1200;
            inaccuracy = 0;
            ammoPerShot = 40;
            coolantMultiplier = 0.8f;
            rotateSpeed = 0.25f;
            recoil = 18f;
            shake = 80f;
            health = 800000;
            shootCone = 5f;
            maxAmmo = 80;
            reload = 1800f;
            liquidCapacity = 120;
            buildCostMultiplier *= 2;

            heatColor = NHColor.darkEnergy;
            unitSort = NHUnitSorts.regionalHPMaximum_All;
            canOverdrive = false;
            shootSound = Sounds.shootCorvus;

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

            ammo(NHItems.darkEnergy, TurretBullets.eternity_darkEnergy);

            shoot = new ShootPattern();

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
                    color = NHColor.darkEnergy;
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
            coolant = consume(new ConsumeLiquid(NHLiquids.antiMatter, 1));
            consumePowerCond(800f, TurretBuild::isActive);
        }};

    }
}
