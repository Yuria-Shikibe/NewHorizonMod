package newhorizon.content.units;


import arc.graphics.Blending;
import arc.graphics.g2d.*;
import arc.math.geom.Position;
import arc.scene.ui.layout.Scl;
import arc.util.pooling.Pools;
import mindustry.entities.Effect;
import mindustry.gen.Fire;
import mindustry.graphics.Trail;
import mindustry.ui.Fonts;
import newhorizon.util.graphic.NHTrail;
import newhorizon.util.graphic.NHTrailPolyRenderer;
import newhorizon.util.struct.Vec2Seq;
import static arc.graphics.g2d.Draw.rect;
import static arc.graphics.g2d.Draw.*;
import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import arc.Core;
import arc.func.Cons;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Rect;
import arc.math.geom.Vec2;
import arc.scene.ui.layout.Table;
import arc.struct.IntMap;
import arc.struct.ObjectSet;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.ai.UnitCommand;
import mindustry.ai.types.BuilderAI;
import mindustry.ai.types.FlyingAI;
import mindustry.ai.types.MinerAI;
import mindustry.audio.SoundLoop;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.StatusEffects;
import mindustry.entities.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.part.DrawPart;
import mindustry.entities.part.HaloPart;
import mindustry.entities.part.RegionPart;
import mindustry.entities.part.ShapePart;
import mindustry.entities.pattern.*;
import mindustry.entities.units.WeaponMount;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.MultiPacker;
import mindustry.graphics.Pal;
import mindustry.type.StatusEffect;
import mindustry.type.UnitType;
import mindustry.type.Weapon;
import mindustry.type.weapons.PointDefenseWeapon;
import mindustry.type.weapons.RepairBeamWeapon;
import mindustry.world.meta.BlockFlag;
import mindustry.world.meta.Env;
import newhorizon.NHSetting;
import newhorizon.NewHorizon;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.expand.bullets.behavior.common.MultiTrailBehavior;
import newhorizon.expand.bullets.trail.TracerTrailType;
import newhorizon.expand.entities.UltFire;
import newhorizon.expand.units.AdaptedTimedKillUnit;
import newhorizon.expand.units.AncientEngine;
import newhorizon.expand.units.BoostAbility;
import newhorizon.expand.units.EnergyUnit;
import newhorizon.expand.units.ablility.AdaptedHealAbility;
import newhorizon.expand.units.ablility.HealFieldAbility;
import newhorizon.expand.units.ablility.ShockWaveAbility;
import newhorizon.expand.units.ablility.TurretShield;
import newhorizon.expand.units.ai.InterceptorAI;
import newhorizon.expand.units.ai.ProbeAI;
import newhorizon.expand.units.ai.SniperAI;
import newhorizon.expand.units.ai.SurroundAI;
import newhorizon.expand.units.unitEntity.NucleoidEntity;
import newhorizon.expand.units.unitEntity.PesterEntity;
import newhorizon.expand.units.unitEntity.ProbeEntity;
import newhorizon.expand.units.probe.ProbeMiningAI;
import newhorizon.expand.units.probe.ProbeMiningEntity;
import newhorizon.expand.units.probe.ProbeFactoryPart;
import newhorizon.expand.units.probe.ProbeProductionCommandAI;
import newhorizon.expand.units.probe.ProbeScannerAI;
import newhorizon.expand.units.probe.ProbeScannerEntity;
import newhorizon.expand.units.unitType.AncientUnitType;
import newhorizon.expand.units.unitType.NHUnitType;
import newhorizon.expand.units.unitType.ProbePhantomUnitType;
import newhorizon.expand.units.unitType.ProbeUnitType;
import newhorizon.expand.units.unitType.content.Destruction;
import newhorizon.util.func.NHFunc;
import newhorizon.util.func.NHInterp;
import newhorizon.util.func.NHPixmap;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.EffectWrapper;
import newhorizon.util.graphic.OptionalMultiEffect;
import newhorizon.content.bullets.TurretBullets;
import newhorizon.content.bullets.UnitBullets;
import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;
import static mindustry.Vars.*;
import arc.util.Log;
import arc.util.Nullable;
import newhorizon.content.*;
import static newhorizon.content.NHUnitTypes.*;
import static newhorizon.content.weapons.NHWeapons.*;
import newhorizon.content.bullets.WeaponBullets;

