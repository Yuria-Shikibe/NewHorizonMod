package newhorizon.content.weapons;


import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Interp;
import mindustry.content.StatusEffects;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.ShrapnelBulletType;
import mindustry.entities.part.RegionPart;
import mindustry.entities.pattern.ShootPattern;
import mindustry.entities.pattern.ShootSpread;
import mindustry.gen.Sounds;
import mindustry.graphics.Pal;
import mindustry.type.Weapon;
import mindustry.type.weapons.PointDefenseWeapon;
import newhorizon.NewHorizon;
import newhorizon.content.*;
import newhorizon.content.bullets.UnitBullets;
import newhorizon.expand.bullets.type.NHBasicBulletType;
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