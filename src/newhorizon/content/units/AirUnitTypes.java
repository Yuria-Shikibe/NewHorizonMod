package newhorizon.content.units;


import arc.graphics.Blending;
import arc.graphics.g2d.*;
import arc.math.Rand;
import arc.math.geom.Position;
import arc.math.geom.Rect;
import arc.math.geom.Vec2;
import arc.scene.ui.layout.Scl;
import arc.struct.Seq;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.gen.Fire;
import mindustry.graphics.Trail;
import mindustry.type.UnitType;
import mindustry.ui.Fonts;
import newhorizon.util.func.NHFunc;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.NHTrail;
import newhorizon.util.graphic.NHTrailPolyRenderer;
import newhorizon.util.struct.Vec2Seq;
import static arc.graphics.g2d.Draw.rect;
import static arc.graphics.g2d.Draw.*;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;
import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import static newhorizon.content.NHUnitTypes.*;
import static newhorizon.content.weapons.NHWeapons.*;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.struct.ObjectSet;
import arc.util.Time;
import arc.util.Tmp;

import arc.math.Angles;
import arc.math.Interp;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.part.RegionPart;
import mindustry.entities.part.ShapePart;
import mindustry.entities.pattern.*;
import mindustry.gen.*;
import mindustry.graphics.Layer;
import mindustry.type.Weapon;
import mindustry.type.weapons.PointDefenseWeapon;
import mindustry.type.weapons.RepairBeamWeapon;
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
import newhorizon.util.func.NHInterp;import mindustry.ai.UnitCommand;
import mindustry.ai.types.BuilderAI;
import mindustry.ai.types.FlyingAI;
import mindustry.ai.types.MinerAI;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.StatusEffects;
import mindustry.entities.Effect;
import mindustry.entities.abilities.Ability;
import mindustry.entities.abilities.EnergyFieldAbility;
import mindustry.entities.abilities.ForceFieldAbility;
import mindustry.entities.abilities.MoveLightningAbility;
import mindustry.entities.abilities.RepairFieldAbility;
import mindustry.entities.abilities.ShieldArcAbility;
import mindustry.gen.EntityMapping;
import mindustry.gen.Mechc;
import mindustry.gen.Payloadc;
import mindustry.gen.Sounds;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.MultiPacker;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.type.StatusEffect;
import mindustry.world.meta.BlockFlag;

import newhorizon.NewHorizon;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.content.NHColor;
import newhorizon.content.NHContent;
import newhorizon.NHSetting;
import newhorizon.content.NHBullets;
import newhorizon.content.NHItems;
import newhorizon.content.NHSounds;
import newhorizon.content.NHStatusEffects;
import newhorizon.content.weapons.AirWeapons;
import newhorizon.content.weapons.special.CollapserLaserWeapon;
import newhorizon.content.weapons.special.GuardianWeapon;
import newhorizon.expand.units.BoostAbility;
import newhorizon.expand.units.EnergyUnit;
import newhorizon.expand.units.ablility.HealFieldAbility;
import newhorizon.expand.units.ai.InterceptorAI;
import newhorizon.expand.units.ai.SniperAI;
import newhorizon.expand.units.ai.SurroundAI;
import newhorizon.expand.units.unitType.NHUnitType;
import newhorizon.expand.units.unitType.content.Destruction;
import newhorizon.util.func.NHPixmap;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.OptionalMultiEffect;
import newhorizon.content.bullets.TurretBullets;
import newhorizon.content.bullets.UnitBullets;
import newhorizon.content.bullets.WeaponBullets;

public class AirUnitTypes {
    public static NHUnitType
            // Basic
            sharp, branch,
            // Primary
            assaulter, apparition, warper, rhino, gather,
            // Standard
            naxos, striker,
            // Hyper
            destruction, longinus, saviour, hurricane, anvil, collapser, guardian;

