package newhorizon.content.units;

import arc.struct.ObjectSet;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.abilities.RepairFieldAbility;
import mindustry.entities.part.RegionPart;
import mindustry.entities.pattern.ShootAlternate;
import mindustry.entities.pattern.ShootPattern;
import mindustry.gen.EntityMapping;
import mindustry.gen.Sounds;
import mindustry.graphics.MultiPacker;
import mindustry.type.Weapon;
import mindustry.world.meta.BlockFlag;
import newhorizon.NewHorizon;
import newhorizon.content.*;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.expand.units.ablility.TurretShield;
import newhorizon.expand.units.unitType.NHUnitType;
import newhorizon.util.func.NHPixmap;

import static newhorizon.content.NHUnitTypes.OColor;
import static newhorizon.content.weapons.NHWeapons.*;

public class NavyUnitTypes {
    public static NHUnitType
            relay, ghost, zarkov, declining;

    static {
        EntityMapping.nameMap.put(NewHorizon.name("declining"), EntityMapping.idMap[20]);
        EntityMapping.nameMap.put(NewHorizon.name("zarkov"), EntityMapping.idMap[20]);
        EntityMapping.nameMap.put(NewHorizon.name("ghost"), EntityMapping.idMap[20]);
        EntityMapping.nameMap.put(NewHorizon.name("relay"), EntityMapping.idMap[20]);
    }

