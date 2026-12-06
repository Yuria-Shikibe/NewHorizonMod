package newhorizon.content.units;

import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import arc.graphics.Color;
import arc.struct.ObjectSet;
import mindustry.ai.types.BuilderAI;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.abilities.ShieldArcAbility;
import mindustry.entities.abilities.ShieldRegenFieldAbility;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.pattern.ShootAlternate;
import mindustry.entities.pattern.ShootMulti;
import mindustry.entities.pattern.ShootPattern;
import mindustry.entities.pattern.ShootSpread;
import mindustry.gen.EntityMapping;
import mindustry.gen.Sounds;
import mindustry.type.UnitType;
import mindustry.type.Weapon;
import newhorizon.NewHorizon;
import newhorizon.content.NHColor;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.content.bullets.WeaponBullets;
import newhorizon.content.NHSounds;
import newhorizon.content.NHStatusEffects;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.expand.bullets.behavior.common.MultiTrailBehavior;
import newhorizon.expand.bullets.trail.TracerTrailType;
import newhorizon.expand.units.BoostAbility;
import newhorizon.expand.units.unitType.NHUnitType;
import newhorizon.util.graphic.OptionalMultiEffect;

import static mindustry.Vars.tilePayload;

public class CoreUnitTypes {

    public static UnitType scalar, vector, martix, tensor;

    static {
        EntityMapping.nameMap.put(NewHorizon.name("scalar"), EntityMapping.map(5));
        EntityMapping.nameMap.put(NewHorizon.name("vector"), EntityMapping.map(5));
        EntityMapping.nameMap.put(NewHorizon.name("martix"), EntityMapping.map(5));
        EntityMapping.nameMap.put(NewHorizon.name("tensor"), EntityMapping.map(5));
    }

