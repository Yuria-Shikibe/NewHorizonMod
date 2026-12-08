package newhorizon.content.weapons;

import newhorizon.expand.bullets.*;


import arc.Core;
import arc.graphics.Blending;
import arc.graphics.g2d.*;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Position;
import arc.math.geom.Rect;
import arc.scene.ui.layout.Scl;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.entities.Effect;
import mindustry.graphics.Pal;
import mindustry.gen.Fire;
import mindustry.graphics.Trail;
import mindustry.type.UnitType;
import mindustry.ui.Fonts;
import newhorizon.NHSetting;
import newhorizon.util.func.NHFunc;
import newhorizon.util.func.NHInterp;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.NHTrail;
import newhorizon.util.graphic.NHTrailPolyRenderer;
import newhorizon.util.graphic.OptionalMultiEffect;
import newhorizon.util.struct.Vec2Seq;
import static arc.graphics.g2d.Draw.rect;
import static arc.graphics.g2d.Draw.*;
import static arc.math.Angles.randLenVectors;
import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.*;

import static mindustry.Vars.*;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.geom.Vec2;
import mindustry.content.StatusEffects;
import mindustry.entities.effect.MultiEffect;
import mindustry.graphics.Drawf;
import newhorizon.expand.entities.UltFire;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.EffectWrapper;import arc.func.Cons;

import mindustry.content.Fx;
import mindustry.entities.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.part.HaloPart;
import mindustry.entities.part.RegionPart;
import mindustry.entities.pattern.*;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.*;
import mindustry.graphics.Layer;
import mindustry.type.Weapon;
import mindustry.type.weapons.PointDefenseWeapon;

import newhorizon.NewHorizon;
import newhorizon.content.*;
import newhorizon.content.bullets.UnitBullets;
import newhorizon.content.bullets.WeaponBullets;
import newhorizon.content.weapons.special.MainCannonWeapon;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.bullets.drawer.AdaptLaserDrawer;
import newhorizon.expand.entities.UltFire;

public class NHWeapons {
    public static Weapon
            BasicCannon, laserCannon, ancientPulseLaserSmall, ancientSecTurret, ancientLightningBallTurret, ancientPrism,
            posLiTurret, collapserCannon, collapserLaser, multipleLauncher, smallCannon, mainCannon, pointDefenceWeaponC;