    public static void load() {
        relay = new NHUnitType("relay"){
            {
                outlineColor = OColor;
                armor = 6;
                buildBeamOffset = 6f;
                hitSize = 20f;
                drag = 0.06f;
                itemCapacity = 20;
                speed = 1.2f;
                health = 800f;
                accel = 0.12f;
                rotateSpeed = 5f;

                //buildSpeed = 1.125f;

                trailLength = 70;
                trailScl = 1.65f;

                weapons.add(new Weapon(NewHorizon.name("primary-weapon")) {{
                    mirror = false;
                    top = rotate = true;
                    alternate = true;
                    reload = 60f;
                    shoot =
                            new ShootAlternate() {{
                                shots = 4;
                                shotDelay = 6f;
                                spread = 8f;
                            }};
                    x = 0f;
                    y = -3f;
                    shootY = 15f;
                    rotateSpeed = 12f;
                    velocityRnd = 0.075f;
                    inaccuracy = 5f;
                    shootSound = NHSounds.shootMissile1;

                    parts.addAll(
                            new RegionPart("-base") {{
                                mirror = true;
                                // under = true;
                                layerOffset = 1f;
                            }},
                            new RegionPart("-barrel") {{
                                mirror = outline = true;
                                under = false;
                                layerOffset = 1f;
                                progress = PartProgress.recoil;
                                moveY = -3f;
                            }});

                    bullet = new NHBasicBulletType(5f, 25f, "missile-large") {{
                        lifetime = 65f;
                        backColor =
                                hitColor =
                                        lightColor =
                                                lightningColor =
                                                        trailColor = NHColor.lightSkyBack;
                        frontColor = NHColor.lightSkyFront;

                        splashDamage = damage / 4f;
                        splashDamageRadius = 24f;

                        hitEffect = FxBuilder.blast(backColor, splashDamageRadius);
                        despawnEffect = FxPresets.square45_6_45;
                        shootEffect = FxBuilder.shootCircleSmall(backColor);
                        smokeEffect = Fx.shootBigSmoke;

                        trailLength = 12;
                        trailWidth = 1.75f;

                        width = 7f;
                        height = 30f;

                        homingDelay = 5f;
                        homingPower = 0.02f;
                        homingRange = 200f;
                    }};
                }});
            }
            @Override public void createIcons(MultiPacker packer){super.createIcons(packer); NHPixmap.createIcons(packer, this);}
        };

        ghost = new NHUnitType("ghost") {
            {
                outlineColor = grayOutline;
                health = 1200;
                speed = 1.75f;
                drag = 0.18f;
                hitSize = 20f;
                armor = 12;
                accel = 0.1f;
                rotateSpeed = 2f;
                buildSpeed = 3f;

                weapons.add(copyAndMove(smallCannon, 12, -7), copyAndMove(smallCannon, 5, -1), new Weapon(NewHorizon.name("laser-cannon")) {{
                    top = rotate = true;
                    rotateSpeed = 3f;
                    x = 0;
                    y = -11;

                    recoil = 2f;
                    mirror = false;
                    reload = 60f;
                    shootY = 5f;
                    shootCone = 12f;
                    shake = 8f;
                    inaccuracy = 3f;
                    shoot = new ShootPattern();
                    predictTarget = true;

                    shootSound = Sounds.shootLaser;

                    bullet = new NHBasicBulletType(2f, 90, "mine-bullet") {{
                        scaleLife = true;
                        keepVelocity = false;

                        trailLength = 22;
                        trailWidth = 4f;
                        drawSize = 120f;
                        recoil = 1.5f;

                        trailChance = 0.1f;
                        trailParam = 4f;
                        trailEffect = FxPresets.trailToGray;

                        spin = 3f;
                        shrinkX = shrinkY = 0.15f;
                        height = width = 25f;
                        lifetime = 160f;

                        status = StatusEffects.blasted;

                        backColor =
                                trailColor =
                                        lightColor =
                                                lightningColor =
                                                        hitColor = NHColor.lightSkyBack;
                        frontColor = NHColor.lightSkyFront;

                        splashDamage = damage / 3;
                        splashDamageRadius = 24f;

                        lightningLength = 2;
                        lightningLengthRand = 4;
                        lightningDamage = 10;

                        hitSound = Sounds.explosion;
                        hitShake = 8f;
                        shootEffect = FxBuilder.shootCircleSmall(backColor);
                        smokeEffect = Fx.shootSmallSmoke;
                        despawnEffect = FxBuilder.lightningHitLarge(backColor);
                        hitEffect = FxPresets.hugeSmokeGray;
                    }};
                }});

                trailLength = 70;
                waveTrailX = 5f;
                waveTrailY = -13;
                trailScl = 1.65f;
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                NHPixmap.createIcons(packer, this);
            }
        };

        zarkov = new NHUnitType("zarkov") {
            {
                outlineColor = grayOutline;
                weapons.add(copyAndMove(multipleLauncher, 8, -22), copyAndMove(multipleLauncher, 16, -8), (copyAnd(
                        smallCannon,
                        weapon -> {
                            weapon.x = 8.5f;
                            weapon.y = 5.75f;
                            weapon.autoTarget = true;
                            weapon.controllable = false;
                        })));
                health = 12000;
                speed = 1f;
                drag = 0.18f;
                hitSize = 42f;
                armor = 16f;
                accel = 0.1f;
                rotateSpeed = 1.6f;
                buildSpeed = 3f;

                trailLength = 70;
                waveTrailX = 7f;
                waveTrailY = -25f;
                trailScl = 2.6f;

                abilities.add(new RepairFieldAbility(200f, 180f, 120f) {{
                    healEffect = FxPresets.healEffectSky;
                    activeEffect = FxPresets.activeEffectSky;
                }});
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                NHPixmap.createIcons(packer, this);
            }
        };

        declining = new NHUnitType("declining") {
            {
                outlineColor = grayOutline;
                weapons.add(copyAndMove(mainCannon, 0, -17));
                weapons.add(copyAndMove(mainCannon, 0, 25));
                weapons.add(copyAndMove(mainCannon, 0, -56));

                weapons.add(copyAndMove(pointDefenceWeaponC, 30, -30));
                weapons.add(copyAndMove(pointDefenceWeaponC, 36, -35));
                weapons.add(copyAndMove(pointDefenceWeaponC, 24, -35));

                weapons.add(laserCannon);

                abilities.add(new TurretShield() {{
                    radius = hitSize + 112f;
                    angle = 130;
                    regen = 15f;
                    cooldown = 60f * 10f;
                    max = 30000f;
                    width = 24f;
                    drawWidth = 12f;
                    whenShooting = false;
                    chanceDeflect = -1f;
                }});

                immunities = ObjectSet.with(
                        NHStatusEffects.weak, NHStatusEffects.emp2, NHStatusEffects.emp3, NHStatusEffects.emp1,
                        NHStatusEffects.scrambler, NHStatusEffects.scannerDown, NHStatusEffects.ultFireBurn,
                        StatusEffects.melting, StatusEffects.burning, StatusEffects.shocked, StatusEffects.electrified
                );

                targetFlags = new BlockFlag[]{BlockFlag.unitAssembler, BlockFlag.turret, BlockFlag.reactor, BlockFlag.generator, null};

                health = 55000;
                speed = 0.55f;
                drag = 0.18f;
                hitSize = 65f;
                armor = 32;
                accel = 0.1f;
                rotateSpeed = 0.5f;
                buildSpeed = 2f;

                waveTrailX = 20;
                waveTrailY = -49;

                trailLength = 70;
                trailScl = 4f;
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                NHPixmap.createIcons(packer, this);
            }
        };

    }
}