    public static void load() {
        sharp = new NHUnitType("sharp") {
            {
                outlineColor = grayOutline;
                constructor = EntityMapping.map(3);
                itemCapacity = 15;
                health = 140f;
                armor = 1f;
                engineOffset = 10f;
                engineSize = 2.8f;
                speed = 1.5f;
                flying = true;
                accel = 0.08f;
                drag = 0.02f;
                baseRotateSpeed = 1.5f;
                rotateSpeed = 2.5f;
                hitSize = 10f;
                singleTarget = true;
                maxRange = 140f;
                weapons.add(new Weapon() {{
                    top = false;
                    rotate = false;
                    alternate = false;
                    mirror = false;
                    x = 0f;
                    y = 0f;
                    reload = 45f;
                    shoot =
                            new ShootHelix() {{
                                shots = 4;
                                shotDelay = 5f;
                            }};
                    inaccuracy = 5f;
                    ejectEffect = Fx.none;
                    velocityRnd = 0.125f;
                    shake = 2f;
                    bullet = new NHBasicBulletType(3.5f, 6f) {{
                        trailWidth = 1f;
                        trailLength = 10;
                        drawSize = 200f;

                        homingPower = 0.1f;
                        homingRange = 120f;
                        width = 5f;
                        height = 25f;
                        keepVelocity = true;
                        knockback = 0.75f;
                        trailColor =
                                backColor =
                                        lightColor =
                                                lightningColor =
                                                        hitColor = NHColor.lightSkyBack;
                        frontColor = backColor.cpy().lerp(Color.white, 0.45f);
                        trailChance = 0.1f;
                        trailParam = 1f;
                        trailEffect = FxPresets.trailToGray;
                        despawnEffect = FxBuilder.square(backColor, 18f, 2, 12f, 2);
                        hitEffect = FxBuilder.lightningHitSmall(backColor);
                        shootEffect = FxBuilder.shootLineSmall(backColor);
                        smokeEffect = Fx.shootBigSmoke2;
                    }};
                    shootSound = NHSounds.shootThermo4;
                }});
            }

            @Override
            public void createIcons(MultiPacker multiPacker) {
                super.createIcons(multiPacker);
                NHPixmap.createIcons(multiPacker, this);
            }
        };

        branch = new NHUnitType("branch") {
            {
                outlineColor = grayOutline;
                constructor = EntityMapping.map(3);
                weapons.add(new Weapon() {{
                    top = false;
                    rotate = true;
                    alternate = true;
                    mirror = false;
                    shoot =
                            new ShootPattern() {{
                                shotDelay = 3f;
                                shots = 5;
                            }};
                    x = 0f;
                    y = -10f;
                    reload = 45f;
                    inaccuracy = 4f;
                    ejectEffect = Fx.none;
                    bullet = new NHBasicBulletType(2.55f, 15, "shell") {{
                        FlakBehavior flak = new FlakBehavior();
                        behavior(flak);

                        collidesGround = true;
                        sprite = NHBullets.CIRCLE_BOLT;

                        trailLength = 15;
                        trailWidth = 3f;

                        weaveMag = 4f;
                        weaveScale = 4f;

                        splashDamageRadius = 20f;
                        flak.explodeRange = splashDamageRadius / 1.5f;
                        splashDamage = damage;

                        homingDelay = 5f;
                        homingPower = 0.005f;
                        homingRange = 80f;

                        lifetime = 60f;
                        shrinkX = shrinkY = 0;
                        backColor =
                                lightningColor =
                                        hitColor =
                                                lightColor =
                                                        trailColor = NHColor.lightSkyBack;
                        frontColor = backColor.cpy().lerp(Color.white, 0.55f);
                        width = height = 8f;
                        smokeEffect = Fx.shootBigSmoke;
                        shootEffect = FxBuilder.shootCircleSmall(backColor);
                        hitEffect = FxBuilder.lightningHitSmall(backColor);
                        despawnEffect = FxBuilder.shootCircleSmall(backColor);
                    }};
                    shootSound = Sounds.shootMissile;
                }});
                engineOffset = 9f;
                engineSize = 3f;
                speed = 2.4f;
                accel = 0.06f;
                drag = 0.035f;
                hitSize = 14f;
                health = 460f;
                buildSpeed = 0.5f;
                baseRotateSpeed = 1.5f;
                rotateSpeed = 2.5f;
                armor = 3.5f;
                flying = true;
            }

            @Override
            public void createIcons(MultiPacker multiPacker) {
                super.createIcons(multiPacker);
                NHPixmap.createIcons(multiPacker, this);
            }
        };

        assaulter = new NHUnitType("assaulter") {
            {
                constructor = EntityMapping.map(3);
                itemCapacity = 10;
                hitSize = 16f;
                armor = 8f;
                health = 220f;
                speed = 3f;
                rotateSpeed = 2.75f;
                accel = 0.075f;
                drag = 0.035f;
                flying = true;
                engineOffset = 12f;
                engineSize = 3f;
                buildSpeed = 0f;
                abilities.add(new BoostAbility(false, 1.5f, 15f));
                maxRange = 148f;
                range = 148f;
                targetFlags =
                        new BlockFlag[]{
                            BlockFlag.turret,
                            BlockFlag.factory,
                            BlockFlag.reactor,
                            BlockFlag.generator,
                            BlockFlag.core,
                            null
                        };
                weapons.add(new Weapon() {{
                    reload = 155;
                    shoot =
                            new ShootPattern() {{
                                firstShotDelay = 120f;
                            }};
                    shootStatus = NHStatusEffects.stronghold;
                    shootStatusDuration = 680f;
                    x = y = 0f;
                    shootY = 15f;
                    continuous = parentizeEffects = true;
                    mirror = alternate = false;
                    shootCone = 5f;
                    chargeSound = Sounds.chargeCorvus;
                    shootSound = Sounds.shootLaser;
                    bullet =
                            new NHLaserBulletType(200f) {
                                {
                                    chargeEffect = new Effect(120f, e -> {
                                        Draw.color(NHColor.thurmixRed);
                                        float p = NHInterp.upThenFastDown.apply(e.fin());
                                        Lines.stroke(p * 2f);
                                        Lines.circle(e.x, e.y, 45 * p);
                                        Lines.spikes(e.x, e.y, (65 - e.fin() * 45) * p, (e.fin() * 26 + 3) * p, 4, 45 + e.rotation);

                                        Lines.stroke(e.finpow() * 3f);
                                        Lines.circle(e.x, e.y, 72 * e.fout(Interp.pow5Out));

                                        Fill.circle(e.x, e.y, 6 * e.fin());
                                        Draw.color(NHColor.thurmixRedLight);
                                        Fill.circle(e.x, e.y, 3.5f * e.fin());
                                    }).followParent(true);

                                    colors =
                                            new Color[]{
                                                NHColor.thurmixRed
                                                        .cpy()
                                                        .mul(1f, 1f, 1f, 0.3f),
                                                NHColor.thurmixRed,
                                                Color.white
                                            };
                                    length = 180f;
                                    width = 18f;
                                    lengthFalloff = 0.6f;
                                    sideLength = 90f;
                                    sideWidth = 1.35f;
                                    sideAngle = 40f;
                                    lightningSpacing = 40f;
                                    lightningLength = 2;
                                    lightningDelay = 1.1f;
                                    lightningLengthRand = 10;
                                    lightningDamage = damage / 5f;
                                    lightningAngleRand = 40f;
                                    hitColor = lightningColor = NHColor.thurmixRed;
                                    smokeEffect = shootEffect = Fx.none;
                                    hitEffect =
                                            FxBuilder.hitLaser_assaulter(NHColor.thurmixRed);
                                    lifetime = 30f;
                                    status = NHStatusEffects.weak;
                                    statusDuration = 60f;
                                    killShooter = true;
                                    keepVelocity = false;
                                }

                                @Override
                                public void init(Bullet b) {
                                    super.init(b);

                                    if (killShooter && b.owner() instanceof Healthc) {
                                        ((Healthc) b.owner()).kill();
                                    }
                                }
                            };
                }});
            }

            @Override
            public void createIcons(MultiPacker multiPacker) {
                super.createIcons(multiPacker);
                NHPixmap.createIcons(multiPacker, this);
            }
        };

        apparition = new NHUnitType("apparition") {{
            armor = 5f;
            health = 3200f;
            hitSize = 24f;
            drag = 0.15f;
            speed = 3.5f;
            accel = 0.5f;
            rotateSpeed = 12.5f;
            strafePenalty = 0.3f;
            lightRadius = 15f;
            lightOpacity = 0.1f;
            trailLength = 8;
            outlineRadius = 4;
            itemCapacity = 70;
            payloadCapacity = 128f;
            engineSize = 0f;
            flying = true;
            mineWalls = true;
            mineFloor = true;
            aiController = FlyingAI::new;
            engines.add(
                    new UnitEngine(5f, -14.75f, 2.25f, -90f),
                    new UnitEngine(-5f, -14.75f, 2.25f, -90f),
                    new UnitEngine(0f, -15.75f, 3.85f, -90f));
            weapons.add(new Weapon(NewHorizon.name("apparition-laser-weapon")) {{
                x = 0f;
                y = 0f;

                shootX = 4.5f;
                shootY = 12f;

                reload = 60;
                recoil = 1.5f;
                inaccuracy = 5f;
                shootCone = 15f;

                top = false;
                mirror = true;
                rotate = false;
                alternate = true;

                heatColor = NHColor.lightSky;
                shootSound = NHSounds.shootBlaster3;

                shoot =
                        new ShootMulti(
                                new ShootPattern() {{
                                    shots = 8;
                                    shotDelay = 3f;
                                }},
                                new ShootPattern() {{
                                    shots = 2;
                                }});

                bullet = new NHBasicBulletType() {
                    {
                        MultiTrailBehavior trail = new MultiTrailBehavior();
                        TracerTrailType tracer = trail.tracer();
                        tracer.randRange = 3f;
                        tracer.updateSpacing = 0.2f;
                        behavior(trail);
                        speed = 8.5f;
                        damage = 80f;
                        lifetime = 45f;
                        inaccuracy = 15f;

                        width = 12f;
                        height = 20f;
                        drawSize = 120f;
                        trailWidth = 1.2f;
                        trailLength = 8;
                        trailParam = 1f;
                        trailChance = 0.1f;

                        followAimSpeed = 8f;

                        homingPower = 0.3f;
                        homingRange = 60f;
                        homingDelay = 20f;
                        knockback = 0.75f;
                        statusDuration = 30f;

                        keepVelocity = false;

                        hitColor = NHColor.thurmixRed;
                        lightColor = NHColor.thurmixRed;
                        trailColor = NHColor.thurmixRed;

                        backColor = NHColor.thurmixRed;
                        frontColor = Color.white;

                        status = StatusEffects.shocked;

                        trailEffect = FxPresets.trailToGray;
                        despawnEffect = FxBuilder.square(backColor, 18f, 2, 12f, 2);
                        hitEffect = FxBuilder.lightningHitSmall(backColor);
                        shootEffect = FxBuilder.shootLineSmall(backColor);
                        smokeEffect = Fx.shootSmallSmoke;

                        buildingDamageMultiplier = 0.05f;
                    }

                    public void updateHoming(Bullet b) {
                        if (homingPower > 0.0001f && b.time >= homingDelay) {
                            float realAimX = b.aimX < 0 ? b.x : b.aimX;
                            float realAimY = b.aimY < 0 ? b.y : b.aimY;

                            Teamc target;
                            // home in on allies if possible
                            if (heals()) {
                                target =
                                        Units.closestTarget(
                                                null,
                                                realAimX,
                                                realAimY,
                                                homingRange,
                                                e ->
                                                        e.checkTarget(
                                                                        collidesAir,
                                                                        collidesGround)
                                                                && e.team != b.team
                                                                && !b.hasCollided(e.id),
                                                t ->
                                                        collidesGround
                                                                && (t.team != b.team
                                                                        || t.damaged())
                                                                && !b.hasCollided(t.id));
                            } else {
                                if (b.aimTile != null
                                        && b.aimTile.build != null
                                        && b.aimTile.build.team != b.team
                                        && collidesGround
                                        && !b.hasCollided(b.aimTile.build.id)) {
                                    target = b.aimTile.build;
                                        } else {
                                    target =
                                            Units.closestTarget(
                                                    b.team,
                                                    realAimX,
                                                    realAimY,
                                                    homingRange,
                                                    e ->
                                                            e != null
                                                                    && e.checkTarget(
                                                                            collidesAir,
                                                                            collidesGround)
                                                                    && !b.hasCollided(e.id),
                                                    t ->
                                                            t != null
                                                                    && collidesGround
                                                                    && !b.hasCollided(
                                                                            t.id));
                                        }
                            }

                            if (target != null) {
                                b.vel.setAngle(
                                        Angles.moveToward(
                                                b.rotation(),
                                                b.angleTo(target),
                                                homingPower * Time.delta * 50f));
                            } else {
                                if (followAimSpeed > 0f && b.shooter instanceof Unit u) {
                                    float angle = b.angleTo(u.aimX, u.aimY);
                                    b.vel.setAngle(
                                            Angles.moveToward(
                                                    b.vel.angle(),
                                                    angle,
                                                    followAimSpeed * Time.delta));
                                }
                            }
                        }
                    }
                };
            }});
        }
        };

        warper = new NHUnitType("warper") {
            {
                outlineColor = grayOutline;
                aiController = SurroundAI::new;
                constructor = EntityMapping.map(3);
                weapons.add(new Weapon() {{
                    top = false;
                    rotate = true;
                    alternate = true;
                    mirror = false;
                    x = 0f;
                    y = -10f;
                    reload = 6f;
                    inaccuracy = 3f;
                    ejectEffect = Fx.none;
                    bullet = UnitBullets.warper_bolt;
                    shootSound = NHSounds.shootBlaster1;
                }});
                abilities.add(
                        new MoveLightningAbility(
                                10f, 16, 0.2f, 12f, 4f, 6f, NHColor.lightSkyBack));
                targetAir = false;
                maxRange = 200f;
                engineOffset = 14f;
                engineSize = 4f;
                speed = 5f;
                accel = 0.04f;
                drag = 0.0075f;
                circleTarget = true;
                hitSize = 14f;
                health = 1000f;
                baseRotateSpeed = 1.5f;
                rotateSpeed = 2.5f;
                armor = 3.5f;
                flying = true;
            }

            @Override
            public void createIcons(MultiPacker multiPacker) {
                super.createIcons(multiPacker);
                NHPixmap.createIcons(multiPacker, this);
            }
        };

        rhino = new NHUnitType("rhino") {
            {
                outlineColor = grayOutline;
                immunities =
                        ObjectSet.with(
                                new StatusEffect[]{
                                    NHStatusEffects.ultFireBurn,
                                    NHStatusEffects.emp1,
                                    NHStatusEffects.emp2,
                                    StatusEffects.shocked,
                                    StatusEffects.burning,
                                    StatusEffects.melting,
                                    StatusEffects.electrified,
                                    StatusEffects.wet,
                                    StatusEffects.slow,
                                    StatusEffects.blasted
                                });
                aiController = BuilderAI::new;
                defaultCommand = UnitCommand.rebuildCommand;
                constructor = EntityMapping.map(3);
                abilities.add(new BoostAbility());
                weapons.add(new RepairBeamWeapon("point-defense-mount") {{
                    y = -8.5f;
                    x = 0;
                    shootY = 4f;
                    mirror = false;
                    beamWidth = 0.7f;
                    repairSpeed = 1f;

                    bullet =
                            new BulletType() {{
                                maxRange = 120f;
                            }};
                }});
                armor = 12f;
                buildBeamOffset = 6f;
                buildSpeed = 5f;
                hitSize = 20f;
                flying = true;
                drag = 0.06f;
                accel = 0.12f;
                itemCapacity = 200;
                speed = 1f;
                health = 3000f;
                engineSize = 3.4f;
                engineOffset = 10.5f;
                isEnemy = false;
                lowAltitude = true;
            }

            @Override
            public void createIcons(MultiPacker multiPacker) {
                super.createIcons(multiPacker);
                NHPixmap.createIcons(multiPacker, this);
            }
        };

        gather = new NHUnitType("gather") {
            {
                outlineColor = grayOutline;
                aiController = MinerAI::new;
                defaultCommand = UnitCommand.mineCommand;
                constructor = EntityMapping.map(3);
                immunities =
                        ObjectSet.with(
                                new StatusEffect[]{
                                    NHStatusEffects.ultFireBurn,
                                    NHStatusEffects.emp1,
                                    NHStatusEffects.emp2,
                                    StatusEffects.shocked,
                                    StatusEffects.burning,
                                    StatusEffects.melting,
                                    StatusEffects.electrified,
                                    StatusEffects.wet,
                                    StatusEffects.slow,
                                    StatusEffects.blasted
                                });
                weapons.add(new RepairBeamWeapon("repair-beam-weapon-center") {{
                    y = -6.5f;
                    x = 0;
                    shootY = 6f;
                    mirror = false;
                    beamWidth = 0.7f;
                    repairSpeed = 0.6f;

                    bullet =
                            new BulletType() {{
                                maxRange = 120f;
                            }};
                }});
                armor = 12f;
                hitSize = 16f;
                flying = true;
                drag = 0.06f;
                accel = 0.12f;
                itemCapacity = 120;
                speed = 1.2f;
                health = 1200f;
                engineSize = 3.4f;
                engineOffset = 9.2f;
                range = 80f;
                isEnemy = false;
                mineTier = 8;
                mineSpeed = 10f;
                lowAltitude = true;
                mineItems.addAll(
                        new Item[]{NHItems.zeta, Items.beryllium, Items.tungsten});
            }

            @Override
            public void createIcons(MultiPacker multiPacker) {
                super.createIcons(multiPacker);
                NHPixmap.createIcons(multiPacker, this);
                NHPixmap.outlineLegs(multiPacker, this);
            }
        };

        naxos = new NHUnitType("naxos") {
            {
                outlineColor = grayOutline;
                constructor = EntityMapping.map(3);
                health = 8500f;
                speed = 3f;
                accel = 0.75f;
                drag = 0.015f;
                flying = true;
                targetAir = true;
                targetGround = false;
                circleTarget = true;
                hitSize = 16f;
                armor = 40f;
                engineOffset = 12.5f;
                engineSize = 5f;
                rotateSpeed = 4.75f;
                lowAltitude = false;
                aiController = InterceptorAI::new;
                for (int n : Mathf.signs) {
                    engines.add(new UnitEngine(n * 14.25f, -14.5f, 3f, (-90 + n * 15)));
                }
                abilities.add(new BoostAbility(2.25f, 160f));
                weapons.add(new Weapon(NewHorizon.name("impulse-side")) {{
                    mirror = alternate = true;
                    top = rotate = false;
                    reload = 45f;

                    inaccuracy = 5f;

                    x = -10.5f;
                    y = -2f;
                    shootY = 6f;
                    shootX = 1;

                    shootCone = 30f;

                    shoot =
                            new ShootPattern() {{
                                shots = 3;
                                shotDelay = 8f;
                            }};

                    shootSound = NHSounds.laser5;

                    bullet = new NHBasicBulletType() {{
                                trailLength = 20;
                                trailWidth = 2.5f;
                                trailColor =
                                        lightColor =
                                                lightningColor =
                                                        backColor = hitColor = NHColor.lightSkyBack;
                                frontColor = NHColor.lightSkyFront;

                                speed = 7f;
                                damage = 200f;
                                sprite = "missile-large";

                                // tracers = 1;
                                // tracerUpdateSpacing *= 2.25f;
                                // tracerRandX *= 0.75f;

                                // hitBlinkTrail = false;

                                width = 10f;
                                height = 30f;

                                weaveScale = 7f;
                                weaveMag = 0.8f;

                                homingDelay = 8f;
                                homingPower = 0.7f;
                                homingRange = 200f;

                                splashDamageRadius = 60f;
                                splashDamage = damage / 2;

                                shootEffect = FxBuilder.shootCircleSmall(backColor);
                                smokeEffect = Fx.shootBigSmoke;
                                hitEffect = FxBuilder.blast(backColor, splashDamageRadius);
                                despawnEffect = FxPresets.hitSparkLarge;
                                despawnShake = hitShake = 5f;

                                collidesAir = collides = true;
                                collidesGround = collidesTiles = false;
                    }};
                }}, new Weapon() {{
                    reload = 180f;
                    shootSound = Sounds.beamPlasma;
                    x = 0;
                    continuous = true;
                    top = alternate = rotate = mirror = false;
                    minShootVelocity = 2f;

                    shootStatus = NHStatusEffects.invincible;
                    shootStatusDuration = 360f;

                    bullet =
                            new BulletType() {
                                {
                                    impact = true;
                                    keepVelocity = false;
                                    collides = false;
                                    pierce = true;
                                    hittable = false;
                                    absorbable = false;

                                    pierceArmor = true;

                                    collidesAir = true;
                                    collidesGround = collidesTiles = false;

                                    damage = 100f;
                                    lightning = 1;
                                    lightningDamage = damage / 4f;
                                    lightningLength = 10;
                                    lightningLengthRand = 15;

                                    knockback = 30f;

                                    lifetime = 360f;

                                    status = StatusEffects.melting;
                                    statusDuration = 60f;
                                    maxRange = 80f;
                                    speed = 0.0001f;

                                    lightColor =
                                            lightningColor =
                                                    trailColor =
                                                            hitColor = NHColor.lightSkyBack;
                                    hitEffect = FxBuilder.square(hitColor, 30f, 3, 80f, 5f);
                                    despawnEffect = Fx.none;
                                    shootEffect =
                                            FxBuilder.instShoot(
                                                    hitColor, NHColor.lightSkyFront);
                                    smokeEffect = FxBuilder.square(hitColor, 45f, 5, 60f, 5f);
                                }

                                @Override
                                public float continuousDamage() {
                                    return damage / 5f * 60f;
                                }

                                @Override
                                public float estimateDPS() {
                                    // assume firing maxTimer is about 100 by default, may not
                                    // be
                                    // accurate there's no way of knowing in this method
                                    // assume it pierces 3 blocks/units
                                    return damage * 100f / 5f * 3f;
                                }

                                @Override
                                public void hit(Bullet b, float x, float y) {
                                    super.hit(b, x, y);

                                    if (b.owner instanceof Healthc)
                                        ((Healthc) b.owner).heal(b.damage / 3);
                                }

                                @Override
                                public void update(Bullet b) {

                                    // damage every 5 ticks
                                    if (b.timer(1, 5f)) {
                                        Damage.collideLine(
                                                b,
                                                b.team,
                                                b.x,
                                                b.y,
                                                b.rotation(),
                                                maxRange,
                                                true,
                                                false);
                                    }

                                    if (shake > 0) {
                                        Effect.shake(shake, shake, b);
                                    }
                                }

                                @Override
                                public void draw(Bullet b) {
                                    float f =
                                            Mathf.curve(b.fin(), 0, 0.015f)
                                                    * Mathf.curve(b.fout(), 0, 0.025f);
                                    float sine = 1 + Mathf.absin(0.7f, 0.075f);
                                    float stroke = 6f;
                                    float offset = 8f;
                                    float rot = b.rotation();
                                    Draw.color(hitColor);
                                    Tmp.v1.trns(rot, 0, stroke).scl(f * sine);
                                    Tmp.v2.trns(rot, 0, stroke + stroke).scl(f * sine);
                                    Tmp.v3.trns(rot, maxRange).scl(f);
                                    for (int i : Mathf.signs) {
                                        Fill.tri(
                                                b.x + Tmp.v1.x * i, b.y + Tmp.v1.y * i,
                                                b.x + Tmp.v2.x * i, b.y + Tmp.v2.y * i,
                                                b.x + Tmp.v3.x, b.y + Tmp.v3.y);
                                    }
                                    Draw.reset();
                                }
                            };
                }});
                targetFlags = new BlockFlag[]{null};
                buildBeamOffset = 15f;
            }

            @Override
            public void createIcons(MultiPacker multiPacker) {
                super.createIcons(multiPacker);
                NHPixmap.createIcons(multiPacker, this);
            }
        };

        striker = new NHUnitType("striker") {
            {
                outlineColor = OColor;
                aiController = SniperAI::new;
                targetFlags =
                        new BlockFlag[]{
                            BlockFlag.reactor, BlockFlag.turret, BlockFlag.generator, null
                        };
                weapons.add(new Weapon("striker-weapon") {{
                    mirror = false;
                    rotate = false;
                    continuous = true;
                    alternate = false;
                    shake = 4f;
                    heatColor = NHColor.lightSkyBack;
                    shootY = 13f;
                    reload = 420f;
                    // shots = 1;
                    x = y = 0f;
                    predictTarget = false;
                    bullet = new NHLaserBulletType(400) {{
                        length = 480f;
                        hitSize = 16f;
                        lifetime = 60;
                    }};
                    chargeSound = Sounds.none;
                    shootSound = Sounds.shootLancer;
                    shootStatus = StatusEffects.slow;
                    shootStatusDuration = bullet.lifetime + 60f;
                }}, new Weapon(NewHorizon.name("anti-air-pulse-laser")) {{
                    shake = 0f;
                    shoot = new ShootPattern() {{
                        shots = 2;
                        shotDelay = 6f;
                    }
                    };
                    rotate = top = true;
                    heatColor = NHColor.lightSkyBack;
                    shootSound = NHSounds.laser5;
                    shootY = 3f;
                    recoil = 2f;
                    x = 9.5f;
                    y = -7f;
                    reload = 25;
                    autoTarget = true;
                    controllable = predictTarget = false;
                    BasicBulletType b = (BasicBulletType) UnitBullets.basicSkyFrag;
                    b.width *= 0.75f;
                    b.height *= 0.75f;
                    b.damage *= 0.75f;
                    b.trailWidth *= 0.75f;
                    bullet = b;
                }
                });
                weapons.add(new Weapon(NewHorizon.name("striker") + "-missile") {{
                    reload = 240f;
                    // xRand = 10f;
                    // shootY = 75f;

                    showStatSprite = false;
                    layerOffset = 0.002f;

                    shoot =
                            new ShootMulti(
                                    new ShootBarrel() {{
                                        shots = 3;
                                        barrels =
                                                new float[]{
                                                    -6, 0, 0,
                                                    8, 0, 0,
                                                    24, 0, 0,
                                                };
                                    }},
                                    new ShootPattern() {{
                                        shots = 5;
                                        shotDelay = 4.5f;
                                    }});

                    velocityRnd = 0.05f;
                    shootSound = NHSounds.launch;

                    bullet =
                            new NHBasicBulletType(4.6f, 80f) {
                                {
                                    behavior(new AccelBehavior(3f, 11f, 0.1f, 0.6f));

                                    sprite = NHBullets.MISSILE_LARGE;
                                    width = 6f;
                                    height = 16f;
                                    // shrinkY = 0f;

                                    backColor =
                                            hitColor =
                                                    lightColor =
                                                            lightningColor =
                                                                    NHColor.lightSkyBack;
                                    trailColor = Color.gray;
                                    frontColor = NHColor.lightSky;
                                    homingPower = 0.08f;
                                    homingDelay = 5f;
                                    lifetime = 60f;
                                    hitEffect = FxBuilder.instHit(backColor, 2, 30f);
                                    despawnEffect = FxBuilder.shootCircleSmall(backColor);

                                    lightning = 1;
                                    lightningLengthRand = 2;
                                    lightningLength = 5;
                                    lightningDamage = 20;

                                    smokeEffect = Fx.shootPyraFlame;
                                    shootEffect = FxPresets.hugeSmokeGray;

                                    if (NHSetting.enableDetails()) {
                                        trailColor = NHColor.trail;
                                        trailWidth = 2f;
                                        trailLength = 12;
                                    }
                                }

                                @Override
                                public void updateHoming(Bullet b) {
                                    if (b.time >= this.homingDelay) {
                                        if (b.owner instanceof Unit u) {
                                            if (u.isPlayer()) {
                                                Player p = u.getPlayer();
                                                b.vel.setAngle(
                                                        Angles.moveToward(
                                                                b.rotation(),
                                                                b.angleTo(p.mouseX, p.mouseY),
                                                                homingPower
                                                                        * Time.delta
                                                                        * 50f));
                                            } else super.updateHoming(b);
                                        } else super.updateHoming(b);
                                    }
                                }
                            };

                    minWarmup = 0.9f;
                    shootWarmupSpeed /= 3f;

                    shootCone = 360;
                    baseRotation = 90;
                    recoil = 2f;
                    mirror = true;
                    alternate = true;
                    rotate = false;
                    /*parts.add(new RegionPart("-cooler") {{
                        under = outline = true;
                        rotation = -90;
                        y = 49.5f;
                        x = -69.5f;
                        moveY = -7f;
                        progress = PartProgress.warmup;
                    }}, new RegionPart("-silo") {{
                        under = outline = true;
                        rotation = -90;
                        y = 62.5f;
                        x = -78.75f;
                    }});*/
                }});
                constructor = EntityMapping.map(3);
                lowAltitude = true;
                health = 9500f;
                speed = 0.8f;
                accel = 0.02f;
                drag = 0.025f;
                flying = true;
                hitSize = 30f;
                armor = 40f;
                engineOffset = 28.5f;
                engineSize = 6f;
                rotateSpeed = 1.35f;
            }

            @Override
            public void createIcons(MultiPacker multiPacker) {
                super.createIcons(multiPacker);
                NHPixmap.createIcons(multiPacker, this);
            }
        };
        destruction = new Destruction();
        longinus = new NHUnitType("longinus") {
            {
                outlineColor = grayOutline;
                aiController = SniperAI::new;
                constructor = EntityMapping.map(3);
                fogRadius = 100f;
                lowAltitude = true;
                health = 10000f;
                speed = 0.45f;
                outlineRadius = 4;
                strafePenalty = 0.8f;
                accel = 0.02f;
                drag = 0.025f;
                flying = true;
                circleTarget = false;
                rotateMoveFirst = false;
                hitSize = 50f;
                armor = 15f;
                engineOffset = 46f;
                engineSize = 12f;
                rotateSpeed = 0.65f;
                healColor = NHColor.thurmixRed;
                targetFlags =
                        new BlockFlag[]{
                            BlockFlag.turret,
                            null,
                            BlockFlag.reactor,
                            BlockFlag.generator,
                            BlockFlag.core
                        };
                for (int n : Mathf.signs) {
                    engines.add(new UnitEngine(21.5f * n, -43.5f, 5f, (-90 + 45 * n)));
                }
                weapons.add(new Weapon(NewHorizon.name("longinus-weapon")) {{
                    shootY = 42;

                    minWarmup = 0.95f;

                    shoot =
                            new ShootHelix() {{
                                shots = 3;
                                shotDelay = 18f;
                                mag = 2.2f;
                                scl = 2.2f;
                            }};

                    parts.add(
                            new RegionPart("-ejector") {{
                                progress =
                                        PartProgress.warmup.blend(
                                                PartProgress.recoil, 0.15f);
                                under = turretShading = true;
                                mirror = true;
                                x = 15;
                                y = 26.5f;

                                moveX = 6f;
                                moveY = -6f;
                            }});

                    parts.add(
                            new RegionPart("-ejector") {{
                                progress =
                                        PartProgress.warmup.blend(
                                                PartProgress.recoil, 0.15f);
                                under = turretShading = true;
                                mirror = true;
                                x = 17;
                                y = 14.5f;

                                moveX = 6f;
                                moveY = -6f;
                            }});

                    parts.add(
                            new ShapePart() {{
                                progress =
                                        PartProgress.smoothReload
                                                .inv()
                                                .delay(0.65f)
                                                .curve(Interp.pow3Out);
                                y = shootY - 6f;
                                sides = 4;
                                color = NHColor.lightSkyBack;
                                colorTo = NHColor.lightSkyMiddle;
                                rotateSpeed = 2f;
                                hollow = true;
                                stroke = 0f;
                                strokeTo = 1.5f;
                                radius = 2f;
                                radiusTo = 8f;
                                moveY = 11f;
                                layer = Layer.effect;
                            }});

                    parts.add(
                            new ShapePart() {{
                                progress =
                                        PartProgress.smoothReload
                                                .inv()
                                                .delay(0.65f)
                                                .curve(Interp.pow3Out);
                                y = shootY - 6f;
                                sides = 4;
                                color = NHColor.lightSkyBack;
                                colorTo = NHColor.lightSkyMiddle;
                                rotateSpeed = -1f;
                                hollow = true;
                                stroke = 0f;
                                strokeTo = 1.25f;
                                radius = 4f;
                                radiusTo = 10f;
                                moveY = 11f;
                                layer = Layer.effect;
                            }});

                    parts.add(
                            new RegionPart("-panel") {{
                                progress = PartProgress.warmup;
                                outline = false;
                                mirror = true;
                                x = 9.25f;
                                y = 20.5f;

                                moveX = -1f;
                                moveY = -1f;
                            }});

                    parts.add(
                            new RegionPart("-main-charger") {{
                                progress =
                                        PartProgress.warmup.blend(
                                                PartProgress.recoil
                                                        .inv()
                                                        .curve(Interp.pow3Out),
                                                0.15f);
                                moves.add(new PartMove(PartProgress.recoil, 0, 8, 0));
                                under = turretShading = true;
                                layerOffset = -0.005f;
                                heatLayerOffset = -0.005f;
                                heatColor = Pal.sap;
                                mirror = true;
                                x = 16;
                                y = -18;

                                moveX = 10.75f;
                                moveY = -2;
                                moveRot = -45f;
                            }});

                    parts.add(
                            new RegionPart("-charger") {{
                                under = turretShading = true;
                                heatLayerOffset = -0.005f;
                                mirror = true;
                                x = 10;
                                y = 45.5f;

                                moveX = -6f;
                                moveY = 0;
                            }});

                    x = 0;
                    y = -9f;
                    recoil = 10;
                    reload = 420f;
                    cooldownTime = 150f;
                    rotationLimit = 10f;
                    shake = 12f;
                    rotateSpeed = 0.55f;
                    rotate = false;

                    shootCone = 3f;

                    top = false;
                    mirror = false;
                    shootSound = NHSounds.shootRailgun1;
                    soundPitchMax = 1.1f;
                    soundPitchMin = 0.9f;

                    layerOffset = -0.0005f;

                    bullet =
                            new NHBasicBulletType() {
                                {
                                    recoil = 0.095f;
                                    lifetime = 40f;
                                    speed = 25f;
                                    damage = 600f;
                                    shieldDamageMultiplier = 0.2f;
                                    trailLength = 200;
                                    trailWidth = 2f;
                                    // tracers = 1;
                                    keepVelocity = false;

                                    // tracerSpacing = 10f;
                                    // tracerUpdateSpacing *= 1.25f;

                                    trailColor =
                                            hitColor =
                                                    backColor =
                                                            lightColor =
                                                                    lightningColor =
                                                                            NHColor
                                                                                    .lightSkyBack;
                                    frontColor = NHColor.lightSkyFront;
                                    width = 10f;
                                    height = 40f;

                                    hitSound = Sounds.beamPlasma;
                                    despawnShake = hitShake = 18f;

                                    pierceArmor = true;

                                    //							pierceArmor = pierceBuilding = true;
                                    //							pierceCap = 4;

                                    lightning = 3;
                                    lightningLength = 6;
                                    lightningLengthRand = 18;
                                    lightningDamage = 200;

                                    smokeEffect = FxBuilder.square(hitColor, 80f, 8, 48f, 6f);
                                    shootEffect = FxBuilder.instShoot(backColor, frontColor);
                                    despawnEffect = FxPresets.lightningHitLarge;
                                    hitEffect =
                                            new MultiEffect(
                                                    FxBuilder.hitSpark(
                                                            backColor, 75f, 24, 90f, 2f, 12f),
                                                    FxPresets.square45_6_45,
                                                    FxBuilder.lineCircleOut(
                                                            backColor, 18f, 20, 2),
                                                    FxBuilder.sharpBlast(
                                                            backColor, frontColor, 120f, 40f));
                                    despawnHit = true;
                                }

                                @Override
                                public void hit(Bullet b, float x, float y) {
                                    super.hit(b, x, y);

                                    UltFire.createChance(x, y, 12, 0.15f, b.team);
                                }
                            };

                    shootStatus = StatusEffects.slow;
                    shootStatusDuration = bullet.lifetime * 1.5f;
                }});
                weapons.add(
                        (copyAnd(
                BasicCannon,
                weapon -> {
                    weapon.x = 19.5f;
                    weapon.y = -28;
                    weapon.autoTarget = true;
                    weapon.controllable = false;
                })),
                        (copyAnd(
                BasicCannon,
                weapon -> {
                    weapon.x = 10;
                    weapon.y = -46f;
                    weapon.autoTarget = true;
                    weapon.controllable = false;
                })),
                        (copyAndMove(laserCannon, 0, -25.5f)));
            }

            @Override
            public void drawSoftShadow(Unit unit) {
                float f = Draw.z();
                Draw.z((f - 0.01f));
                super.drawSoftShadow(unit);
                Draw.z(f);
            }

            @Override
            public void createIcons(MultiPacker multiPacker) {
                super.createIcons(multiPacker);
                NHPixmap.createIcons(multiPacker, this);
            }
        };

        saviour = new NHUnitType("saviour") {
            {
                outlineColor = grayOutline;
                aiController = SniperAI::new;
                defaultCommand = UnitCommand.repairCommand;
                hitSize = 55f;
                armor = 36f;
                health = 34000f;
                speed = 0.9f;
                rotateSpeed = 0.75f;
                accel = 0.04f;
                drag = 0.035f;
                flying = true;
                engineOffset = 22f;
                engineSize = 12f;
                buildSpeed = 8f;
                drawShields = false;
                lowAltitude = true;
                buildBeamOffset = 43f;
                payloadCapacity = 1600f;
                targetFlags =
                        new BlockFlag[]{
                            BlockFlag.reactor, BlockFlag.generator, BlockFlag.battery, null
                        };
                for (int n : Mathf.signs) {
                    engines.add(new UnitEngine(n * 30.25f, -28.75f, 5f, (-90 + n * 45)));
                    engines.add(new UnitEngine(n * 48f, -13f, 4f, (-90 + n * 45)));
                }
                immunities =
                        ObjectSet.with(
                                new StatusEffect[]{
                                    NHStatusEffects.ultFireBurn,
                                    NHStatusEffects.weak,
                                    NHStatusEffects.scannerDown,
                                    NHStatusEffects.emp1,
                                    NHStatusEffects.emp2,
                                    NHStatusEffects.emp3,
                                    StatusEffects.burning,
                                    StatusEffects.melting,
                                    NHStatusEffects.scrambler
                                });
                weapons.add(
                        new Weapon() {{
                            x = shootX = shootY = 0;
                            y = 22;

                            reload = 180f;
                            rotate = true;
                            rotationLimit = 160f;

                            mirror = false;
                            shootCone = 15f;

                            shake = 5;

                            shootSound = Sounds.beamPlasma;

                            bullet =
                                    new NHBasicBulletType(6f, 30f, "mine-bullet") {{
                                        shieldDamageMultiplier = 100f;
                                        rangeOverride = 400;
                                        scaleLife = true;
                                        shootEffect = hitEffect = Fx.hitEmpSpark;
                                        smokeEffect = Fx.healWave;
                                        despawnEffect =
                                                FxBuilder.circleSplash(Pal.heal, 75f, 8, 68f, 7f);

                                        backColor =
                                                lightColor =
                                                        trailColor =
                                                                lightningColor =
                                                                        hitColor = Pal.heal;
                                        frontColor = Color.white;

                                        trailEffect = (FxBuilder.trailDust(50f, false, false));
                                        trailParam = 4f;
                                        trailChance = 0.5f;

                                        //							accelerateBegin = 0.15f;
                                        //							accelerateEnd = 0.95f;
                                        //							velocityBegin = 8f;
                                        //							velocityIncrease = -8f;

                                        lifetime = 100f;

                                        width = height = 25f;
                                        shrinkX = shrinkY = 0f;
                                        spin = 4;

                                        trailWidth = 3.5f;
                                        trailLength = 18;

                                        pierceBuilding = true;
                                        pierceCap = 8;

                                        status = NHStatusEffects.scannerDown;
                                        statusDuration = 180f;
                                    }};
                        }},
                        new PointDefenseWeapon("point-defense-mount") {{
                            mirror = true;
                            x = 52;
                            y = -5f;
                            reload = 6f;
                            targetInterval = 6f;
                            targetSwitchInterval = 8f;

                            bullet =
                                    new BulletType() {{
                                        color = Pal.heal;
                                        shootEffect = Fx.hitFlamePlasma;
                                        hitEffect = Fx.hitMeltHeal;
                                        maxRange = 240f;
                                        damage = 150f;
                                    }};
                        }},
                        new RepairBeamWeapon("repair-beam-weapon-center-large") {{
                            x = 17f;
                            y = -21;
                            shootY = 6f;
                            beamWidth = 0.8f;
                            repairSpeed = 4f;

                            bullet =
                                    new BulletType() {{
                                        maxRange = 160f;
                                    }};
                        }},
                        new Weapon(NewHorizon.name("saviour-cannon-smaller")) {{
                            top = true;
                            rotate = true;
                            rotationLimit = 60f;
                            rotateSpeed = 1.5f;
                            alternate = true;
                            mirror = true;
                            shake = 2f;
                            shootY = 20f;
                            x = 32f;
                            y = -7;
                            reload = 75f;
                            recoil = 7f;
                            shootSound = NHSounds.shootCoil1;
                            cooldownTime = 40f;

                            bullet = UnitBullets.saviour_emp;
                        }});
                abilities.add(
                        new ForceFieldAbility(160f, 60f, 15000f, 900f, 8, 0f),
                        new RepairFieldAbility(1500f, 180f, 400f),
                        new HealFieldAbility(Pal.heal, 360f, 0f, 22f, 400f, 0.15f) {{
                            effectRadius = 6f;
                            sectors = 6;
                            sectorRad = 0.065f;
                        }});
            }

            @Override
            public void load() {
                super.load();
                shadowRegion = outlineRegion;
            }

            @Override
            public void createIcons(MultiPacker multiPacker) {
                super.createIcons(multiPacker);
                NHPixmap.createIcons(multiPacker, this);
            }
        };

        hurricane = new NHUnitType("hurricane") {
            {
                drawShields = false;
                outlineColor = grayOutline;
                ++outlineRadius;
                constructor = EntityMapping.map(3);
                weapons.add(copyAndMove(pointDefenceWeaponC, 20f, -31f));
                weapons.add(copyAndMove(pointDefenceWeaponC, 16f, -22f));
                weapons.add(
                        new Weapon() {{
                            rotate = false;
                            mirror = true;
                            shoot =
                                    new ShootPattern() {{
                                        shots = 8;
                                        shotDelay = 10f;
                                    }};

                            reload = 150f;
                            x = 27.75f;
                            y = -4f;

                            shootSound = NHSounds.launch;
                            bullet =
                                    new NHBasicBulletType(200f, NewHorizon.name("ann-missile")) {{
                                        behavior(new SpriteBulletDrawer(NewHorizon.name("ann-missile")));
                                        absorbable = false;

                                        behavior(new AccelBehavior(2f, 12f, 0.1f, 0.6f, Interp.pow2In));

                                        lightningDamage = damage * 0.6f;
                                        lightningLength = lightningLengthRand = 8;

                                        splashDamage = damage;
                                        scaledSplashDamage = true;
                                        splashDamageRadius = 30f;
                                        incendAmount = 2;
                                        incendChance = 0.08f;
                                        incendSpread = 24f;
                                        makeFire = true;
                                        lifetime = 70f;
                                        trailEffect = FxPresets.trailToGray;
                                        trailParam = 3f;
                                        trailChance = 0.3f;
                                        trailLength = 18;
                                        trailWidth = 1.6f;

                                        homingPower = 0.075f;
                                        homingRange = 200f;
                                        homingDelay = 10f;

                                        width = 5;
                                        height = 18f;

                                        trailColor =
                                                backColor =
                                                        hitColor =
                                                                lightColor =
                                                                        lightningColor =
                                                                                NHColor
                                                                                        .lightSkyBack;
                                        frontColor = NHColor.lightSkyFront;

                                        smokeEffect = Fx.none;
                                        shootEffect = Fx.none;
                                        hitEffect = FxBuilder.blast(backColor, splashDamageRadius);
                                        despawnEffect = FxPresets.hitSparkLarge;

                                        hitShake = despawnShake = 3f;
                                        despawnSound = hitSound = Sounds.explosion;
                                    }};
                        }},
                        new Weapon() {{
                            predictTarget = false;
                            mirror = false;
                            rotate = true;
                            rotationLimit = 5f;
                            rotateSpeed = 0.5f;
                            continuous = true;
                            alternate = false;
                            shake = 5f;
                            shootY = 47f;
                            reload = 220f;
                            shoot =
                                    new ShootPattern() {{
                                        shots = 1;
                                    }};

                            x = 0;
                            y = 25f;
                            ejectEffect = Fx.none;
                            recoil = 4.4f;
                            bullet = TurretBullets.atomSeparator_beam.copy();
                            bullet.lifetime = 300f;
                            bullet.damage = 200f;
                            bullet.shootEffect = FxBuilder.lightningHitLarge(NHColor.lightSkyBack);
                            ((ContinuousFlameBulletType) bullet).lengthInterp = NHInterp.laser;
                            shootSound = Sounds.beamPlasma;
                            shootStatus = StatusEffects.slow;
                            shootStatusDuration = bullet.lifetime + 40f;
                        }},
                        new Weapon(NewHorizon.name("swepter")) {{
                            mirror = false;
                            top = true;
                            rotate = true;
                            rotationLimit = 240f;
                            alternate = false;
                            shake = 5f;
                            shootY = 17f;
                            reload = 300f;
                            rotateSpeed = 2.15f;

                            shoot =
                                    new ShootPattern() {{
                                        shots = 1;
                                    }};

                            y = -40f;
                            x = 0f;
                            inaccuracy = 3f;
                            ejectEffect = Fx.none;
                            recoil = 5.4f;
                            bullet =
                                    new NHBasicBulletType(2.5f, 250) {
                                        LightningLinkerPreset preset = LightningLinkerPreset.apply(this);

                                        {
                                            rangeOverride = 480;

                                            trailWidth = 8f;
                                            trailLength = 40;

                                            backColor =
                                                    trailColor =
                                                            lightColor =
                                                                    lightningColor =
                                                                            NHColor.lightSkyBack;
                                            frontColor = Color.white;
                                            preset.randomGenerateRange = 280f;
                                            preset.randomLightningNum = 5;
                                            preset.linkRange = 280f;

                                            scaleLife = true;
                                            hittable = false;

                                            preset.hitModifier = UltFire::create;

                                            preset.size /= 1.5f;
                                            drag = 0.0065f;
                                            fragLifeMin = 0.125f;
                                            fragLifeMax = 0.45f;
                                            fragVelocityMax = 0.75f;
                                            fragVelocityMin = 0.25f;
                                            fragBullets = 13;
                                            fragBullet = UnitBullets.basicSkyFrag;
                                            hitSound = Sounds.explosion;
                                            drawSize = 40;
                                            splashDamageRadius = 240;
                                            splashDamage = 200;
                                            status = NHStatusEffects.ultFireBurn;
                                            lifetime = 300;
                                            despawnEffect = Fx.none;
                                            hitEffect = new Effect(50, e -> {
                                                color(NHColor.lightSkyBack);
                                                Fill.circle(e.x, e.y, e.fout() * 44);
                                                stroke(e.fout() * 3.2f);
                                                circle(e.x, e.y, e.fin() * 80);
                                                stroke(e.fout() * 2.5f);
                                                circle(e.x, e.y, e.fin() * 50);
                                                Angles.randLenVectors(e.id, 30, 18 + 80 * e.fin(), (x, y) -> {
                                                    stroke(e.fout() * 3.2f);
                                                    lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 14 + 5);
                                                });
                                                color(Color.white);
                                                Fill.circle(e.x, e.y, e.fout() * 30);
                                            });
                                            shootEffect = new Effect(30f, e -> {
                                                color(NHColor.lightSkyBack);
                                                Fill.circle(e.x, e.y, e.fout() * 32);
                                                color(Color.white);
                                                Fill.circle(e.x, e.y, e.fout() * 20);
                                            });
                                            smokeEffect = (FxBuilder.dualRingShockwave(NHColor.lightSkyBack, 40f, 0f));
                                        }

                                        @Override
                                        public void despawned(Bullet b) {
                                            super.despawned(b);

                                            UltFire.createChance(b, splashDamageRadius / 2f, 0.5f);
                                        }
                                    };
                            shootSound = Sounds.shootLaser;
                        }},
                        new Weapon(NewHorizon.name("impulse")) {{
                            heatColor = NHColor.lightSkyBack;
                            top = true;
                            rotate = true;
                            shootY = 8f;
                            reload = 50f;
                            x = 40f;
                            y = -30f;
                            rotateSpeed = 6f;

                            inaccuracy = 6f;
                            velocityRnd = 0.38f;
                            alternate = false;
                            ejectEffect = Fx.none;
                            recoil = 1.7f;
                            shootSound = Sounds.beamPlasma;

                            bullet = new ChainBulletType(400f) {{
                                length = 360f;
                                status = StatusEffects.shocked;
                                hitColor = lightColor = lightningColor = NHColor.lightSkyBack;
                                shootEffect = FxPresets.hitSparkLarge;
                                hitEffect = FxPresets.lightningHitSmall;
                                smokeEffect = FxPresets.hugeSmokeGray;
                            }};

                            shoot =
                                    new ShootPattern() {{
                                        shots = 3;
                                        shotDelay = 15f;
                                    }};
                        }});
                for (int n : Mathf.signs) {
                    engines.add(new UnitEngine(n * 44.25f, -49f, 7f, (-90 + 8 * n)));
                }
                abilities.add(
                        new RepairFieldAbility(4000f, 160f, 240f) {{
                            healEffect = FxPresets.healEffectSky;
                            activeEffect = FxPresets.activeEffectSky;
                        }});
                immunities =
                        ObjectSet.with(
                                new StatusEffect[]{
                                    NHStatusEffects.weak,
                                    NHStatusEffects.emp2,
                                    NHStatusEffects.emp3,
                                    NHStatusEffects.emp1,
                                    NHStatusEffects.scrambler,
                                    NHStatusEffects.scannerDown,
                                    NHStatusEffects.ultFireBurn,
                                    StatusEffects.melting,
                                    StatusEffects.burning,
                                    StatusEffects.shocked,
                                    StatusEffects.electrified
                                });
                lowAltitude = true;
                itemCapacity = 500;
                health = 72000f;
                speed = 1f;
                accel = 0.04f;
                drag = 0.025f;
                flying = true;
                hitSize = 100f;
                armor = 60f;
                engineOffset = 60f;
                engineSize = 20f;
                rotateSpeed = 0.75f;
                buildSpeed = 2.8f;
            }

            @Override
            public void createIcons(MultiPacker multiPacker) {
                super.createIcons(multiPacker);
                NHPixmap.createIcons(multiPacker, this);
            }
        };