    public static void load() {
        ancientPulseLaserSmall = new Weapon(NewHorizon.name("ancient-pulse-laser-small")) {{
            reload = 12;
            recoil = 1;
            inaccuracy = 0;
            shootSound = NHSounds.shootGauss2;
            mirror = false;
            rotate = true;
            predictTarget = false;
            rotateSpeed = 2.55f;
            shootY += 6f;
            heatColor = NHColor.ancientHeat;

            bullet = new NHBasicBulletType(0f, 50f) {{
                behavior(BulletBehavior.EMPTY_RENDER);
                SapLaserBehavior sap = new SapLaserBehavior();
                sap.length = 320f;
                sap.sapStrength = 0.35f;
                sap.color = NHColor.ancientLightMid;
                sap.width = 0.22f;
                behavior(sap);

                speed = 0f;
                collides = false;
                pierce = true;
                hitSize = 0f;
                hittable = absorbable = false;
                keepVelocity = false;
                hitEffect = Fx.hitLiquid;
                despawnEffect = Fx.none;
                lightColor = hitColor = NHColor.ancientLightMid;
                drawSize = 640f;

                status = NHStatusEffects.intercepted;
                statusDuration = 30f;
            }};
        }
        };

        ancientPrism = new Weapon(NewHorizon.name("ancient-prism")) {
            {
                shootSound = NHSounds.laser4;
                x = y = 0;

                shootY = 3;
                layerOffset = 0.005f;
                shootCone = 5f;
                rotateSpeed = 2.5f;
                rotate = true;
                mirror = false;

                predictTarget = false;
                reload = 240f;
                inaccuracy = 0;
                recoil = 1.25f;
                shootWarmupSpeed /= 2f;
                minWarmup = 0.935f;

                cooldownTime = reload - 30f;
                shootStatus = NHStatusEffects.stronghold;
                shootStatusDuration = 0;

                parts.add(
                        new RegionPart("-barrel") {{
                            outline = true;
                            moveY = -4;
                            heatLayerOffset = 0;
                            heatLightOpacity = 0.4f;
                            progress = PartProgress.recoil;
                            heatColor = NHColor.ancientHeat;
                        }},
                        new RegionPart("-back") {{
                            outline = true;
                            heatLayerOffset = 0;
                            heatLightOpacity = 0.4f;
                            heatColor = NHColor.ancientHeat;
                        }});

                bullet = new DelayedPointBulletType() {{
                    width = 10f;
                    damage = 230;
                    hitColor = NHColor.ancientLightMid;
                    lightColor =
                            lightningColor =
                                    trailColor = NHColor.ancientLightMid;
                    rangeOverride = 320;

                    trailEffect = Fx.none;

                    hitEffect = FxPresets.hitSparkLarge;
                    despawnEffect = FxPresets.square45_6_45;

                    status = NHStatusEffects.ultFireBurn;
                    statusDuration = 600f;

                    despawnShake = hitShake = 2f;
                    collidesAir = collidesGround = true;

                    fragBullets = 2;
                    fragBullet =
                            new ChainBulletType(80) {{
                                length = 0;
                                collidesAir = collidesGround = true;
                                quietShoot = true;
                                hitColor = NHColor.ancientLightMid;
                                lightColor =
                                        lightningColor =
                                                trailColor =
                                                        NHColor
                                                                .lightSkyMiddle;
                                thick = 7f;
                                maxHit = 3;
                                hitEffect = FxPresets.lightningHitSmall;
                                effectController =
                                        (t, f) -> {
                                            DelayedPointBulletType.laser.at(
                                                    f.getX(),
                                                    f.getY(),
                                                    thick,
                                                    hitColor,
                                                    new Vec2().set(t));
                                        };
                            }};

                    shootEffect =
                            EffectWrapper.wrap(
                                    FxBuilder.shootSquare_ancientPrismShoot(
                                            45, 8, 4, 45, 40, 25),
                                    hitColor);
                    smokeEffect =
                            EffectWrapper.wrap(
                                    FxPresets.hugeSmokeLong, Color.gray);
                }};
            }

            @Override
            public void update(Unit unit, WeaponMount mount) {
                //				if(mount.warmup > 0.5f){
                //					unit.apply(shootStatus, 5f);
                //				}

                super.update(unit, mount);
            }
        };

        ancientLightningBallTurret = new Weapon(NewHorizon.name("pester-cannon")) {{
            x = 56;
            y = -48;
            shootY = 18f;

            rotate = true;
            rotateSpeed = 1.4f;

            shoot = new ShootPattern();
            shootSound = NHSounds.shootFlak3;
            recoil = 3f;

            reload = 90f;

            bullet = UnitBullets.nucleoid_ancientBall;
        }
        };

        BasicCannon = new Weapon(NewHorizon.name("basic-weapon")) {{
            shoot = new ShootPattern();

            shootSound = NHSounds.rapidLaser;

            rotateSpeed = 12f;
            reload = 20f;
            shootY = 6f;
            shootX = -1.6f;
            rotate = true;
            mirror = true;
            top = true;

            bullet = new NHBasicBulletType() {{
                width = 8f;
                height = 28f;
                trailWidth = 1f;
                trailLength = 7;

                speed = 12f;
                lifetime = 24f;
                drag = 0.015f;

                trailColor =
                        hitColor =
                                backColor =
                                        lightColor =
                                                lightningColor =
                                                        NHColor
                                                                .lightSkyBack;
                frontColor = NHColor.lightSkyFront;

                damage = 25f;

                smokeEffect = Fx.shootSmallSmoke;
                shootEffect = FxBuilder.shootCircleSmall(backColor);
                despawnEffect =
                        FxBuilder.circleSplash(backColor, 40f, 3, 18f, 4f);
                hitEffect = FxPresets.lightSkyCircleSplash;
            }};
        }
        };

        laserCannon = new Weapon(NewHorizon.name("laser-cannon")) {{
            top = autoTarget = rotate = true;
            mirror = alternate = false;
            //			predictTarget = controllable = false;
            x = 22;
            y = -50;
            reload = 70f;
            recoil = 1.75f;
            inaccuracy = 2;

            shootY = 6;

            //			layerOffset = 0.0001f;

            shoot = new ShootPattern() {{
                shots = 3;
                shotDelay = 12f;
            }
            };

            //			parts.add(new RegionPart("-shooter"){{
            //				under = true;
            //				progress = PartProgress.recoil;
            //				x = 0;
            //				y = 0;
            //				moveY = -3f;
            //			}});

            shake = 1f;
            rotateSpeed = 18f;
            shootSound = NHSounds.shootPulse4;
            bullet = new NHBasicBulletType(3.8f, 50) {
                {
                    speed = 12f;
                    trailLength = 12;
                    trailWidth = 2f;
                    lifetime = 60;
                    despawnEffect = FxPresets.square45_4_45;
                    hitEffect = new Effect(45f, e -> {
                        Draw.color(NHColor.lightSkyFront, NHColor.lightSkyBack, e.fin());
                        Lines.stroke(1.75f * e.fout());
                        if (NHSetting.enableDetails())
                            Lines.spikes(e.x, e.y, 28 * e.finpow(), 5 * e.fout() + 8 * e.fin(NHInterp.parabola4Reversed), 4, 45);
                        Lines.square(e.x, e.y, 14 * e.fin(Interp.pow3Out), 45);
                    });
                    knockback = 4f;
                    width = 15f;
                    height = 37f;
                    lightningDamage = damage * 0.65f;
                    backColor =
                            lightColor =
                                    lightningColor =
                                            trailColor =
                                                    hitColor =
                                                            NHColor
                                                                    .lightSkyBack;
                    frontColor = NHColor.lightSkyFront;
                    lightning = 2;
                    lightningLength = lightningLengthRand = 3;
                    smokeEffect = Fx.shootBigSmoke2;
                    trailChance = 0.2f;
                    trailEffect = FxPresets.skyTrail;
                    drag = 0.015f;
                    hitShake = 2f;
                    hitSound = Sounds.explosion;
                }

                @Override
                public void hit(Bullet b) {
                    super.hit(b);
                    UltFire.createChance(b, 12, 0.05f);
                }
            };
        }
        };

        collapserCannon = new Weapon(NewHorizon.name("collapser-cannon")) {{
            top = rotate = alternate = mirror = true;
            reload = 60f;
            shake = 12f;
            heatColor = NHColor.thurmixRed;
            shootSound = NHSounds.laser4;
            shootY = 16f;
            inaccuracy = 0;

            shoot = new ShootSpread() {{
                shots = 3;
                shotDelay = 2.25f;
                spread = 1f;
            }
            };

            rotateSpeed = 2f;
            ejectEffect = FxPresets.hugeSmoke;
            shootCone = 20f;
            bullet = new NHLaserBulletType() {{
                behavior(new AdaptLaserDrawer());
                damage = 800f;
                hitColor = NHColor.thurmixRed;
                colors =
                        new Color[]{
                            hitColor.cpy().mul(1f, 1f, 1f, 0.45f),
                            hitColor,
                            NHColor.thurmixRedLight,
                            Color.white
                        };
                length = 600f;
                width = 14f;
                lifetime = PosLightning.lifetime + 5f;
                ammoMultiplier = 4;
                lengthFalloff = 0.8f;
                sideLength = 40f;
                sideWidth = 0.5f;
                sideAngle = 30f;
                largeHit = true;
                hitEffect = FxBuilder.instHit(hitColor, 2, 36f);
                shootEffect = FxBuilder.square(hitColor, 15f, 2, 8f, 2f);
            }};
        }
        };

        ancientSecTurret = new Weapon(NewHorizon.name("pester-secondary-laser")) {{
            shootY = 3f;
            shootX = -1f;

            recoil = 1f;

            reload = 16f;
            mirror = rotate = true;
            rotateSpeed = 4f;
            autoTarget = true;
            controllable = false;

            shootSound = NHSounds.shootGauss2;

            bullet = new NHPointBulletType() {{
                behavior(new PosLightningBehavior(1));
                damage = 120f;
                maxRange = 160f;
                lifetime = 48f;
                hitEffect = FxPresets.hitSpark;
                hitColor = lightColor = lightningColor = NHColor.ancient;
            }
            };
        }
        };

        laserCannon = new Weapon(NewHorizon.name("laser-cannon")) {{
            mirror = top = alternate = autoTarget = rotate = true;
            predictTarget = controllable = false;
            x = 22;
            y = -50;
            reload = 12f;
            recoil = 3f;
            inaccuracy = 0;
            shoot = new ShootPattern();
            rotateSpeed = 25f;
            shootSound = NHSounds.shootGauss2;
            bullet = new ShrapnelBulletType() {{
                lifetime = 45f;
                length = 200f;
                damage = 180f;
                status = StatusEffects.shocked;
                statusDuration = 60f;
                fromColor = NHColor.lightSkyFront;
                toColor = NHColor.lightSkyBack;
                serrationSpaceOffset = 40f;
                width = 6f;
                shootEffect =
                        FxBuilder.lightningHitSmall(NHColor.lightSkyBack);
                smokeEffect =
                        new MultiEffect(
                                FxPresets.lightSkyCircleSplash,
                                new Effect(
                                        lifetime + 10f,
                                        b -> {
                                            Draw.color(
                                                    fromColor, toColor,
                                                    b.fin());
                                            Fill.circle(
                                                    b.x,
                                                    b.y,
                                                    (width / 1.75f)
                                                            * b.fout());
                                        }));
            }};
        }
        };

        pointDefenceWeaponC = new PointDefenseWeapon(NewHorizon.name("cannon")) {{
            color = NHColor.lightSkyFront;
            mirror = top = alternate = true;
            reload = 6f;
            targetInterval = 6f;
            targetSwitchInterval = 6f;
            bullet = new BulletType() {{
                shootEffect = FxBuilder.shootLineSmall(color);
                hitEffect = FxPresets.lightningHitSmall;
                hitColor = color;
                maxRange = 240f;
                damage = 150f;
            }
            };
        }
        };

        mainCannon = new MainCannonWeapon();

        multipleLauncher = new Weapon(NewHorizon.name("mult-launcher")) {{
            reload = 60f;

            shoot = new ShootPattern() {{
                shots = 3;
                shotDelay = 8f;
            }
            };

            shake = 3f;

            shootX = 2;
            xRand = 5;

            mirror = true;
            rotateSpeed = 2.5f;
            alternate = true;
            shootSound = NHSounds.launch;
            shootCone = 30f;
            shootY = 5f;
            top = true;
            rotate = true;
            bullet = new NHBasicBulletType(5.25f, 150f, NHBullets.STRIKE) {{
                lifetime = 60;

                knockback = 12f;
                width = 11f;
                height = 28f;

                trailWidth = 2.2f;
                trailLength = 20;
                drawSize = 300f;

                homingDelay = 5f;
                homingPower = 0.0075f;
                homingRange = 140f;

                splashDamageRadius = 16f;
                splashDamage = damage * 0.75f;
                backColor =
                        lightColor =
                                lightningColor =
                                        trailColor =
                                                hitColor =
                                                        NHColor
                                                                .lightSkyBack;
                frontColor = NHColor.lightSkyFront;

                hitEffect =
                        FxBuilder.circleSplash(backColor, 40f, 4, 40f, 6f);
                despawnEffect = FxPresets.hitSparkLarge;
                shootEffect = FxBuilder.shootCircleSmall(backColor);
                smokeEffect = Fx.shootBigSmoke2;

                trailChance = 0.6f;
                trailEffect = FxPresets.trailToGray;

                hitShake = 3f;
                hitSound = Sounds.explosionQuad;
            }};
        }
        };

        posLiTurret = new Weapon(NewHorizon.name("pos-li-blaster")) {{
            shake = 1f;
            shoot = new ShootPattern();
            predictTarget = rotate = false;
            top = alternate = true;
            reload = 45f;
            shootY = 4f;
            shootSound = NHSounds.shootCoil1;
            heatColor = NHColor.lightSkyBack;
            bullet = new NHPointBulletType() {{
                behavior(new PosLightningBehavior());
                damage = 20f;
                lightningColor = NHColor.lightSkyBack;
                maxRange = 180f;
                hitEffect = FxBuilder.lightningHitSmall(lightningColor);
                lightningLength = 1;
                lightningLengthRand = 4;
            }
            };
        }
        };

        smallCannon = new Weapon(NewHorizon.name("cannon")) {{
            top = mirror = rotate = true;
            reload = 45f;

            shoot = new ShootPattern() {{
                shots = 3;
                shotDelay = 8f;
            }
            };
            controllable = false;
            autoTarget = true;
            shake = 3f;
            inaccuracy = 4f;
            rotateSpeed = 2.5f;
            alternate = true;
            shootSound = NHSounds.shootScatter1;
            shootCone = 15;
            shootY = 5f;
            bullet = new NHBasicBulletType(5f, 20f) {{
                hitColor =
                        trailColor =
                                lightningColor =
                                        backColor =
                                                lightColor =
                                                        NHColor
                                                                .lightSkyBack;
                frontColor = NHColor.lightSkyFront;

                width = 8f;
                height = 20f;
                lifetime = 55f;

                hitEffect = FxBuilder.lightningHitSmall(backColor);
                shootEffect = FxBuilder.shootLineSmall(backColor);
                smokeEffect = Fx.shootSmallSmoke;
                despawnEffect = FxBuilder.square(backColor, 15f, 2, 14f, 3);
            }};
        }
        };
    }

    public static Weapon copyAnd(Weapon weapon, Cons<Weapon> modifier) {
        Weapon n = weapon.copy();
        modifier.get(n);
        return n;
    }

    public static Weapon copyAndMove(Weapon weapon, float x, float y) {
        Weapon n = weapon.copy();
        n.x = x;
        n.y = y;
        return n;
    }

    public static Weapon copyAndMoveAnd(Weapon weapon, float x, float y, Cons<Weapon> modifier) {
        Weapon n = weapon.copy();
        n.x = x;
        n.y = y;
        modifier.get(n);
        return n;
    }
}