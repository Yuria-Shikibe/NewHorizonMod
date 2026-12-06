package newhorizon.content.weapons;


import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.*;

import static mindustry.Vars.*;

import static newhorizon.content.weapons.NHWeapons.*;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.Tmp;

import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.part.RegionPart;
import mindustry.entities.part.ShapePart;
import mindustry.entities.pattern.*;
import mindustry.gen.*;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.Weapon;
import mindustry.type.weapons.PointDefenseWeapon;
import mindustry.type.weapons.RepairBeamWeapon;

import newhorizon.NHSetting;
import newhorizon.NewHorizon;
import newhorizon.content.*;
import newhorizon.content.bullets.TurretBullets;
import newhorizon.content.bullets.UnitBullets;
import newhorizon.content.bullets.WeaponBullets;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.expand.bullets.behavior.common.AccelBehavior;
import newhorizon.expand.entities.UltFire;
import newhorizon.util.func.NHInterp;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.OptionalMultiEffect;

public class AirWeapons {
    public static Weapon
            anvilCannon, anvilAaTurret, anvilPointDefense, collapserLaser;

    public static void load() {
        anvilCannon = new Weapon(NewHorizon.name("anvil-cannon")) {{
            mirror = true;
            rotate = true;

            rotateSpeed = 1.25f;
            rotationLimit = 35f;

            alternate = true;
            top = true;

            shootY = 31;
            recoil = 1f;
            recoilTime = 90f;
            reload = 160f;
            shootCone = 15f;

            layerOffset = 0.003f;

            parts.add(
                    new RegionPart("-shooter") {{
                        moveY = -7f;
                        progress = PartProgress.recoil;
                        under = turretShading = outline = true;
                    }});

            parts.add(
                    new RegionPart("-panel") {{
                        under = outline = true;
                        x = 5;
                        y = -0.25f;
                        moveRot = -45;
                        moveX = 4;
                        moveY = -1f;
                        layerOffset = -0.001f;
                        progress =
                                PartProgress.warmup.add(
                                        PartProgress.recoil.mul(0.3f));
                    }});

            bullet =
                    new NHBasicBulletType(9f, 400f, NHBullets.MISSILE_LARGE) {{
                        shieldDamageMultiplier = 3f;
                        trailColor =
                                lightningColor =
                                        backColor = lightColor = NHColor.thurmixRed;
                        frontColor = NHColor.thurmixRedLight;
                        lightning = 2;
                        lightningCone = 360;
                        lightningLengthRand = lightningLength = 12;
                        homingPower = 0;

                        lifetime = 45f;
                        trailLength = 15;
                        trailWidth = 3.5f;

                        splashDamage = lightningDamage = damage * 0.7f;
                        splashDamageRadius = 40f;

                        width = 22f;
                        height = 35f;

                        hitShake = despawnShake = 3f;
                        hitSound = despawnSound = Sounds.explosion;
                        hitEffect =
                                new OptionalMultiEffect(
                                        FxBuilder.blast(backColor, 60f),
                                        FxBuilder.hitSpark(
                                                backColor, 75f, 8, 80f, 2f, 12f));

                        smokeEffect = FxPresets.hugeSmokeGray;
                        shootEffect = FxBuilder.shootLineSmall(backColor);

                        despawnEffect = FxBuilder.lightningHitLarge(backColor);

                        status = NHStatusEffects.weak;
                        statusDuration = 180f;
                    }};

            shoot =
                    new ShootPattern() {{
                        shots = 3;
                        shotDelay = 14f;
                    }};

            inaccuracy = 3f;
            velocityRnd = 0.095f;

            x = 30;
            y = -2;

            shootSound = NHSounds.shootFlak1;
            shake = 4f;
        }};

        anvilAaTurret = new Weapon(NewHorizon.name("rapid-laser-cannon")) {{
            mirror = true;
            rotate = true;
            alternate = true;
            top = true;

            autoTarget = true;
            rotateSpeed = 30;
            shootY = 10;
            recoil = 2f;
            reload = 12f;

            heatColor = Pal.redderDust;
            cooldownTime = 45f;

            bullet = new ShrapnelBulletType() {{
                length = 520;
                damage = 300f;
                status = StatusEffects.slow;
                statusDuration = 60f;
                width = 11f;
                fromColor = NHColor.thurmixRedLight;
                hitColor =
                        lightColor = lightningColor = toColor = NHColor.thurmixRed;
                shootEffect = FxBuilder.lightningHitSmall(toColor);
                smokeEffect =
                        new OptionalMultiEffect(
                                new Effect(
                                        lifetime + 2f,
                                        b -> {
                                            Draw.color(fromColor, toColor, b.fin());
                                            Fill.circle(
                                                    b.x,
                                                    b.y,
                                                    (width / 2f) * b.fout());
                                            DrawFunc.tri(
                                                    b.x,
                                                    b.y,
                                                    width
                                                            / 1.75f
                                                            * b.fout(
                                                                    Interp
                                                                            .circleIn),
                                                    30f,
                                                    b.rotation + 60);
                                            DrawFunc.tri(
                                                    b.x,
                                                    b.y,
                                                    width
                                                            / 1.75f
                                                            * b.fout(
                                                                    Interp
                                                                            .circleIn),
                                                    30f,
                                                    b.rotation - 60);
                                        }),
                                FxBuilder.hitSpark(
                                        toColor, 35f, 6, 24f, 1.75f, 8f));
            }};

            shoot = new ShootPattern();

            x = 20;
            y = -34;

            shootSound = NHSounds.shootPulse4;
            shake = 1f;
        }};

        anvilPointDefense = new PointDefenseWeapon(NewHorizon.name("anvil-point-cannon")) {{
            color = NHColor.thurmixRed;
            x = 14;
            y = -2f;
            reload = 6f;
            targetInterval = 6f;
            targetSwitchInterval = 8f;
            bullet =
                    new BulletType() {{
                        shootEffect = FxBuilder.shootLineSmall(color);
                        hitEffect = FxBuilder.lightningHitSmall(color);
                        maxRange = 280f;
                        damage = 120f;
                    }};
        }};

        collapserLaser = new Weapon(NewHorizon.name("collapser-laser")) {{
            y = -42;
            x = 0;
            shootY = 25f;

            shoot =
                    new ShootSpread() {{
                        shots = 3;
                        shotDelay = 15;
                        spread = 3f;
                    }};

            inaccuracy = 3f;
            reload = 150f;
            rotateSpeed = 1.5f;
            rotate = true;
            top = true;
            shootSound = NHSounds.shootFlak1;
            mirror = alternate = false;
            bullet = UnitBullets.collapser_shot;
        }};
    }
}