    public static void load() {
        scalar = new NHUnitType("scalar") {{
            armor = 2;
            health = 600;
            hitSize = 12f;

            drag = 0.1f;
            speed = 3.5f;
            accel = 0.5f;
            rotateSpeed = 12.5f;
            strafePenalty = 0.3f;

            lightRadius = 15f;
            lightOpacity = 0.1f;

            trailLength = 8;
            outlineRadius = 4;
            itemCapacity = 70;
            payloadCapacity = 0 * tilePayload;

            buildBeamOffset = 2f;
            buildSpeed = 2f;

            mineTier = 2;
            mineSpeed = 8f;
            engineSize = 0;

            flying = true;
            mineWalls = true;
            mineFloor = true;
            aiController = BuilderAI::new;
            engines.add(new UnitEngine(0, -5.25f, 1.85f, -90));
            abilities.add(new BoostAbility(false, 1.2f, 180f));

            weapons.add(new Weapon("scalar-pulse-cannon") {{
                x = 3f;

                reload = 60;
                recoil = 1.5f;
                inaccuracy = 5f;
                shootCone = 15f;
                rotateSpeed = 8.25f;

                top = false;
                mirror = true;
                rotate = true;
                alternate = true;

                heatColor = NHColor.lightSky;
                ejectEffect = Fx.none;
                shootSound = NHSounds.shootPulse5;

                shoot =
                        new ShootSpread() {{
                            shots = 4;
                            spread = 16f;
                        }};

                bullet = new NHBasicBulletType(4.5f, 25f) {{
                    lifetime = 28f;
                    inaccuracy = 4f;

                    width = 8f;
                    height = 20f;
                    drawSize = 120f;

                    trailWidth = 1.5f;
                    trailLength = 6;
                    trailParam = 1f;
                    trailChance = 0.1f;

                    homingPower = 0.1f;
                    homingRange = 60f;
                    homingDelay = 10f;
                    knockback = 0.75f;
                    statusDuration = 30f;

                    keepVelocity = false;

                    hitColor = NHColor.bulletFrontColor;
                    lightColor = NHColor.bulletBackColor;
                    trailColor = NHColor.bulletFrontColor;

                    frontColor = NHColor.bulletFrontColor;
                    backColor = NHColor.bulletBackColor;

                    status = StatusEffects.shocked;

                    trailEffect = FxPresets.trailToGray;
                    despawnEffect = FxBuilder.square(backColor, 18f, 2, 12f, 2);
                    hitEffect = FxBuilder.lightningHitSmall(backColor);
                    shootEffect = FxBuilder.shootLineSmall(backColor);
                    smokeEffect = Fx.shootSmallSmoke;

                    buildingDamageMultiplier = 0.05f;
                }};
            }});

            //immunities = ObjectSet.with(NHStatusEffects.scannerDown);
        }};

        vector = new NHUnitType("vector") {{
            armor = 5;
            health = 1000;
            hitSize = 15f;

            drag = 0.1f;
            speed = 4.5f;
            accel = 0.85f;
            rotateSpeed = 12.5f;
            strafePenalty = 0.3f;

            lightRadius = 18f;
            lightOpacity = 0.1f;

            trailLength = 9;
            outlineRadius = 4;
            itemCapacity = 100;
            payloadCapacity = 0 * tilePayload;

            buildBeamOffset = 3f;
            buildSpeed = 2.5f;

            mineTier = 3;
            mineSpeed = 10f;
            engineSize = 0;

            flying = true;
            mineWalls = true;
            mineFloor = true;
            aiController = BuilderAI::new;
            engines.add(new UnitEngine(0, -5.25f, 1.85f, -90));
            abilities.add(new BoostAbility(false, 1.2f, 180f));

            weapons.add(new Weapon("vector-flak-cannon") {{
                reload = 60;
                recoil = 1.5f;
                inaccuracy = 5f;
                shootCone = 15f;
                rotateSpeed = 8.25f;

                top = false;
                mirror = true;
                rotate = true;
                alternate = true;

                heatColor = NHColor.lightSky;
                ejectEffect = Fx.none;
                shootSound = NHSounds.shootFlak5;

                bullet = new NHBasicBulletType(1f, 1f, "shell") {{
                    behavior(
                            new FlakBehavior() {{
                                explodeRange = 5f;
                            }},
                            new LinearBrakeBehavior()
                    );
                    collidesGround = true;

                    speed = 5.5f;
                    damage = 80f;
                    lifetime = 35f;
                    inaccuracy = 2f;
                    splashDamage = 80;
                    splashDamageRadius = 32f;

                    width = 7f;
                    height = 7f;
                    drawSize = 40f;
                    shrinkX = 0;
                    shrinkY = 0;

                    trailWidth = 2.5f;
                    trailLength = 10;
                    trailParam = 1f;
                    trailChance = 0.1f;

                    homingPower = 0.02f;
                    homingRange = 120f;
                    homingDelay = 15f;
                    knockback = 0.75f;
                    statusDuration = 30f;

                    keepVelocity = false;
                    sprite = NewHorizon.name("circle-bolt");

                    hitColor = NHColor.bulletFrontColor;
                    lightColor = NHColor.bulletBackColor;
                    trailColor = NHColor.bulletFrontColor;

                    frontColor = NHColor.bulletFrontColor;
                    backColor = NHColor.bulletBackColor;

                    status = StatusEffects.shocked;

                    trailEffect = FxPresets.trailToGray;
                    despawnEffect = FxBuilder.square(backColor, 18f, 3, 16f, 3);
                    hitEffect =
                            new OptionalMultiEffect(
                                    FxBuilder.lineCircleOut(backColor, 32, 15, 1.2f),
                                    FxBuilder.hitSpark(backColor, 45f, 12, 30, 1, 8));
                    shootEffect = FxBuilder.shootLineSmall(backColor);
                    smokeEffect = Fx.shootSmallSmoke;
                    hitSound = Sounds.explosionMissile;

                    buildingDamageMultiplier = 0.05f;
                }};
            }});
        }};

        martix = new NHUnitType("martix") {{
            armor = 10;
            health = 1500;
            hitSize = 20f;

            drag = 0.12f;
            speed = 4.5f;
            accel = 0.85f;
            rotateSpeed = 12.5f;
            strafePenalty = 0.3f;

            lightRadius = 22f;
            lightOpacity = 0.1f;

            trailLength = 10;
            outlineRadius = 4;
            itemCapacity = 150;
            payloadCapacity = 0 * tilePayload;

            buildBeamOffset = 5f;
            buildSpeed = 3.5f;

            mineTier = 5;
            mineSpeed = 15f;
            engineSize = 0;

            flying = true;
            mineWalls = true;
            mineFloor = true;
            aiController = BuilderAI::new;
            engines.add(new UnitEngine(3, -8f, 1.85f, -90), new UnitEngine(-3, -8f, 1.85f, -90));
            abilities.add(new BoostAbility(false, 1.2f, 180f));
            abilities.add(new ShieldRegenFieldAbility(200,600,240,120));

            weapons.add(new Weapon("martix-mx-pulse-gun") {{
                x = 0f;

                reload = 45;
                recoil = 1.5f;
                inaccuracy = 1.2f;
                shootCone = 15f;
                rotateSpeed = 8.25f;

                top = false;
                mirror = false;
                rotate = true;
                alternate = true;

                heatColor = NHColor.lightSky;
                ejectEffect = Fx.none;
                shootSound = NHSounds.shootPulse3;

                shoot =
                        new ShootMulti(
                                new ShootPattern() {{
                                    shots = 3;
                                    shotDelay = 5f;
                                }},
                                new ShootAlternate() {{
                                    shots = 2;
                                    spread = 8f;
                                }});

                bullet = new NHBasicBulletType() {{
                    speed = 6.5f;
                    damage = 100f;
                    lifetime = 40f;
                    inaccuracy = 1f;

                    width = 8f;
                    height = 12f;
                    drawSize = 40f;
                    shrinkX = 0;
                    shrinkY = 0;

                    trailWidth = 2.5f;
                    trailLength = 3;
                    trailParam = 1f;
                    trailChance = 0.1f;

                    knockback = 0.75f;
                    statusDuration = 30f;

                    keepVelocity = false;

                    hitColor = NHColor.bulletFrontColor;
                    lightColor = NHColor.bulletBackColor;
                    trailColor = NHColor.bulletFrontColor;

                    frontColor = NHColor.bulletFrontColor;
                    backColor = NHColor.bulletBackColor;

                    status = StatusEffects.shocked;

                    trailEffect = FxPresets.trailToGray;
                    despawnEffect = FxBuilder.square(backColor, 18f, 3, 24f, 3);
                    hitEffect = FxBuilder.hitSpark(backColor, 45f, 8, 15, 1, 4);
                    shootEffect = FxBuilder.shootCircleSmall(backColor);
                    smokeEffect = Fx.shootSmallSmoke;

                    buildingDamageMultiplier = 0.05f;
                }};
            }});
        }};

        tensor = new NHUnitType("tensor") {{
            armor = 15;
            health = 2000;
            hitSize = 24f;

            drag = 0.12f;
            speed = 5.5f;
            accel = 0.85f;
            rotateSpeed = 14.5f;
            strafePenalty = 0.3f;

            lightRadius = 24f;
            lightOpacity = 0.1f;

            trailLength = 10;
            outlineRadius = 4;
            itemCapacity = 150;
            payloadCapacity = 0 * tilePayload;

            buildBeamOffset = 6f;
            buildSpeed = 3.5f;

            mineTier = 8;
            mineSpeed = 20f;
            engineSize = 0;

            flying = true;
            mineWalls = true;
            mineFloor = true;
            aiController = BuilderAI::new;
            engines.add(
                    new UnitEngine(4.5f, -7.2f, 2.2f, -115),
                    new UnitEngine(0, -9.8f, 2.8f, -90),
                    new UnitEngine(-4.5f, -7.2f, 2.2f, -65)
            );
            abilities.add(new BoostAbility(false, 1.5f, 180f));
            abilities.add(new ShieldRegenFieldAbility(400,1200,480,60));
            abilities.add(new ShieldArcAbility() {{
                radius = 16f;
                angle = 361;
                regen = 2.5f;
                cooldown = 120f * 10f;
                max = 1000f;
                width = 4f;
                whenShooting = false;
                chanceDeflect = -1f;
                pushUnits = false;
            }});

            weapons.add(new Weapon("martix-mx-pulse-gun") {{
                x = 5f;

                reload = 8f;
                recoil = 1.5f;
                inaccuracy = 1.2f;
                shootCone = 15f;
                rotateSpeed = 8.25f;

                top = false;
                mirror = true;
                rotate = true;
                alternate = true;

                heatColor = NHColor.lightSky;
                ejectEffect = Fx.none;
                shootSound = NHSounds.shootThermo3;

                bullet = new NHBasicBulletType() {{
                    MultiTrailBehavior trail = new MultiTrailBehavior();
                    TracerTrailType tracer = trail.tracer();
                    tracer.randRange = 3f;
                    tracer.updateSpacing = 0.2f;
                    behavior(trail);
                    speed = 6.5f;
                    damage = 60f;
                    lifetime = 45f;
                    inaccuracy = 1f;

                    width = 8f;
                    height = 15f;
                    drawSize = 40f;
                    shrinkX = 0;
                    shrinkY = 0;

                    trailWidth = 1.25f;
                    trailLength = 10;
                    trailParam = 1f;
                    trailChance = 0.1f;

                    homingPower = 0.02f;
                    homingRange = 120f;
                    homingDelay = 5f;
                    knockback = 0.75f;
                    statusDuration = 30f;

                    keepVelocity = false;

                    hitColor = NHColor.bulletFrontColor;
                    lightColor = NHColor.bulletBackColor;
                    trailColor = NHColor.bulletFrontColor;

                    frontColor = NHColor.bulletFrontColor;
                    backColor = NHColor.bulletBackColor;

                    status = StatusEffects.shocked;

                    trailEffect = FxPresets.trailToGray;
                    despawnEffect = FxBuilder.square(backColor, 18f, 3, 24f, 3);
                    hitEffect = FxBuilder.hitSpark(backColor, 45f, 8, 15, 1, 4);
                    shootEffect = FxBuilder.shootCircleSmall(backColor);
                    smokeEffect = Fx.shootSmallSmoke;

                    buildingDamageMultiplier = 0.01f;
                }};
            }});
        }};
    }
}