        anvil = new NHUnitType("anvil") {{
            outlineColor = grayOutline;
            constructor = EntityMapping.map(3);
            abilities.addAll(
                    new Ability[]{
                        new EnergyFieldAbility(180f, 150f, 300f) {{
                            color = NHColor.thurmixRed;
                            y = -9f;
                            healEffect =
                                    FxBuilder.healPulse_anvil(
                                            NHColor.thurmixRed, 2f);
                            status = NHStatusEffects.emp1;
                            sectors = 4;
                            sectorRad = 0.16f;
                            healPercent = 0.25f;
                            statusDuration = 120f;
                            shootSound = NHSounds.shootPulse4;
                        }},
                        new ShieldArcAbility() {{
                            radius = 120f;
                            angle = 120f;
                            regen = 20f;
                            cooldown = 600f;
                            max = 25000f;
                            width = 20f;
                            whenShooting = true;
                            chanceDeflect = -1f;
                        }}
                    });
            immunities =
                    ObjectSet.with(
                            new StatusEffect[]{
                                NHStatusEffects.weak,
                                NHStatusEffects.emp2,
                                NHStatusEffects.emp3,
                                NHStatusEffects.emp1,
                                NHStatusEffects.scrambler,
                                NHStatusEffects.scannerDown,
                                NHStatusEffects.ultFireBurn,
                                StatusEffects.melting,
                                StatusEffects.burning,
                                StatusEffects.shocked,
                                StatusEffects.electrified
                            });
            hitSize = 70f;
            armor = 52f;
            health = 78000f;
            speed = 1f;
            rotateSpeed = 0.75f;
            accel = 0.06f;
            drag = 0.035f;
            flying = true;
            engineOffset = 65f;
            engineSize = 24f;
            buildSpeed = 5f;
            drawShields = true;
            lowAltitude = true;
            buildBeamOffset = 63f;
            payloadCapacity = 576f;
            weapons.addAll(
                    AirWeapons.anvilCannon.copy(),
                    copyAndMove(AirWeapons.anvilCannon, 50f, -24f),
                    AirWeapons.anvilAaTurret.copy(),
                    copyAndMove(AirWeapons.anvilAaTurret, 12f, -12f),
                    AirWeapons.anvilPointDefense.copy(),
                    copyAndMove(AirWeapons.anvilPointDefense, 13f, 41f));
            range = 500f;
            targetFlags =
                    new BlockFlag[]{
                        BlockFlag.factory,
                        BlockFlag.turret,
                        BlockFlag.reactor,
                        BlockFlag.generator,
                        BlockFlag.core,
                        null
                    };
        }
        };