public class GroundUnitTypes {
    private static final Rand rand = new Rand();

    public static NHUnitType
            origin, thynomo,
            aliotiat,
            tarlidor,
            annihilation, sin;

    static {
        EntityMapping.nameMap.put(NewHorizon.name("origin"), EntityMapping.map(4));
        EntityMapping.nameMap.put(NewHorizon.name("thynomo"), EntityMapping.map(4));
        EntityMapping.nameMap.put(NewHorizon.name("annihilation"), EntityMapping.map(4));

        EntityMapping.nameMap.put(NewHorizon.name("aliotiat"), EntityMapping.idMap[4]);
        EntityMapping.nameMap.put(NewHorizon.name("tarlidor"), EntityMapping.idMap[4]);
        EntityMapping.nameMap.put(NewHorizon.name("sin"), EntityMapping.idMap[4]);
    }

    public static void load() {
        origin = new NHUnitType("origin") {{
            speed = 0.6f;
            hitSize = 8f;
            health = 240f;

            weapons.add(new Weapon(NewHorizon.name("origin-weapon")) {{
                x = 0f;
                y = 0f;

                shootX = 4f;
                shootY = 4.5f;
                reload = 15f;
                recoil = 1.5f;
                shake = 0.75f;
                inaccuracy = 4f;
                shootCone = 20f;
                velocityRnd = 0.15f;

                top = false;
                rotate = true;
                mirror = true;
                rotationLimit = 15f;

                shootSound = NHSounds.shootScatter1;

                shoot =
                        new ShootSpread() {{
                            shots = 3;
                            spread = 3;
                        }};

                bullet = new NHBasicBulletType(5f, 12f) {{
                    width = 5f;
                    height = 18f;
                    lifetime = 35f;

                    trailWidth = 1.2f;
                    trailLength = 4;
                    trailParam = 1f;

                    hitColor = NHColor.bulletFrontColor;
                    lightColor = NHColor.bulletBackColor;
                    trailColor = NHColor.bulletFrontColor;

                    frontColor = NHColor.bulletFrontColor;
                    backColor = NHColor.bulletBackColor;

                    shootEffect = FxBuilder.shootLine(backColor, 12, 0.85f, 3, 30);
                    despawnEffect = FxBuilder.square(hitColor, 16f, 2, 12, 2f);
                    hitEffect = FxBuilder.lightningHitSmall(backColor);
                    smokeEffect = Fx.shootSmallSmoke;
                }};
            }});
        }};

        thynomo = new NHUnitType("thynomo") {{
            speed = 0.45f;
            armor = 9f;
            hitSize = 15f;
            health = 800f;

            riseSpeed = 0.05f;
            rotateSpeed = 2.5f;
            mechLandShake = 2f;
            mechFrontSway = 0.55f;

            canBoost = true;
            boostMultiplier = 2f;

            engineOffset = 7.4f;
            engineSize = 4.25f;

            weapons.add(new Weapon(NewHorizon.name("thynomo-weapon")) {{
                x = 8f;
                y = 0f;

                shootX = 0f;
                shootY = 9.25f;
                recoil = 1.5f;
                shake = 0.75f;
                inaccuracy = 4f;
                rotationLimit = 12f;

                top = false;
                rotate = true;
                alternate = false;
                alwaysContinuous = true;

                shootStatus = StatusEffects.slow;
                shootStatusDuration = 15f;

                shootSound = NHSounds.loopLaser2;

                bullet = new ContinuousLaserBulletType(18f) {{
                    length = 80f;
                    width = 1.65f;

                    incendChance = 0.025f;
                    incendSpread = 5f;
                    incendAmount = 1;

                    shake = 3;
                    colors =
                            new Color[]{
                                NHColor.lightSkyFront
                                        .cpy()
                                        .mul(0.8f, 0.85f, 0.9f, 0.2f),
                                NHColor.lightSkyBack.cpy().mul(1f, 1f, 1f, 0.5f),
                                NHColor.lightSkyBack,
                                Color.white
                            };
                    oscScl = 0.2f;
                    oscMag = 1.25f;
                    lifetime = 15f;
                    lightColor = hitColor = NHColor.lightSkyBack;
                    hitEffect = FxPresets.lightSkyCircleSplash;
                    shootEffect = FxBuilder.square(hitColor, 22f, 4, 16, 3f);
                    smokeEffect = Fx.shootBigSmoke;

                    pierce = true;
                    pierceCap = 4;
                }};
            }});
        }};

        aliotiat = new NHUnitType("aliotiat") {
            {
                outlineColor = grayOutline;
                weapons.add(copyAndMoveAnd(posLiTurret, 10f, 3f, w -> {
                    w.shoot = new ShootPattern();
                    w.shoot.firstShotDelay = w.reload / 2;
                }), copyAndMove(posLiTurret, 10f, 3f), copyAndMove(posLiTurret, 10f, 3f), copyAndMove(posLiTurret, 6f, -2f));
                engineOffset = 10f;
                engineSize = 4.5f;
                speed = 0.35f;
                hitSize = 22f;
                health = 1200f;
                buildSpeed = 1.2f;
                armor = 5f;
                rotateSpeed = 2.8f;

                singleTarget = false;
                fallSpeed = 0.016f;
                mechStepParticles = true;
                stepShake = 0.15f;
                canBoost = true;
                mechLandShake = 6f;
                boostMultiplier = 3.5f;
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                NHPixmap.createIcons(packer, this);
                NHPixmap.outlineLegs(packer, this);
            }
        };

        tarlidor = new NHUnitType("tarlidor") {
            {
                outlineColor = grayOutline;
                abilities.add(new ShieldRegenFieldAbility(50f, 50f, 600f, 800f));
                weapons.add(new Weapon(NewHorizon.name("stiken")) {{
                    top = false;
                    shake = 3f;
                    shootY = 13f;
                    reload = 50f;

                    rotate = true;
                    rotateSpeed = 0.85f;
                    rotationLimit = 10f;

                    shoot =
                            new ShootPattern() {{
                                shots = 2;
                                shotDelay = 7f;
                            }};

                    x = 17.5f;
                    inaccuracy = 3f;
                    alternate = true;
                    ejectEffect = Fx.none;
                    recoil = 4.4f;
                    bullet =
                            new NHBasicBulletType(6.25f, 40f) {{
                                shieldDamageMultiplier = 16.25f;
                                drawSize = 500f;
                                trailLength = 18;
                                trailWidth = 3.5f;
                                spin = 2.75f;
                                despawnEffect = FxPresets.square45_6_45;
                                hitEffect = new Effect(45f, e -> {
                                    rand.setSeed(e.id);
                                    Draw.color(NHColor.lightSkyFront, NHColor.lightSkyBack, e.fin());
                                    Lines.stroke(2.5f * e.fout());
                                    DrawFunc.randLenVectors(e.id, e.fin(Interp.pow3Out), 3, 6, 21f, (x, y, fin, fout) ->
                                            Lines.square(e.x + x, e.y + y, 14 * Interp.pow3Out.apply(fin), 45));
                                });
                                lifetime = 55f;
                                pierceCap = 8;
                                width = 20f;
                                height = 44f;
                                lightColor = NHColor.lightSkyFront;
                                backColor =
                                        lightningColor =
                                                hitColor =
                                                        trailColor = NHColor.lightSkyBack;
                                shootEffect = FxBuilder.shootLineSmall(backColor);

                                frontColor = NHColor.lightSkyFront;
                                lightning = 3;
                                lightningDamage = damage / 4;
                                lightningLength = 3;
                                lightningLengthRand = 10;
                                smokeEffect = Fx.shootBigSmoke2;
                                hitShake = 4f;
                                hitSound = Sounds.beamPlasma;
                                shrinkX = shrinkY = 0.7f;
                            }};
                    shootSound = NHSounds.laser4;
                }}, new Weapon(NewHorizon.name("arc-blaster")) {{
                    top = true;
                    rotate = true;
                    shootY = 12f;
                    reload = 45f;

                    shoot =
                            new ShootHelix() {{
                                shots = 2;
                                scl = 4f;
                                shotDelay = 3.8f;
                            }};

                    rotateSpeed = 5f;
                    inaccuracy = 6f;
                    velocityRnd = 0.38f;

                    x = 8f;
                    alternate = false;
                    ejectEffect = Fx.none;
                    recoil = 1.7f;
                    bullet = UnitBullets.basicSkyFrag;
                    shootSound = Sounds.beamPlasma;
                }});

                engineOffset = 13f;
                engineSize = 6.5f;
                speed = 0.4f;
                hitSize = 20f;
                health = 7000f;
                buildSpeed = 1.8f;
                armor = 6f;
                rotateSpeed = 3.3f;
                fallSpeed = 0.016f;
                mechStepParticles = true;
                stepShake = 0.15f;
                canBoost = true;
                mechLandShake = 6f;
                boostMultiplier = 3.5f;
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                NHPixmap.createIcons(packer, this);
                NHPixmap.outlineLegs(packer, this);
            }
        };

        annihilation = new NHUnitType("annihilation") {{
            abilities.add(new ForceFieldAbility(120f, 2f, 10000f, 800f, 4, 0f));
            engineOffset = 15f;
            engineSize = 6.5f;
            speed = 0.275f;
            hitSize = 33f;
            health = 22000f;
            buildSpeed = 2.8f;
            armor = 25f;
            rotateSpeed = 1.8f;
            singleTarget = false;
            fallSpeed = 0.016f;
            mechStepParticles = true;
            stepShake = 0.5f;
            canBoost = true;
            mechLandShake = 6f;
            boostMultiplier = 3.5f;

            weapons.add(new Weapon(NewHorizon.name("large-launcher")) {{
                x = 19.5f;
                y = 0f;

                shootX = 0f;
                shootY = 16f;
                recoil = 2.5f;
                shake = 3.5f;
                reload = 40f;
                inaccuracy = 0.5f;
                shootCone = 15f;
                rotationLimit = 12f;

                top = false;
                rotate = false;
                alternate = true;
                predictTarget = false;

                shootSound = NHSounds.shootFlak6;

                shoot =
                        new ShootSpread() {
                            {
                                shots = 3;
                                shotDelay = 5f;
                                spread = 8f;
                            }

                            @Override
                            public void shoot(
                                    int totalShots,
                                    BulletHandler handler,
                                    @Nullable Runnable barrelIncrementer) {
                                for (int i = 0; i < shots; i++) {
                                    float angleOffset =
                                            (Mathf.zero(totalShots % 2) ? 1 : -1)
                                                    * (i * spread
                                                            - (shots - 1) * spread / 2f);
                                    handler.shoot(
                                            0,
                                            0,
                                            angleOffset,
                                            firstShotDelay + shotDelay * i);
                                }
                                barrelIncrementer.run();
                                    }
                        };

                bullet = new NHBasicBulletType() {{
                    MultiTrailBehavior trail = new MultiTrailBehavior();
                    TracerTrailType tracer = trail.tracer();
                    tracer.randRange = 5f;
                    tracer.updateSpacing = 0.25f;
                    behavior(trail);
                    speed = 7.5f;
                    damage = 450f;
                    lifetime = 45f;

                    width = 18f;
                    height = 18f;
                    drawSize = 40f;
                    shrinkX = 0;
                    shrinkY = 0;

                    trailWidth = 1.75f;
                    trailLength = 15;
                    trailChance = 0.75f;
                    trailRotation = true;

                    homingPower = 0.03f;
                    homingRange = 80f;
                    homingDelay = 25f;

                    knockback = 0.75f;
                    statusDuration = 30f;

                    keepVelocity = false;

                    hitColor = NHColor.bulletFrontColor;
                    lightColor = NHColor.bulletBackColor;
                    trailColor = NHColor.bulletFrontColor;

                    frontColor = NHColor.bulletFrontColor;
                    backColor = NHColor.bulletBackColor;

                    status = StatusEffects.shocked;

                    hitEffect = Fx.none;
                    trailEffect =
                            FxBuilder.trailLine_annihilation(15f, 0.75f, 15f, 18f, 15f);
                    despawnEffect = FxBuilder.shootLine(55f, 2.25f, 4, 10f);
                    shootEffect = FxBuilder.shootLine(40f, 15f);
                    smokeEffect = Fx.shootBigSmoke;

                    buildingDamageMultiplier = 0.05f;

                    fragOnHit = true;
                    fragOnDespawn = true;
                    fragBullets = 1;
                    fragRandomSpread = 0f;

                    fragBullet =
                            new ShrapnelBulletType() {{
                                lifetime = 15f;
                                width = 8f;
                                hitLarge = true;
                                length = 80;
                                damage = 300f;
                                serrationFadeOffset = 0.7f;
                                status = NHStatusEffects.ultFireBurn;
                                statusDuration = 120f;
                                fromColor = NHColor.lightSkyFront;
                                toColor = NHColor.lightSkyBack;
                                shootEffect =
                                        FxBuilder.lightningHitSmall(
                                                NHColor.lightSkyBack);
                            }};
                }};
            }});
        }};

        sin = new NHUnitType("sin") {{
            outlineColor = grayOutline;
            abilities.add(new ForceFieldAbility(128f, 25f, 30000f, 900f, 4, 0f), new StatusFieldAbility(NHStatusEffects.phased, 245f, 240f, 240f) {{
                activeEffect = FxBuilder.lineSquareOut(NHColor.lightSkyBack, 60f, 240f, 4f, 45);
                applyEffect = FxBuilder.lineSquareOut(NHColor.lightSkyBack, 30f, 45f, 1f, 45);
            }});

            drawShields = false;
            engineOffset = 18f;
            engineSize = 9f;
            speed = 0.2f;
            hitSize = 52f;
            health = 80000f;
            buildSpeed = 4f;
            armor = 80f;

            weapons.add(new Weapon(NewHorizon.name("sin-cannon")) {{
                top = false;
                rotate = true;
                rotationLimit = 13f;
                rotateSpeed = 0.75f;
                alternate = true;
                shake = 3.5f;
                shootY = 32f;
                x = 42f;
                y = -2f;
                recoil = 3.4f;
                predictTarget = true;
                shootCone = 30f;
                reload = 60f;

                parts.add(
                        new RegionPart("-shooter") {{
                            under = turretShading = true;
                            outline = true;
                            mirror = false;
                            moveY = -8f;
                            progress = PartProgress.recoil;
                        }});

                shoot =
                        new ShootPattern() {{
                            shots = 3;
                            shotDelay = 3.5f;
                        }};

                velocityRnd = 0.075f;
                inaccuracy = 6f;
                ejectEffect = Fx.none;
                bullet =
                        new NHBasicBulletType(8, 200f, NHBullets.STRIKE) {
                            {
                                trailColor =
                                        lightningColor =
                                                backColor =
                                                        lightColor = NHColor.lightSkyBack;
                                frontColor = NHColor.lightSkyFront;
                                lightning = 2;
                                lightningCone = 360;
                                lightningLengthRand = lightningLength = 8;
                                homingPower = 0;
                                scaleLife = true;
                                collides = false;

                                trailLength = 15;
                                trailWidth = 3.5f;

                                splashDamage = lightningDamage = damage;
                                splashDamageRadius = 48f;
                                lifetime = 95f;

                                width = 22f;
                                height = 35f;

                                trailEffect = FxPresets.trailToGray;
                                trailParam = 3f;
                                trailChance = 0.35f;

                                hitShake = 7f;
                                hitSound = Sounds.explosion;
                                hitEffect =
                                        FxBuilder.hitSpark(
                                                backColor, 75f, 24, 95f, 2.8f, 16);

                                smokeEffect =
                                        new OptionalMultiEffect(
                                                FxPresets.hugeSmokeGray,
                                                FxBuilder.circleSplash(
                                                        backColor, 60f, 8, 60f, 6));
                                shootEffect =
                                        FxBuilder.hitSpark(
                                                backColor, 30f, 15, 35f, 1.7f, 8);

                                despawnEffect = FxBuilder.blast(backColor, 60);

                                fragBullet = UnitBullets.basicSkyFrag;
                                fragBullets = 5;
                                fragLifeMax = 0.6f;
                                fragLifeMin = 0.2f;
                                fragVelocityMax = 0.35f;
                                fragVelocityMin = 0.074f;
                            }

                            @Override
                            public void hit(Bullet b, float x, float y) {
                                super.hit(b, x, y);
                                UltFire.createChance(b, splashDamageRadius, 0.4f);
                            }
                        };

                shootSound = Sounds.shootArtillery;
            }}, new Weapon() {{
                mirror = false;
                rotate = true;
                rotateSpeed = 25f;
                x = 0;
                y = 12f;
                recoil = 2.7f;
                shootY = 7f;
                shootCone = 40f;
                velocityRnd = 0.075f;
                reload = 150f;
                xRand = 18f;

                shoot =
                        new ShootSine() {{
                            shots = 12;
                            shotDelay = 4f;
                        }};

                inaccuracy = 5f;
                ejectEffect = Fx.none;
                bullet = UnitBullets.sin_annMissile;
                shootSound = NHSounds.launch;
            }});

            weapons.add(copyAndMove(multipleLauncher, 26, -12.5f));

            weapons.add((copyAnd(
                    laserCannon,
                    w -> {
                        w.mirror = false;
                        w.x = 0;
                        w.y = 14;
                    })));

            weapons.add(copyAndMove(pointDefenceWeaponC, 22, 18f));
            weapons.add(copyAndMove(pointDefenceWeaponC, 25, 2));

            immunities.addAll(
                    NHStatusEffects.scannerDown, NHStatusEffects.weak, NHStatusEffects.ultFireBurn,
                    NHStatusEffects.emp1, NHStatusEffects.emp2, NHStatusEffects.emp3, NHStatusEffects.scrambler,
                    StatusEffects.disarmed, StatusEffects.melting, StatusEffects.burning, StatusEffects.wet,
                    StatusEffects.shocked, StatusEffects.tarred, StatusEffects.muddy, StatusEffects.slow,
                    StatusEffects.disarmed
            );

            groundLayer = Layer.legUnit + 0.1f;

            mechLandShake = 12f;
            stepShake = 5f;

            rotateSpeed = 1f;
            fallSpeed = 0.03f;
            mechStepParticles = true;
            canDrown = false;
            mechFrontSway = 2.2f;
            mechSideSway = 0.8f;
            canBoost = true;
            boostMultiplier = 2.5f;
//			@Override public void createIcons(MultiPacker packer){super.createIcons(packer); NHPixmap.createIcons(packer, this); NHPixmap.outlineLegs(packer, this);}
        }};

    }
}