        collapser = new NHUnitType("collapser") {
            {
                outlineColor = grayOutline;
                clipSize = 800f;
                abilities.add(
                        new ForceFieldAbility(180f, 60f, 80000f, 900f, 10, 0f));
                constructor = EntityMapping.map(3);
                fallSpeed = 0.008f;
                drawShields = false;
                faceTarget = false;
                immunities =
                        ObjectSet.with(
                                new StatusEffect[]{
                                    NHStatusEffects.weak,
                                    NHStatusEffects.emp2,
                                    NHStatusEffects.emp3,
                                    NHStatusEffects.emp1,
                                    NHStatusEffects.scrambler,
                                    NHStatusEffects.scannerDown,
                                    NHStatusEffects.ultFireBurn,
                                    StatusEffects.melting,
                                    StatusEffects.burning,
                                    StatusEffects.shocked,
                                    StatusEffects.electrified
                                });
                deathExplosionEffect =
                        new OptionalMultiEffect(
                                new Effect[]{
                                    FxBuilder.blast(NHColor.thurmixRed, 400f),
                                    new Effect(300f, 1600f, e -> {
                                        Rand rand = NHFunc.rand;
                                        float rad = 150f;
                                        rand.setSeed(e.id);

                                        Draw.color(Color.white, NHColor.thurmixRed, e.fin() + 0.6f);
                                        float circleRad = e.fin(Interp.circleOut) * rad * 4f;
                                        Lines.stroke(12 * e.fout());
                                        Lines.circle(e.x, e.y, circleRad);
                                        for (int i = 0; i < 16; i++) {
                                            Tmp.v1.set(1, 0).setToRandomDirection(rand).scl(circleRad);
                                            DrawFunc.tri(
                                                    e.x + Tmp.v1.x, e.y + Tmp.v1.y,
                                                    rand.random(circleRad / 16, circleRad / 12) * e.fout(),
                                                    rand.random(circleRad / 4, circleRad / 1.5f) * (1 + e.fin()) / 2,
                                                    Tmp.v1.angle() - 180
                                            );
                                        }

                                        e.scaled(120f, i -> {
                                            Draw.color(Color.white, NHColor.thurmixRed, i.fin() + 0.4f);
                                            Fill.circle(i.x, i.y, rad * i.fout());
                                            Lines.stroke(18 * i.fout());
                                            Lines.circle(i.x, i.y, i.fin(Interp.circleOut) * rad * 1.2f);
                                            Angles.randLenVectors(i.id, 40, rad / 3, rad * i.fin(Interp.pow2Out), (x, y) -> {
                                                lineAngle(i.x + x, i.y + y, Mathf.angle(x, y), i.fslope() * 25 + 10);
                                            });

                                            if (NHSetting.enableDetails())
                                                Angles.randLenVectors(i.id, (int) (rad / 4), rad / 6, rad * (1 + i.fout(Interp.circleOut)) / 1.5f, (x, y) -> {
                                                    float angle = Mathf.angle(x, y);
                                                    float width = i.foutpowdown() * rand.random(rad / 6, rad / 3);
                                                    float length = rand.random(rad / 2, rad * 5) * i.fout(Interp.circleOut);

                                                    Draw.color(NHColor.thurmixRed);
                                                    DrawFunc.tri(i.x + x, i.y + y, width, rad / 3 * i.fout(Interp.circleOut), angle - 180);
                                                    DrawFunc.tri(i.x + x, i.y + y, width, length, angle);

                                                    Draw.color(Color.black);

                                                    width *= i.fout();

                                                    DrawFunc.tri(
                                                            i.x + x, i.y + y,
                                                            width / 2,
                                                            rad / 3 * i.fout(Interp.circleOut) * 0.9f * i.fout(),
                                                            angle - 180
                                                    );
                                                    DrawFunc.tri(i.x + x, i.y + y, width / 2, length / 1.5f * i.fout(), angle);
                                                });

                                            Draw.color(Color.black);
                                            Fill.circle(i.x, i.y, rad * i.fout() * 0.75f);
                                        });

                                        Drawf.light(e.x, e.y, rad * e.fslope() * 4f, NHColor.thurmixRed, 0.7f);
                                    }).layer(Layer.effect + 0.001f)
                                });
                fallEffect = FxBuilder.blast(NHColor.thurmixRed, 120f);
                targetGround = true;
                targetAir = true;
                weapons.addAll(
                        copyAndMove(collapserCannon, 60f, -50f),
                        copyAndMove(collapserCannon, 40f, -20f),
                        copyAndMove(collapserCannon, 32f, 60f),
                        AirWeapons.collapserLaser,
                        new CollapserLaserWeapon());
                hitSize = 140f;
                speed = 0.5f;
                health = 180000f;
                rotateSpeed = 0.65f;
                engineSize = 30f;
                buildSpeed = 10f;
                engineOffset = 68f;
                itemCapacity = 300;
                armor = 180f;
                lowAltitude = true;
                flying = true;
                setEnginesMirror(
                        new UnitEngine[]{new UnitEngine(43.25f, -79.5f, 10f, 315f)});
            }

            @Override
            public void createIcons(MultiPacker multiPacker) {
                super.createIcons(multiPacker);
                NHPixmap.createIcons(multiPacker, this);
            }

            @Override
            public void drawCell(Unit unit) {
                super.drawCell(unit);
                Draw.z(110.001f);
                Draw.color(unit.team.color, Color.white, Mathf.absin(4f, 0.3f));
                Lines.stroke((3f + Mathf.absin(10f, 0.55f)));
                DrawFunc.circlePercent(unit.x, unit.y, unit.hitSize, unit.healthf(), 0f);
                for (int i = 0; i < 4; ++i) {
                    float f = Time.time * 1.5f + (i * 90);
                    Tmp.v1.trns(f, hitSize * 1.1f).add(unit);
                    Draw.rect(NHContent.arrowRegion, Tmp.v1.x, Tmp.v1.y, (f + 90f));
                }
                Draw.z(90f);
                Draw.reset();
            }
        };

        guardian =
                new NHUnitType("guardian") {
                    public final float outerEyeScl = 0.25f;
                    public final float innerEyeScl = 0.18f;
                    public final float[][] rotator =
                            new float[][]{
                                {75f, 0f, 8.5f, 1.35f, 0.1f},
                                {55f, 0f, 6.5f, -1.7f, 0.1f},
                                {25f, 0f, 13f, 0.75f, 0.3f},
                                {100f, 33.5f, 11f, 0.75f, 0.7f},
                                {60f, -20f, 6f, -0.5f, 1.25f}
                            };
                    public final float bodySize = 24f;
                    public Effect slopeEffect = FxPresets.boolSelector;

                    {
                        clipSize = 260f;
                        engineLayer = 110f;
                        engineOffset = 5f;
                        deathExplosionEffect = Fx.none;
                        deathSound = Sounds.beamPlasma;
                        trailLength = 40;
                        trailScl = 3f;
                        immunities =
                                ObjectSet.with(
                                        new StatusEffect[]{
                                            NHStatusEffects.scannerDown,
                                            NHStatusEffects.weak,
                                            StatusEffects.wet,
                                            StatusEffects.shocked,
                                            StatusEffects.tarred,
                                            StatusEffects.burning,
                                            StatusEffects.melting,
                                            StatusEffects.blasted,
                                            StatusEffects.corroded,
                                            StatusEffects.electrified,
                                            StatusEffects.freezing,
                                            StatusEffects.muddy,
                                            NHStatusEffects.emp1,
                                            NHStatusEffects.emp2,
                                            NHStatusEffects.emp3,
                                            NHStatusEffects.quantization
                                        });
                        armor = 20f;
                        hitSize = 45f;
                        speed = 1.5f;
                        accel = 0.07f;
                        drag = 0.075f;
                        health = 30000f;
                        itemCapacity = 0;
                        rotateSpeed = 6f;
                        engineSize = 8f;
                        flying = true;
                        trailLength = 70;
                        buildSpeed = 10f;
                        crashDamageMultiplier = Mathf.clamp((hitSize / 10f), 1f, 10f);
                        payloadCapacity = -1f;
                        buildBeamOffset = 0f;
                        weapons.add(
                                new Weapon() {{
                                    reload = 180f;
                                    x = y = shootX = shootY = 0;
                                    shootCone = 360;
                                    shootSound = NHSounds.shootBlaster1;
                                    bullet = UnitBullets.guardian_shot;
                                    shoot =
                                            new ShootPattern() {
                                                public void shoot(int totalShots, BulletHandler handler) {
                                                    for (int i = 0; i < shots; i++) {
                                                        handler.shoot(
                                                                0,
                                                                0,
                                                                Mathf.random(360),
                                                                firstShotDelay + shotDelay * i);
                                                    }
                                                }

                                                {
                                                    shots = 15;
                                                    shotDelay = 3f;
                                                }
                                            };
                                }},
                                new Weapon() {{
                                    reload = 120f;
                                    x = y = shootX = shootY = 0;
                                    rotateSpeed = 360;

                                    shootSound = NHSounds.shootArc9000;

                                    velocityRnd = 0.015f;

                                    shoot =
                                            new ShootMulti(
                                                    new ShootSummon(0, 0, 220, 0) {{
                                                        shots = 3;
                                                        shotDelay = 1f;
                                                    }},
                                                    new ShootSpread() {{
                                                        shots = 2;
                                                        spread = 2f;
                                                        shotDelay = 25;
                                                    }});

                                    bullet = UnitBullets.guardian_lightningBall;
                                }},
                                new GuardianWeapon());
                        aiController = SniperAI::new;
                        targetFlags =
                                new BlockFlag[]{
                                    BlockFlag.reactor, BlockFlag.generator, BlockFlag.turret, null
                                };
                    }

                    @Override
                    public void load() {
                        super.load();
                        uiIcon = fullIcon = Core.atlas.find(NewHorizon.name("jump-gate-pointer"));
                        shadowRegion = fullIcon;
                    }

                    @Override
                    public void init() {
                        super.init();
                        if (trailLength < 0) {
                            trailLength = 96;
                        }
                        if (slopeEffect == FxPresets.boolSelector) {
                            slopeEffect = new Effect(30, b -> {
                                if (!(b.data instanceof Integer)) return;
                                int i = b.data();
                                Draw.color(b.color);
                                Angles.randLenVectors(
                                        b.id, (int) (b.rotation / 8f), b.rotation / 4f + b.rotation * 2f * b.fin(),
                                        (x, y) -> Fill.circle(b.x + x, b.y + y, b.fout() * b.rotation / 2.25f)
                                );
                                Lines.stroke((i < 0 ? b.fin(Interp.pow2InInverse) : b.fout(Interp.pow2Out)) * 2f);
                                Lines.circle(b.x, b.y, (i > 0 ? (b.fin(Interp.pow2InInverse) + 0.5f) : b.fout(Interp.pow2Out)) * b.rotation);
                            }).layer(Layer.bullet);
                        }
                        engineSize = 6f;
                        engineSize *= -1f;
                    }

                    @Override
                    public void draw(Unit unit) {
                        super.draw(unit);
                    }

                    @Override
                    public void drawBody(Unit unit) {
                        float f = 1f + Mathf.absin(4f, 0.1f);
                        Draw.z(95f);
                        Draw.color(Color.black);
                        Fill.circle(unit.x, unit.y, (24f * f * 0.71f * unit.healthf()));
                        Drawf.light(unit.x, unit.y, (unit.hitSize * 4.05f), unit.team.color, 0.68f);
                        Draw.z(110.001f);
                        Draw.color(
                                unit.team.color,
                                Color.white,
                                (Mathf.absin(4f, 0.3f)
                                        + Mathf.clamp(unit.hitTime) / 5f * 3f));
                        Draw.alpha(0.65f);
                        Fill.circle(unit.x, unit.y, (24f * f * 1.1f));
                        Draw.alpha(1f);
                        Fill.circle(unit.x, unit.y, (24f * f));
                        for (float[] fArray : rotator) {
                            for (int n : Mathf.signs) {
                                float f2 =
                                        Time.time * fArray[3]
                                                + 90f
                                                + (90 * n)
                                                + Mathf.randomSeed(unit.id, 360f);
                                Tmp.v1.trns(f2, hitSize * fArray[4]).add(unit);
                                DrawFunc.arrow(
                                        Tmp.v1.x, Tmp.v1.y, fArray[2], fArray[0], fArray[1], f2);
                            }
                        }
                        Draw.color(Tmp.c1.set(unit.team.color).lerp(Color.white, 0.65f));
                        Fill.circle(unit.x, unit.y, (24f * f * 0.75f * unit.healthf()));
                        Draw.color(Color.black);
                        Fill.circle(unit.x, unit.y, (24f * f * 0.7f * unit.healthf()));
                        Draw.color(unit.team.color);
                        Tmp.v1.set(unit.aimX, unit.aimY).sub(unit).nor().scl(3.6000001f);
                        Fill.circle((Tmp.v1.x + unit.x), (Tmp.v1.y + unit.y), (24f * f * 0.25f));
                        Draw.color(unit.team.color, Color.white, (Mathf.absin(4f, 0.3f) + 0.45f));
                        Tmp.v1.setLength(24f * f * 0.06999999f);
                        Fill.circle((Tmp.v1.x + unit.x), (Tmp.v1.y + unit.y), (24f * f * 0.18f));
                        Draw.reset();
                    }

                    @Override
                    public void update(Unit unit) {
                        super.update(unit);
                        if (Mathf.chanceDelta(0.1)) {
                            for (int n : Mathf.signs) {
                                slopeEffect.at(
                                        unit.x + Mathf.range(24f),
                                        unit.y + Mathf.range(24f),
                                        24f,
                                        unit.team.color,
                                        n);
                            }
                        }
                    }

                    @Override
                    public void drawCell(Unit unit) {}

                    @Override
                    public void drawItems(Unit unit) {
                        super.drawItems(unit);
                    }

                    @Override
                    public void drawLight(Unit unit) {
                        Drawf.light(unit.x, unit.y, 72f, unit.team.color, lightOpacity);
                    }

                    @Override
                    public void drawMech(Mechc mechc) {}

                    @Override
                    public void drawOutline(Unit unit) {}

                    @Override
                    public void drawEngines(Unit unit) {}

                    @Override
                    public void drawTrail(Unit unit) {}

                    @Override
                    public <T extends Unit & Payloadc> void drawPayload(T t) {}

                    @Override
                    public void drawShadow(Unit unit) {}

                    @Override
                    public void drawShield(Unit unit) {
                        float f = unit.shieldAlpha();
                        float f2 = unit.hitSize() * 1.3f;
                        Fill.light(
                                unit.x,
                                unit.y,
                                Lines.circleVertices(f2),
                                f2,
                                Tmp.c1.set(Pal.shield),
                                Tmp.c2
                                        .set(unit.team.color)
                                        .a(0.7f)
                                        .lerp(Color.white, Mathf.clamp((unit.hitTime() / 2f)))
                                        .a(Pal.shield.a * f));
                    }

                    @Override
                    public void drawSoftShadow(Unit unit) {}

                    @Override
                    public void drawWeapons(Unit unit) {}
                };
    }

    static {
        EntityMapping.nameMap.put(NewHorizon.name("apparition"), EntityMapping.map(3));
        EntityMapping.nameMap.put(NewHorizon.name("destruction"), EntityMapping.idMap[3]);
        EntityMapping.nameMap.put(NewHorizon.name("saviour"), EntityMapping.idMap[5]);
        EntityMapping.nameMap.put(NewHorizon.name("guardian"), EnergyUnit::new);
    }
}