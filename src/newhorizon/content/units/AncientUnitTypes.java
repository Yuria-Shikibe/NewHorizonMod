package newhorizon.content.units;


import mindustry.entities.Effect;
import newhorizon.expand.block.turrets.AdaptedShootHelix;

import static arc.graphics.g2d.Draw.rect;

import newhorizon.content.weapons.special.LymphWeapon;
import newhorizon.content.weapons.special.PesterPointDefenseWeapon;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Rect;
import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.ai.UnitCommand;
import mindustry.ai.types.FlyingAI;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.part.HaloPart;
import mindustry.entities.part.RegionPart;
import mindustry.entities.pattern.*;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.MultiPacker;
import mindustry.graphics.Pal;
import mindustry.type.UnitType;
import mindustry.type.Weapon;
import mindustry.type.weapons.PointDefenseWeapon;
import mindustry.world.meta.BlockFlag;
import mindustry.world.meta.Env;
import newhorizon.NHSetting;
import newhorizon.NewHorizon;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.bullets.behavior.common.AccelBehavior;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.expand.units.AncientEngine;
import newhorizon.expand.units.ablility.AdaptedHealAbility;
import newhorizon.expand.units.ablility.ShockWaveAbility;
import newhorizon.expand.units.ablility.TurretShield;
import newhorizon.expand.units.ai.ProbeAI;
import newhorizon.expand.units.ai.SurroundAI;
import newhorizon.expand.units.unitEntity.NucleoidEntity;
import newhorizon.expand.units.unitEntity.PesterEntity;
import newhorizon.expand.units.unitEntity.ProbeEntity;
import newhorizon.expand.units.probe.ProbeMiningAI;
import newhorizon.expand.units.probe.ProbeMiningEntity;
import newhorizon.expand.units.probe.ProbeFactoryPart;
import newhorizon.expand.units.probe.ProbeScannerAI;
import newhorizon.expand.units.probe.ProbeScannerEntity;
import newhorizon.expand.units.unitType.AncientUnitType;
import newhorizon.expand.units.unitType.NHUnitType;
import newhorizon.expand.units.unitEntity.SynapticClusterEntity;
import newhorizon.expand.units.unitType.ProbePhantomUnitType;
import newhorizon.expand.units.unitType.ProbeUnitType;
import newhorizon.expand.units.unitType.SynapticClusterUnitType;
import newhorizon.util.func.NHPixmap;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.EffectWrapper;
import newhorizon.content.bullets.UnitBullets;
import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;

import newhorizon.content.*;
import static newhorizon.content.NHUnitTypes.*;
import static newhorizon.content.weapons.NHWeapons.*;

public class AncientUnitTypes {
    private static final Rand rand = new Rand();

    private static final Effect jumpTrailOut_nucleoid = new Effect(120f, 200, e -> {
        if (!(e.data instanceof UnitType)) return;
        UnitType type = e.data();
        color(type.engineColor == null ? e.color : type.engineColor);

        if (type.engineLayer > 0) Draw.z(type.engineLayer);
        else Draw.z((type.lowAltitude ? Layer.flyingUnitLow : Layer.flyingUnit) - 0.001f);

        Tmp.v2.trns(e.rotation, 2300);

        for (int index = 0; index < type.engines.size; index++) {
            UnitType.UnitEngine engine = type.engines.get(index);

            if (Angles.angleDist(engine.rotation, -90) > 75) return;
            float ang = Mathf.slerp(engine.rotation, -90, 0.75f);

            //noinspection SuspiciousNameCombination
            Tmp.v1.trns(e.rotation, engine.y, -engine.x).add(Tmp.v2);

            rand.setSeed(e.id);
            e.scaled(80, i -> {
                DrawFunc.tri(i.x + Tmp.v1.x, i.y + Tmp.v1.y, engine.radius * 3f * i.fout(Interp.slowFast), 2300 + rand.range(120), i.rotation + ang - 90);
                Fill.circle(i.x + Tmp.v1.x, i.y + Tmp.v1.y, engine.radius * 3f * i.fout(Interp.slowFast));
            });

            randLenVectors(
                    e.id + index, 42, 2330, e.rotation + ang - 90, 0f,
                    (x, y) -> lineAngle(e.x + x + Tmp.v1.x, e.y + y + Tmp.v1.y, Mathf.angle(x, y), e.fout() * 60)
            );
        }
    });
    public static NHUnitType
            histone,
            restrictionEnzyme,
            macrophage, lymph,
            laugra, pester, nucleoid, ancientProbe;
    public static ProbePhantomUnitType probeMiningPhantom, probeScannerPhantom;
    public static SynapticClusterUnitType synapticCluster;

    static {
        EntityMapping.nameMap.put(NewHorizon.name("pester"), PesterEntity::new);
        EntityMapping.nameMap.put(NewHorizon.name("laugra"), EntityMapping.idMap[43]);
        EntityMapping.nameMap.put(NewHorizon.name("nucleoid"), NucleoidEntity::new);
        EntityMapping.nameMap.put(NewHorizon.name("restriction-enzyme"), EntityMapping.idMap[24]);
        EntityMapping.nameMap.put(NewHorizon.name("histone"), EntityMapping.idMap[24]);
        EntityMapping.nameMap.put(NewHorizon.name("lymph"), EntityMapping.idMap[24]);
        EntityMapping.nameMap.put(NewHorizon.name("ancient-probe"), ProbeEntity::new);
        EntityMapping.nameMap.put(NewHorizon.name("synaptic-cluster"), SynapticClusterEntity::new);
    }

    public static void load() {
        histone = new AncientUnitType("histone") {
            {
                speed = 1.2f;
                drag = 0.1f;
                hitSize = 12f;
                rotateSpeed = 3f;
                health = 1600f;
                armor = 6f;
                fogRadius = 24f;
                stepShake = 0.75f;
                legCount = 4;
                legLength = 18f;
                legGroupSize = 2;
                lockLegBase = true;
                legContinuousMove = true;
                legExtension = -3f;
                legBaseOffset = 4f;
                legMaxLength = 0.9f;
                legMinLength = 0.3f;
                legLengthScl = 0.925f;
                legForwardScl = 0.9075f;
                legMoveSpace = 1.085f;
                hovering = true;
                shadowElevation = 0.22f;
                groundLayer = 74f;
                faceTarget = false;
                //constructor = LegsUnit::create;
                abilities.add(new AdaptedHealAbility(50, 600, hitSize * 1.5f, healColor).modify(a -> {
                    a.selfHealReloadTime = 420;
                    a.selfHealAmount /= 16;
                }), new TurretShield() {{
                    radius = hitSize + 2f;
                    angle = 90;
                    regen = 2.5f;
                    cooldown = 60f * 10f;
                    max = 600f;
                    width = 6f;
                    drawWidth = 6f;
                    whenShooting = true;
                    chanceDeflect = -1f;
                }}, new ShockWaveAbility(150f, 80f, 30f, healColor).modify(a -> {
                    a.status(NHStatusEffects.emp1, 45f);
                    a.maxSpeed = 0.1f;
                    a.boltNum = 0;
                    a.boltWidth = 1;
                    a.shootSound = Sounds.explosionDull;
                }));
                weapons.add(new Weapon(NewHorizon.name("histone-laser")) {{
                    shoot = new ShootAlternate(2f);
                    shootSound = Sounds.shootLocus;
                    layerOffset = 0.0001f;
                    reload = 18f;
                    shootY = 4f;
                    recoil = 0.5f;
                    rotate = true;
                    rotateSpeed = 2.5f;
                    mirror = false;
                    shootCone = 2f;
                    x = 0f;
                    y = 0f;
                    heatColor = NHColor.ancientHeat;
                    shootWarmupSpeed /= 1f;
                    minWarmup = 0.54f;

                    cooldownTime = reload - 30f;

                    parts.addAll(
                            new RegionPart("-back") {{
                                outline = true;
                                heatLayerOffset = 0;
                                heatLightOpacity = 0.4f;
                                heatColor = NHColor.ancientHeat;
                                layer = groundLayer + 0.01f;
                            }},
                            new RegionPart("-barrel") {{
                                outline = true;
                                moveY = -4;
                                heatLayerOffset = 0;
                                heatLightOpacity = 0.4f;
                                progress = PartProgress.recoil;
                                heatColor = NHColor.ancientHeat;
                                layer = groundLayer + 0.01f;
                            }});
                    bullet =
                            new RailBulletType() {
                                {
                                    length = 200f;
                                    damage = 75f;

                                    hitColor = NHColor.ancient;
                                    hitEffect = endEffect = FxPresets.emped;
                                    // pierceDamageFactor = 0.4f;
                                    pierceCap = 3;
                                    pierce = true;
                                    pierceBuilding = true;

                                    status = NHStatusEffects.emp1;
                                    statusDuration = 60f;

                                    smokeEffect = Fx.colorSpark;

                                    endEffect = FxPresets.triEnd;

                                    shootEffect = FxPresets.triShoot;

                                    lineEffect = FxBuilder.triLine(40, 2f, 600f);
                                }

                                @Override
                                public void hitTile(
                                        Bullet b,
                                        Building build,
                                        float x,
                                        float y,
                                        float initialHealth,
                                        boolean direct) {
                                    super.hitTile(b, build, x, y, initialHealth, direct);

                                    build.applySlowdown(0.25f, 240f);
                                        }
                            };
                }});

            }
            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                NHPixmap.createIcons(packer, this);
            }
        };

        restrictionEnzyme = new AncientUnitType("restriction-enzyme") {
            {
                speed = 0.6f;
                drag = 0.1f;
                hitSize = 21f;
                rotateSpeed = 3f;
                health = 3200f;
                armor = 10f;
                fogRadius = 30f;
                stepShake = 0.75f;
                legCount = 4;
                legLength = 22f;
                legGroupSize = 2;
                lockLegBase = true;
                legContinuousMove = true;
                legExtension = -3f;
                legBaseOffset = 7f;
                legMaxLength = 1.1f;
                legMinLength = 0.2f;
                legLengthScl = 0.925f;
                legForwardScl = 0.9075f;
                legMoveSpace = 1.085f;
                hovering = true;
                shadowElevation = 0.22f;
                groundLayer = 74f;
                faceTarget = false;

                abilities.add(new AdaptedHealAbility(150, 900, hitSize * 1.5f, healColor).modify(a -> {
                    a.selfHealReloadTime = 420;
                    a.selfHealAmount /= 16;
                }), new TurretShield() {{
                    radius = hitSize - 4f;
                    angle = 120;
                    regen = 5f;
                    cooldown = 60f * 10f;
                    max = 2000f;
                    width = 22f;
                    drawWidth = 11f;
                    whenShooting = true;
                    chanceDeflect = -1f;
                }}, new ShockWaveAbility(150f, 80f, 60f, healColor).modify(a -> {
                    a.status(NHStatusEffects.emp1, 45f);
                    a.maxSpeed = 0.1f;
                    a.boltNum = 0;
                    a.boltWidth = 1;
                    a.shootSound = Sounds.explosionDull;
                }));

                weapons.add(ancientPrism);

                parts.add(new RegionPart("-sustainer-1") {{
                    layerOffset = -0.001f;
                    heatLayerOffset = 0;

                    under = mirror = outline = true;
                    x = 6.5f;
                    y = -6.5f;

                    moveX = -7.25f;
                    moveY = 7.25f;
                    heatLightOpacity = 0.75f;

                    heatColor = Pal.techBlue;
                    progress = PartProgress.warmup;
                    heatProgress = PartProgress.warmup.compress(0.85f, 0.975f);
                }});

                parts.add(new RegionPart("-sustainer-2") {{
                    layerOffset = -0.001f;
                    heatLayerOffset = 0;

                    under = mirror = outline = true;
                    x = 6.5f;
                    y = 6.5f;

                    moveX = -7.25f;
                    moveY = -7.25f;
                    heatLightOpacity = 0.75f;

                    heatColor = Pal.techBlue;
                    progress = PartProgress.warmup;
                    heatProgress = PartProgress.warmup.compress(0.85f, 0.975f);
                }});
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                NHPixmap.createIcons(packer, this);
            }
        };

        macrophage = new AncientUnitType("macrophage") {
            {
                aiController = SurroundAI::new;
                constructor = EntityMapping.idMap[3];
                fogRadius = 40f;
                outlineRadius = 4;

                faceTarget = false;

                lightRadius = 20f;
                lightOpacity = 0.1f;

                lowAltitude = flying = true;
                health = 8000;
                armor = 22;
                hitSize = 36f;
                drag /= 5f;

                rotateSpeed = 1.4f;
                speed = 3.75f;
                accel = 0.16f;

                engineOffset = 15f;
                engineSize = -1;
                strafePenalty = 0.3f;

                abilities.add(new AdaptedHealAbility(200, 1200, hitSize * 2f, healColor).modify(a -> {
                    a.selfHealReloadTime = 640;
                    a.selfHealAmount /= 12;
                }), new TurretShield() {{
                    radius = hitSize + 16f;
                    angle = 130;
                    regen = 7f;
                    cooldown = 60f * 10f;
                    max = 3000f;
                    width = 24f;
                    drawWidth = 12f;
                    whenShooting = true;
                    chanceDeflect = -1f;
                }});

                addEngine(-1.5f, -22.75f, 0, 5f, true);
                addEngine(-10.5f, -22.5f, 0, 3f, true);
                addEngine(-5.25f, -22.75f, 0, 4f, true);

                weapons.add(copyAndMove(new Weapon(NewHorizon.name("ancient-pulse-laser")) {
                    {
                        shoot = new ShootPattern() {{
                            shots = 24;
                            shotDelay = 2f;
                        }
                        };

                        heatColor = NHColor.ancientHeat;
                        targetInterval = 30;
                        targetSwitchInterval = 240;

                        mirror = false;
                        rotate = true;
                        predictTarget = false;
                        rotateSpeed = 1.75f;

                        shootY = 10;
                        shootX = 2.5f;
                        shake = 1;
                        shootSound = NHSounds.laser5;
                        recoil = 1f;
                        inaccuracy = 0;
                        xRand = 1f;

                        reload = 390;
                        bullet = new RailBulletType() {
                            {
                                length = 320f;
                                damage = 160f;

                                hitColor = NHColor.ancientLightMid;
                                hitEffect = endEffect = Fx.hitBulletColor;
                                pierceDamageFactor = 0.4f;

                                status = NHStatusEffects.emp1;
                                statusDuration = 180f;

                                smokeEffect = Fx.colorSpark;

                                endEffect = FxPresets.triEnd;

                                shootEffect = FxPresets.triShoot;

                                lineEffect = FxBuilder.triLine(7, 1f, 0f);
                            }

                            @Override
                            public void hitTile(
                                    Bullet b,
                                    Building build,
                                    float x,
                                    float y,
                                    float initialHealth,
                                    boolean direct) {
                                super.hitTile(b, build, x, y, initialHealth, direct);

                                build.applySlowdown(0.25f, 180f);
                                    }
                        };
                    }

                    @Override
                    protected void shoot(
                            Unit unit,
                            WeaponMount mount,
                            float shootX,
                            float shootY,
                            float rotation) {
                        super.shoot(unit, mount, shootX, shootY, rotation);

                        mount.retarget = targetSwitchInterval;
                            }
                }, -10f, -9f));
                weapons.add(copyAndMove(ancientPulseLaserSmall, 10.75f, -3.25f));
                weapons.add(copyAndMove(ancientPulseLaserSmall, 7.25f, -14f));
                weapons.add(copyAndMoveAnd(ancientPrism, 8.55f, -8.5f, w -> {
                    w.layerOffset = -1f;
                    w.reload += 60f;
                    w.rotateSpeed += 0.35f;
                }));

                targetFlags = new BlockFlag[]{BlockFlag.turret, BlockFlag.factory, BlockFlag.reactor, BlockFlag.generator, null, BlockFlag.core};
            }

            @Override
            public void load() {
                super.load();
            }

            @Override
            public void drawBody(Unit unit) {
                applyColor(unit);

                Draw.rect(region, unit.x, unit.y, unit.rotation - 90);

                Tmp.v1.trns(unit.rotation, Mathf.clamp(unit.vel.len2() / (speed * speed / 3f)) * -4f);
                Draw.rect(legRegion, unit.x + Tmp.v1.x, unit.y + Tmp.v1.y, unit.rotation - 90);

                Draw.reset();
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                NHPixmap.createIcons(packer, this);
            }
        };

        lymph = new AncientUnitType("lymph") {{
            speed = 0.6f;
            drag = 0.1f;
            hitSize = 30f;
            rotateSpeed = 3f;
            health = 8000f;
            armor = 32f;
            fogRadius = 64f;
            legCount = 6;
            legLength = 24.2f;
            legGroupSize = 3;

            lockLegBase = true;
            legContinuousMove = true;

            legLengthScl = 0.97f;
            legForwardScl = 0.95f;
            legMoveSpace = 0.8f;

            rippleScale = 2f;
            stepShake = 0.5f;

            legExtension = 6f;
            legBaseOffset = 12.8f;

            legMaxLength = 1.05f;
            legMinLength = 0.25f;

            baseLegStraightness = -0.36f;
            //legStraightness = -0.09F;
            legStraightLength = 1.25f;

            legPairOffset = 0.5f;
            hovering = false;
            shadowElevation = 0.22f;
            groundLayer = 74f;
            faceTarget = true;
            abilities.add(new AdaptedHealAbility(450, 900, hitSize * 1.5f, healColor).modify(a -> {
                a.selfHealReloadTime = 420;
                a.selfHealAmount /= 16;
            }), new TurretShield() {
                {
                    radius = hitSize + 8f;
                    angle = 240;
                    regen = 12f;
                    cooldown = 60f * 10f;
                    max = 6000f;
                    width = 22f;
                    drawWidth = 11f;
                    whenShooting = false;
                    chanceDeflect = -1f;
                }
                @Override
                public void update(Unit unit){
                    if(data < max){
                        data += Time.delta * regen;
                    }

                    if(unit.isShooting()){
                        alpha = Math.max(alpha - Time.delta / 10f, 0f);
                        widthScale = Mathf.lerpDelta(widthScale, 0f, 0.11f);
                        return;
                    }
                    super.update(unit);
                }
            }, new ShockWaveAbility(150f, 80f, 120f, healColor).modify(a -> {
                a.status(NHStatusEffects.emp1, 45f);
                a.maxSpeed = 0.1f;
                a.boltNum = 0;
                a.boltWidth = 1;
                a.shootSound = Sounds.explosionDull;
            }));
            weapons.add(new LymphWeapon());
            weapons.add(new Weapon(NewHorizon.name("lymph-turret1")) {{
                mirror = true;
                rotate = false;
                top = true;
                // display = false;
                x = -1.2f;
                y = -2f;
                reload = 6f;
                targetInterval = 8f;
                targetSwitchInterval = 8f;
                rotateSpeed = 8;
                shootCone = 30f;
                layerOffset = 10f;
                shootSound = NHSounds.shootGauss1;
                shoot =
                        new ShootMulti(
                                new ShootBarrel() {{
                                    shots = 2;
                                    barrels =
                                            new float[]{
                                                10, -1, 0,
                                                10, -1, 0
                                            };
                                }},
                                new ShootPattern() {{
                                    shots = 1;
                                    shotDelay = 4.5f;
                                }});
                bullet = new NHBasicBulletType() {{
                            damage = 120f;
                            buildingDamageMultiplier = 0.8f;
                            shieldDamageMultiplier = 1.5f;

                            speed = 8f;
                            lifetime = 40f;

                            width = 8f;
                            height = 42f;

                            shrinkX = 0;

                            trailWidth = 1.7f;
                            trailLength = 9;

                            trailColor =
                                    backColor =
                                            hitColor =
                                                    lightColor =
                                                            lightningColor = NHColor.ancient;
                            frontColor = Color.white;

                            shootEffect = FxBuilder.square(backColor, 45f, 5, 18, 4);
                            frontColor = backColor.cpy().lerp(Color.white, 0.35f);

                            despawnEffect =
                                    hitEffect = FxBuilder.square(backColor, 85f, 5, 32, 5);

                            status = NHStatusEffects.emp2;
                            statusDuration = 30f;

                            pierceCap = 2;
                }};
            }});
        }};

        laugra = new AncientUnitType("laugra") {
            {
                crushDamage = 20;

                health = 22000;
                armor = 45;
                rotateSpeed = 3f;
                speed = 1.75f;

                squareShape = true;
                omniMovement = false;
                rotateMoveFirst = true;
                envDisabled = Env.none;
                hitSize = 50f;

                accel = 0.25f;

                treadRects = new Rect[]{new Rect(-85f, -104f, 28f, 208f)};

                hoverable = hovering = true;

                Weapon w = (ancientSecTurret.copy());

                abilities.add(new AdaptedHealAbility(800, 1200, hitSize * 2f, healColor).modify(a -> {
                    a.selfHealReloadTime = 640;
                    a.selfHealAmount /= 12;
                }));

                weapons.add(copyAndMove(w, 18.5f, 11f), copyAndMove(w, 18.5f, -13f));
                weapons.add(new Weapon(NewHorizon.name("laugra-turret")) {{
                    x = y = 0;
                    rotate = true;
                    rotateSpeed = 3.5f;
                    mirror = alternate = false;
                    layerOffset = 0.15f;

                    shootWarmupSpeed /= 2f;
                    minWarmup = 0.9f;

                    recoil = 2.25f;
                    shake = 8f;
                    reload = 180f;

                    shootY = 25;

                    cooldownTime = 45f;
                    heatColor = NHColor.ancientHeat;

                    shoot = new ShootAlternate() {{
                        shots = 2;
                        shotDelay = 0f;
                        spread = 12.3f;
                    }
                    };

                    inaccuracy = 1.3f;
                    shootSound = NHSounds.shootFlak1;

                    bullet = UnitBullets.veil_laugra.copy();
                    bullet.hitSound = Sounds.explosionQuad;

                    parts.add(
                            new RegionPart("-panel") {{
                                outline = mirror = true;
                                x = y = 0;
                                moveX = -2;
                                moveRot = -6f;
                                moveY = -2f;
                                progress = PartProgress.warmup;
                            }},
                            new RegionPart("-barrel") {{
                                under = outline = true;
                                x = y = 0;
                                moveY = -6f;
                                progress = PartProgress.recoil;
                            }},
                            new HaloPart() {{
                                shapes = 1;
                                layer = Layer.bullet + 1f;
                                x = 0;
                                y = -32f;
                                color = NHColor.ancient;
                                hollow = true;
                                sides = 4;
                                stroke = 0f;
                                strokeTo = 1.1f;
                                radiusTo = 6f;
                                rotateSpeed = 1.2f;

                                progress =
                                        PartProgress.warmup.blend(
                                                PartProgress.reload, 0.3f);
                            }});
                }
                });
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                NHPixmap.createIcons(packer, this);
            }
        };

        pester = new AncientUnitType("pester") {
            {
                trailScl = 2f;
                fogRadius = 70;

                outlineRadius += 1;
                engineOffset = 45.25f;
                engineSize = -1;

                abilities.add(new MoveEffectAbility() {{
                    minVelocity = 0;
                    rotateEffect = false;
                    effectParam = engineSize;
                    parentizeEffects = true;
                    teamColor = true;
                    display = false;

                    y = -engineOffset;
                    effect = new Effect(33, b -> {
                        Draw.color(b.color);
                        Angles.randLenVectors(b.id, (int) (b.rotation / 8f), b.rotation / 5f + b.rotation * 2f * b.fin(), (x, y) -> {
                            Fill.circle(b.x + x, b.y + y, b.fout() * b.rotation / 2.25f);
                        });
                    });
                }});

                abilities.add(new ShieldArcAbility() {{
                    radius = 160f;
                    angle = 270;
                    regen = 50f;
                    cooldown = 60f * 10f;
                    max = 100000f;
                    width = 15f;
                    whenShooting = false;
                    chanceDeflect = -1f;
                }}, new AdaptedHealAbility(1500, 900, hitSize * 2f, healColor).modify(a -> {
                    a.selfHealReloadTime = 480;
                    a.selfHealAmount /= 8;
                }));

                /*class PestEngine extends UnitEngine {
                    float triScl = 1;

                    public PestEngine(float x, float y, float radius, float rotation, float triScl) {
                        super(x, y, radius, rotation);
                        this.triScl = triScl;
                    }

                    public PestEngine(float x, float y, float radius, float rotation) {
                        super(x, y, radius, rotation);
                    }

                    public void draw(Unit unit) {
                        UnitType type = unit.type;
                        float scale = type.useEngineElevation ? unit.elevation : 1f;

                        if (scale <= 0.0001f) return;

                        float rot = unit.rotation - 90;

                        Color color = unit.team.color;

                        Tmp.v1.set(x, y).rotate(rot).add(unit);
                        float ex = Tmp.v1.x, ey = Tmp.v1.y;

                        Draw.color(color);
                        Fill.circle(
                                ex,
                                ey,
                                (radius + Mathf.absin(Time.time, 4f, radius / 4f)) * scale
                        );

                        float ang = Time.time * 1.5f;
                        for (int i : Mathf.signs) {
                            DrawFunc.tri(ex, ey, radius / 3f * triScl, radius * 2.35f * triScl, ang + 90 * i);
                        }

                        ang *= -1.5f;
                        for (int i : Mathf.signs) {
                            DrawFunc.tri(ex, ey, radius / 4f * triScl, radius * 1.85f * triScl, ang + 90 * i);
                        }

                        Draw.color(Color.white);
                        Fill.circle(
                                ex,
                                ey,
                                (radius + Mathf.absin(Time.time, 4f, radius / 4f)) * 0.785f * scale
                        );

                        Draw.color(Color.black);
                        Fill.circle(
                                ex,
                                ey,
                                (radius + Mathf.absin(Time.time, 4f, radius / 4f)) * 0.7f * scale
                        );

//					Draw.z(z);
                    }
                }*/

                engines.add(new AncientEngine.PestEngine(0f, -engineOffset, 16f, -90f));
                engines.add(new AncientEngine.PestEngine(0f, -115, 6f, -90f, 0.3f));

                engines.add(new AncientEngine(0f, -engineOffset, 16f, -90f) {{
                    forceZ = Layer.flyingUnit - 1f;
                    alphaBase = alphaSclMin = 1;
                }});
                engines.add(new AncientEngine(0f, -115, 8f, -90f, 0.3f) {{
                    forceZ = Layer.flyingUnit - 1f;
                    alphaBase = alphaSclMin = 1;
                }});
                engineLayer = Layer.effect + 0.005f;

                Weapon laser = new Weapon(NewHorizon.name("pester") + "-laser") {{
                    mirror = true;
                    rotateSpeed = 2.15f;
                    rotate = true;

                    parts.add(
                            new RegionPart("-shooter") {{
                                layerOffset = 0.05f;

                                moveY = 7.5f;
                                progress = PartProgress.warmup;
                            }},
                            new RegionPart("-top") {{
                                layerOffset = 0.075f;
                                outline = false;
                            }});

                    shootSound = NHSounds.laser5;
                    reload = 60f;
                    shootWarmupSpeed = 0.05f;
                    shoot =
                            new AdaptedShootHelix() {{
                                flip = true;
                                shots = 5;
                                mag = 1.15f;
                                scl = 6f;
                                shotDelay = 3.3f;
                                offset = Mathf.PI2 * 12;

                                firstShotDelay = 10f;
                            }};

                    shootY = 9;
                    velocityRnd = 0.075f;

                    bullet = UnitBullets.pester_ancientShot;
                }};

                Weapon pdf = new PesterPointDefenseWeapon(engineOffset);

                weapons.add(copyAndMove(laser, 34.5f, 1.25f));
                weapons.add(copyAndMove(laser, 30f, -74.5f));
                weapons.add(ancientLightningBallTurret);
                weapons.add(new Weapon() {{
                    y = -engineOffset;
                    x = 0;

                    shootSound = Sounds.beamLustre;
                    rotationLimit = 5f;
                    rotateSpeed = 0.75f;
                    rotate = true;
                    mirror = false;
                    continuous = true;
                    predictTarget = false;

                    reload = 480f;
                    shootCone = 5f;

                    bullet =
                            new ContinuousLaserBulletType() {
                                {
                                    length = 800f;
                                    lightningColor = hitColor = lightColor = NHColor.ancient;

                                    lifetime = 120f;
                                    width = 8f;

                                    status = NHStatusEffects.entangled;
                                    statusDuration = 30f;

                                    damage = 350;
                                    lightningDamage = 120;
                                    lightning = 2;
                                    lightningLength = lightningLengthRand = 10;

                                    hitEffect = FxPresets.square45_8_45;
                                    shootEffect = Fx.none;
                                    smokeEffect = FxPresets.hugeSmokeGray;

                                    largeHit = true;
                                    backLength += 12f;
                                    frontLength += 20f;

                                    colors =
                                            new Color[]{
                                                Color.white.cpy().a(0), Color.white, Color.white
                                            };
                                }

                                @Override
                                public void init(Bullet b) {
                                    super.init(b);

                                    FxPresets.lightningHitLarge.at(b.x, b.y, b.team.color);
                                    Sounds.shootLaser.at(b);
                                }

                                @Override
                                public void hit(Bullet b, float x, float y) {
                                    hitEffect.at(x, y, b.rotation(), b.team.color);
                                    hitSound.at(x, y, hitSoundPitch, hitSoundVolume);

                                    Effect.shake(hitShake, hitShake, b);

                                    if (fragOnHit) {
                                        createFrags(b, x, y);
                                    }
                                    createPuddles(b, x, y);
                                    createIncend(b, x, y);
                                    createUnits(b, x, y);

                                    if (suppressionRange > 0) {
                                        // bullets are pooled, require separate Vec2 instance
                                        Damage.applySuppression(
                                                b.team,
                                                b.x,
                                                b.y,
                                                suppressionRange,
                                                suppressionDuration,
                                                0f,
                                                suppressionEffectChance,
                                                new Vec2(b.x, b.y));
                                    }

                                    createSplashDamage(b, x, y);

                                    for (int i = 0; i < lightning; i++) {
                                        Lightning.create(
                                                b,
                                                b.team.color,
                                                lightningDamage < 0 ? damage : lightningDamage,
                                                x,
                                                y,
                                                b.rotation()
                                                        + Mathf.range(lightningCone / 2)
                                                        + lightningAngle,
                                                lightningLength
                                                        + Mathf.random(lightningLengthRand));
                                    }

                                    if (!Vars.headless && Mathf.chanceDelta(0.1))
                                        PosLightning.createEffect(
                                                b, Tmp.v1.set(x, y), b.team.color, 1, 2.2f);
                                    if (b.owner instanceof Healthc h) {
                                        h.heal(80);
                                    }
                                }

                                public void applyDamage(Bullet b) {
                                    Damage.collideLine(
                                            b,
                                            b.team,
                                            b.x,
                                            b.y,
                                            b.rotation(),
                                            currentLength(b),
                                            largeHit,
                                            laserAbsorb,
                                            pierceCap);
                                }

                                @Override
                                public void draw(Bullet b) {
                                    float realLength = Damage.findLaserLength(b, length);
                                    float fout =
                                            Mathf.clamp(
                                                    b.time > b.lifetime - fadeTime
                                                            ? 1f
                                                                    - (b.time
                                                                                    - (lifetime
                                                                                            - fadeTime))
                                                                            / fadeTime
                                                            : 1f);
                                    float baseLen = realLength * fout;
                                    float rot = b.rotation();

                                    for (int i = 0; i < colors.length; i++) {
                                        Draw.color(
                                                Tmp.c1
                                                        .set(b.team.color)
                                                        .lerp(
                                                                colors[i],
                                                                (float) i
                                                                        / (colors.length + 1f))
                                                        .mul(
                                                                1f
                                                                        + Mathf.absin(
                                                                                Time.time, 1f,
                                                                                0.1f)));

                                        float colorFin = i / (float) (colors.length - 1);
                                        float baseStroke =
                                                Mathf.lerp(strokeFrom, strokeTo, colorFin);
                                        float stroke =
                                                (width + Mathf.absin(Time.time, oscScl, oscMag))
                                                        * fout
                                                        * baseStroke;
                                        float ellipseLenScl =
                                                Mathf.lerp(
                                                        1 - i / (float) (colors.length),
                                                        1f,
                                                        pointyScaling);

                                        Lines.stroke(stroke);
                                        Lines.lineAngle(
                                                b.x, b.y, rot, baseLen - frontLength, false);

                                        // back ellipse
                                        Drawf.flameFront(
                                                b.x,
                                                b.y,
                                                divisions,
                                                rot + 180f,
                                                backLength,
                                                stroke / 2f);

                                        // front ellipse
                                        Tmp.v1.trnsExact(rot, baseLen - frontLength);
                                        Drawf.flameFront(
                                                b.x + Tmp.v1.x,
                                                b.y + Tmp.v1.y,
                                                divisions,
                                                rot,
                                                frontLength * ellipseLenScl,
                                                stroke / 2f);
                                    }

                                    Tmp.v1.trns(b.rotation(), baseLen * 1.1f);

                                    Drawf.light(
                                            b.x,
                                            b.y,
                                            b.x + Tmp.v1.x,
                                            b.y + Tmp.v1.y,
                                            lightStroke,
                                            b.team.color,
                                            0.7f);
                                    Draw.reset();
                                }
                            };
                }});

                weapons.add(copyAndMove(ancientSecTurret, 42f, 55f));
                weapons.add(copyAndMove(ancientSecTurret, 51.5f, -80.5f));
                weapons.add(copyAndMove(ancientSecTurret, 37f, -95.75f));

                weapons.add(pdf);
                weapons.add(pdf.copy());
                weapons.add(pdf.copy());

                lowAltitude = true;
                itemCapacity = 500;
                health = 220000f;
                speed = 0.45f;
                accel = 0.04f;
                drag = 0.025f;
                flying = true;
                hitSize = 130f;
                armor = 150f;

                rotateSpeed = 0.35f;
                buildSpeed = 10f;
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                NHPixmap.createIcons(packer, this);
            }
        };

        nucleoid = new AncientUnitType("nucleoid") {{
            aiController = FlyingAI::new;
            createScorch = false;
            outlineRadius += 1;

            fogRadius = 120;

            engineOffset = 140.25f;
            engineSize = -1;

            deathExplosionEffect = Fx.none;
            deathSound = NHSounds.unitJumpIn;
            crashDamageMultiplier = 0;
            faceTarget = false;
            lowAltitude = true;
            itemCapacity = 500;
            health = 1000000f;
            speed = 0.175f;
            accel = 0.04f;
            drag = 0.035f;
            flying = true;
            hitSize = 200f;
            armor = 220f;

            rotateSpeed = 0.25f;
            buildSpeed = 20f;

            targetFlags = new BlockFlag[]{BlockFlag.turret, BlockFlag.core, null};

            engines.add(new AncientEngine(-41.25f, -190.5f, 4f, -90));
            engines.add(new AncientEngine(-41.25f, -187f, 6.5f, -90, 0.45f, 0.6f, 2.6f));
            engines.add(new AncientEngine(64f, -170f, 7f, -90));
            engines.add(new AncientEngine(64f, -167f, 7f, -90, 0.45f, 0.6f, 2.6f));

            float o = Mathf.random(5);

            for (float i = -18f; i < 34; i += 2f) {
                engines.add(new AncientEngine(i, -190.5f, 4f, -90, o));
            }

            for (float i = -16; i <= 32.0; i += 6f) {
                engines.add(new AncientEngine(i, -187f, 6.5f, -90, 0.335f, 0.8f, 2.6f) {{
                    phaseOffset = o;
                }});
            }

            abilities.add(new AdaptedHealAbility(3000, 180, 220, healColor).modify(a -> {
                a.selfHealReloadTime = 300;
            }));
            abilities.add(new Ability() {
                {
                    display = false;
                }

                @Override
                public void death(Unit unit) {
                    Effect.shake(unit.hitSize / 10f, unit.hitSize / 8f, unit.x, unit.y);
                    FxPresets.circleOut.at(unit.x, unit.y, unit.hitSize, unit.team.color);
                    jumpTrailOut_nucleoid.at(unit.x, unit.y, unit.rotation, unit.team.color, unit.type);
                    NHSounds.unitJumpIn.at(unit.x, unit.y, 1, 3);
                }
            });
            abilities.add(
                    new ShockWaveAbility(180, 320, 2000, NHColor.ancientLightMid)
                            .status(StatusEffects.unmoving, 300f, NHStatusEffects.scannerDown, 300f,
                                    NHStatusEffects.emp3, 300f, NHStatusEffects.entangled, 300f,
                                    StatusEffects.disarmed, 300f)
                            .modify(a -> {
                                a.knockback = 400;
                                a.shootEffect = new MultiEffect(
                                        FxPresets.circleOut,
                                        FxBuilder.hitSpark(a.hitColor, 55, 40, a.range + 30, 3, 8),
                                        FxPresets.crossBlastArrow45,
                                        FxBuilder.smoothColorCircle(NHColor.ancientLightMid.cpy().a(0.3f), a.range, 60)
                                );
                            }));

            Weapon cannon = new Weapon(NewHorizon.name("ancient-cannon")) {{
                mirror = false;
                layerOffset = 0.01f;
                rotate = true;

                shootSound = Sounds.shootSmite;
                reload = 90f;
                rotateSpeed = 1.55f;
                parts.add(
                        new RegionPart("-barrel") {{
                            under = true;
                            layerOffset = -0.00175f;

                            moveY = -4f;
                            progress = PartProgress.recoil;
                        }});

                shoot =
                        new AdaptedShootHelix() {{
                            shots = 3;
                            mag = 1.15f;
                            scl = 6f;
                            shotDelay = 15f;
                            offset = Mathf.PI2 * 12;
                        }};

                inaccuracy = 1.5f;
                velocityRnd = 0.075f;

                bullet = new NHBasicBulletType() {{
                            lifetime = 50f;
                            trailLength = 14;
                            trailWidth = 1.6f;
                            // tracerStroke -= 0.3f;
                            // tracers = 1;
                            keepVelocity = true;

                            speed = 19f;
                            damage = 400f;

                            // tracerSpacing = 10f;
                            // tracerUpdateSpacing *= 1.25f;

                            hitColor =
                                    backColor = lightColor = lightningColor = NHColor.ancient;
                            trailColor = NHColor.ancientLightMid;
                            frontColor = NHColor.ancientLight;
                            width = 9f;
                            height = 30f;

                            hitSound = Sounds.explosionQuad;
                            despawnShake = hitShake = 18f;

                            pierceArmor = true;
                            pierceCap = 4;

                            smokeEffect = FxPresets.hugeSmokeGray;
                            shootEffect =
                                    EffectWrapper.wrap(FxBuilder.shootLine(33, 28), hitColor);
                            despawnEffect = FxPresets.square45_6_45;
                            hitEffect =
                                    new MultiEffect(
                                            FxPresets.hitSpark, FxPresets.square45_4_45);
                }};
            }};

            parts.add(new RegionPart("-backwings") {{
                outline = true;
                layerOffset = -1f;
                x = -41.5f;
                y = -201f;
            }}, new RegionPart("-backwings") {{
                outline = true;
                layerOffset = -1f;
                x = 27.5f;
                y = -201f;
            }});

            Weapon pds = (copyAnd(
                    ancientPrism,
                    w -> {
                        w.shootStatus = StatusEffects.none;
                        w.reload = 90;
                        w.bullet = w.bullet.copy();
                        if (w.bullet instanceof DelayedPointBulletType) {
                            DelayedPointBulletType b = (DelayedPointBulletType) w.bullet;
                            b.rangeOverride = 960;
                            b.despawnEffect =
                                    EffectWrapper.wrap(FxPresets.circle, b.hitColor, 40);
                            b.damage = 2000;
                            b.lightning = 2;
                            b.lightningDamage = b.damage;
                            b.lightningLength = b.lightningLengthRand = 6;
                            b.fragBullet = b.fragBullet.copy();
                            b.fragBullet.damage = 800;
                        }
                    }));

            weapons.add(copyAndMove(pds, -16.25f, 9.5f));
            weapons.add(copyAndMove(pds, -56.5f, 52.5f));
            weapons.add(copyAndMove(pds, 36.25f, -20.75f));
            weapons.add(copyAndMove(pds, -69.5f, -137f));
            weapons.add(copyAndMove(pds, -46.75f, -159.25f));
            weapons.add(copyAndMove(pds, 36.75f, -166.25f));
            weapons.add(copyAndMove(pds, 68.75f, -77f));

            weapons.add(copyAndMove(cannon, -46.75f, -15.5f));
            weapons.add(copyAndMove(cannon, -46.75f, -15.5f));
            weapons.add(copyAndMove(cannon, -20.25f, 168.5f));
            weapons.add(copyAndMove(cannon, 44.25f, -44f));
            weapons.add((copyAndMoveAnd(
                    ancientLightningBallTurret,
                    5.5f,
                    -168f,
                    w -> {
                        w.mirror = false;

                        w.shoot.shotDelay = 12;
                        w.shoot = w.shoot.copy();
                        w.shoot.shots = 3;

                        NHBasicBulletType Tbullet =
                                (NHBasicBulletType) UnitBullets.nucleoid_ancientBall.copy();
                        AccelBehavior accelModule = Tbullet.findBehavior(AccelBehavior.class);
                        accelModule.velocityBegin += 8f;
                        accelModule.velocityIncrease -= 8f;
                        Tbullet.shootEffect = FxBuilder.blast(NHColor.ancient, 12f);
                        Tbullet.smokeEffect = FxBuilder.shootCircleSmall(NHColor.ancient);
                        Tbullet.fragBullets = 2;
                        w.bullet = Tbullet;
                    })));

            weapons.add(new Weapon(NewHorizon.name("ancient-executor")) {
                {
                    x = 43.5f;
                    y = -109.75f;

                    mirror = false;
                    layerOffset = 0.15f;
                    rotate = true;

                    rotateSpeed = 0.75f;
                    reload = 90f;

                    inaccuracy = 1.5f;
                    velocityRnd = 0.075f;
                    shootSound = NHSounds.shootRailgun1;

                    shoot =
                            new ShootBarrel() {{
                                shots = 2;
                                barrels = new float[]{-20, 31, 0, 20, 31, 0};
                            }};

                    bullet =
                            new NHBasicBulletType() {
                                {
                                    lifetime = 40f;
                                    trailLength = 90;
                                    trailWidth = 3.6f;
                                    // tracers = 2;
                                    // tracerFadeOffset = 20;
                                    keepVelocity = true;

                                    speed = 28f;
                                    damage = 1000f;

                                    // tracerSpacing = 10f;
                                    // tracerUpdateSpacing *= 1.25f;
                                    removeAfterPierce = false;

                                    hitColor =
                                            backColor =
                                                    lightColor =
                                                            lightningColor = NHColor.ancient;
                                    trailColor = NHColor.ancientLightMid;
                                    frontColor = NHColor.ancientLight;
                                    width = 18f;
                                    height = 60f;

                                    homingPower = 0.01f;
                                    homingRange = 300f;
                                    homingDelay = 5f;

                                    hitSound = Sounds.explosionQuad;
                                    despawnShake = hitShake = 18f;

                                    status = NHStatusEffects.entangled;
                                    statusDuration = 1200f;

                                    pierce = pierceArmor = pierceBuilding = true;

                                    lightning = 3;
                                    lightningLength = 6;
                                    lightningLengthRand = 18;
                                    lightningDamage = 400;

                                    smokeEffect =
                                            EffectWrapper.wrap(
                                                    FxPresets.hitSparkHuge, hitColor);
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
                                }

                                @Override
                                public void createFrags(Bullet b, float x, float y) {
                                    super.createFrags(b, x, y);

                                    Bullet bu =
                                            UnitBullets.nucleoid_blackHole.create(b, x, y, 0);
                                }
                            };

                    parts.add(
                            new RegionPart("-barrel") {{
                                outline = true;
                                moveY = -5f;
                                progress = PartProgress.recoil;
                            }});
                }

                @Override
                protected Teamc findTarget(
                        Unit unit, float x, float y, float range, boolean air, boolean ground) {
                    return Units.bestTarget(
                            unit.team,
                            x,
                            y,
                            range,
                            u -> u.checkTarget(air, ground),
                            t -> ground,
                            UnitSorts.strongest);
                        }});
            weapons.add(new Weapon(NewHorizon.name("nucleoid") + "-missile") {{
                reload = 240f;
                xRand = 10f;
                shootY = 75f;

                showStatSprite = false;
                layerOffset = 0.002f;

                shoot =
                        new ShootMulti(
                                new ShootBarrel() {{
                                    shots = 3;
                                    barrels =
                                            new float[]{
                                                -106, 0, 0,
                                                -92, 0, 0,
                                                -120, 0, 0,
                                            };
                                }},
                                new ShootPattern() {{
                                    shots = 15;
                                    shotDelay = 4.5f;
                                }});

                velocityRnd = 0.05f;
                shootSound = NHSounds.shootMissile4;

                bullet =
                        new NHBasicBulletType(9.2f, 500f) {
                            {
                                behavior(new AccelBehavior(3f, 11f, 0.1f, 0.6f));

                                sprite = NHBullets.MISSILE_LARGE;
                                width = 6f;
                                height = 16f;
                                shrinkY = 0f;

                                backColor =
                                        hitColor =
                                                lightColor =
                                                        lightningColor = NHColor.ancient;
                                trailColor = Color.gray;
                                frontColor = NHColor.ancientLight;
                                homingPower = 0.08f;
                                homingDelay = 5f;
                                lifetime = 120f;
                                hitEffect = FxBuilder.instHit(backColor, 2, 30f);
                                despawnEffect = FxBuilder.shootCircleSmall(backColor);

                                lightning = 1;
                                lightningLengthRand = 12;
                                lightningLength = 3;
                                lightningDamage = 300;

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
                mirror = rotate = false;
                parts.add(
                        new RegionPart("-cooler") {{
                            under = outline = true;
                            rotation = -90;
                            y = 63.5f;
                            x = -96.5f;
                            moveY = -7f;
                            progress = PartProgress.smoothReload;
                        }},
                        new RegionPart("-silo") {{
                            under = outline = true;
                            rotation = -90;
                            y = 67.5f;
                            x = -98.75f;
                        }});
            }});
        }};

        ancientProbe = new ProbeUnitType("ancient-probe") {
            {
                aiController = ProbeAI::new;
                controller = u -> new ProbeAI();
                playerControllable = true;
                allowChangeCommands = true;
                commands.add(UnitCommand.moveCommand);
                commands.add(probeProductionCommand);
                defaultCommand = UnitCommand.moveCommand;

                abilities.add(new AdaptedHealAbility(500, 600, hitSize * 1.5f, healColor).modify(a -> {
                    a.selfHealReloadTime = 240;
                    a.selfHealAmount /= 16;
                }));

                bounded = false;
                drawMinimap = false;
                faceTarget = true;

                lightRadius = 20f;
                lightOpacity = 0.1f;

                flying = true;
                health = 7500;
                armor = 30;
                hitSize = 16f;
                itemCapacity = 100;
                mineRange = 30f;
                mineTier = 20;
                mineSpeed = 10;
                mineWalls = true;
                drag /= 3f;

                buildSpeed = 10f;
                fogRadius = 80f;

                targetAir = false;
                targetGround = true;
                isEnemy = false;
                targetPriority = -3f;

                rotateSpeed = 1.7f;
                speed = 2.55f;
                accel = 0.34f;

                engineOffset = 14f;
                engineSize = -1;

                parts.add(new ProbeFactoryPart(this, "-antenna", 0) {{
                    layerOffset = -0.05f;
                    outline = true;
                    moveRot = -45;
                    x = 3.5f;
                    y = -4.5f;
                    moveY = 2.5f;
                    moveX = 1f;
                    progress = PartProgress.warmup.compress(0.35f, 0.65f);
                }});

                parts.add(new ProbeFactoryPart(this, "-antenna", 1) {{
                    layerOffset = -0.05f;
                    outline = true;
                    x = 4.5f;
                    y = -2.5f;

                    moveY = 8;
                    progress = PartProgress.warmup.compress(0.35f, 0.65f);
                }});

                parts.add(new ProbeFactoryPart(this, "-antenna", 2) {{
                    layerOffset = -0.05f;
                    outline = true;
                    moveRot = 45;

                    x = -5f;
                    y = -2.5f;

                    growY = yScl = 0.5f;

                    progress = PartProgress.warmup.compress(0.35f, 0.65f);
                }});

                parts.add(new ProbeFactoryPart(this, "-antenna", 3) {{
                    layerOffset = -0.05f;
                    outline = true;
                    x = -5f;
                    y = -2.5f;

                    growY = yScl = 0.5f;

                    moveY = 7;
                    progress = PartProgress.warmup.compress(0.35f, 0.65f);
                }});

                targetFlags = new BlockFlag[]{BlockFlag.turret, BlockFlag.reactor, BlockFlag.generator, BlockFlag.factory, BlockFlag.core, null};

                float d = Mathf.random(2);
                engines.add(new AncientEngine(-3.25f, -5.25f, 5f, -90, d));
                engines.add(new AncientEngine(2.5f, -5.5f, 5f, -90, d));

                engines.add(new AncientEngine(-3.25f, -5f, 7f, -90).a(0.3f));
                engines.add(new AncientEngine(2.5f, -5f, 7f, -90).a(0.3f));

                weapons.add(new PointDefenseWeapon(NewHorizon.name("pester-secondary-laser")) {{
                    color = NHColor.ancientLightMid;
                    mirror = false;
                    rotate = true;
                    top = true;
                    x = -1f;
                    y = -4.75f;
                    reload = 6f;
                    targetInterval = 8f;
                    targetSwitchInterval = 8f;
                    rotateSpeed = 8;
                    shootCone = 30f;

                    bullet =
                            new BulletType() {{
                                shootEffect = FxBuilder.shootLineSmall(color);
                                hitEffect = FxPresets.lightningHitSmall;
                                hitColor = color;
                                maxRange = 360f;
                                damage = 450f;
                            }};
                }});
            }

            @Override
            public void createIcons(MultiPacker packer) {
                super.createIcons(packer);
                NHPixmap.createIcons(packer, this);
            }
        };

        probeMiningPhantom = new ProbePhantomUnitType("ancient-probe-miner", ancientProbe) {{
            constructor = ProbeMiningEntity::new;
            aiController = ProbeMiningAI::new;
            controller = unit -> new ProbeMiningAI();

            lifetime = Float.MAX_VALUE;
            health = ancientProbe.health * 0.1f;
            armor = ancientProbe.armor;
            hitSize = ancientProbe.hitSize * 0.8f;
            itemCapacity = ancientProbe.itemCapacity;
            mineTier = ancientProbe.mineTier;
            mineSpeed = ancientProbe.mineSpeed;
            mineRange = ancientProbe.mineRange;
            mineFloor = ancientProbe.mineFloor;
            mineWalls = ancientProbe.mineWalls;
            mineHardnessScaling = ancientProbe.mineHardnessScaling;
            speed = ancientProbe.speed;
            accel = ancientProbe.accel;
            drag = ancientProbe.drag;
            flying = true;
            bounded = false;
            targetable = true;
            playerControllable = false;
            logicControllable = false;
            useUnitCap = false;
            drawMinimap = false;
            hidden = true;
            createWreck = false;
            createScorch = false;
        }};

        probeScannerPhantom = new ProbePhantomUnitType("ancient-probe-scanner", ancientProbe) {{
            constructor = ProbeScannerEntity::new;
            aiController = ProbeScannerAI::new;
            controller = unit -> new ProbeScannerAI();

            lifetime = Float.MAX_VALUE;
            health = ancientProbe.health;
            armor = ancientProbe.armor;
            hitSize = ancientProbe.hitSize;
            speed = ancientProbe.speed * 1.35f;
            accel = ancientProbe.accel;
            drag = ancientProbe.drag;
            flying = true;
            bounded = false;
            targetable = true;
            playerControllable = false;
            logicControllable = false;
            useUnitCap = false;
            drawMinimap = false;
            hidden = true;
            createWreck = false;
            createScorch = false;
            weapons.addAll(ancientProbe.weapons);
        }};

        synapticCluster = new SynapticClusterUnitType("synaptic-cluster");

        /*veil = new AncientUnitType("veil") {{
            lowAltitude = true;
            itemCapacity = 300;
            health = 80000.0F;
            speed = 2F;
            accel = 0.04F;
            drag = 0.025F;
            flying = true;
            hitSize = 80.0F;
            armor = 72.0F;
            engineOffset = -1.0F;
            flyingLayer = Layer.flyingUnitLow;
            engineSize = 0F;
            engineLayer = Layer.effect+0.01f;
            rotateSpeed = 1.5F;
            buildSpeed = 2.8f;
            engines.add(new AncientEngine.PestEngine(0f, -1, 6f, -90f));
            engines.add(new AncientEngine(0f, -1, 6f, -90f));
            engines.add(new AncientEngine.PestEngine(0f, -20, 2f, -90f,0f));
            engines.add(new AncientEngine(0f, -20, 2f, -90f));

            engines.add(new AncientEngine(32, -3f, 6.5f, -90, 0.85f, 0.8f, 2.6f){{
                forceZ =Layer.flyingUnitLow - 0.01f;
            }});
            engines.add(new AncientEngine(-32, -3f, 6.5f, -90, 0.85f, 0.8f, 2.6f){{
                forceZ = Layer.flyingUnitLow - 0.01f;
            }});
            abilities.add(new AdaptedHealAbility(50, 600, hitSize * 1.5f, healColor).modify(a -> {
                a.selfHealReloadTime = 420;
                a.selfHealAmount /= 16;
            }), new TurretShield() {{
                radius = hitSize + 10f;
                angle = 120;
                regen = 20f;
                cooldown = 60f * 15f;
                max = 20000f;
                width = 18f;
                drawWidth = 18f;
                whenShooting = false;
                chanceDeflect = -1f;
            }}, new ShockWaveAbility(150f, 80f, 30f, healColor).modify(a -> {
                a.status(NHStatusEffects.emp1, 45f);
                a.maxSpeed = 0.1f;
                a.boltNum = 0;
                a.boltWidth = 1;
                a.shootSound = Sounds.explosionDull;
            }));
            weapons.add(new Weapon(NewHorizon.name("veil-weapon")) {{
                mirror = true;
                rotate = true;
                rotationLimit = 30f;
                rotateSpeed = 0.5f;
                top = true;
                //display = false;
                x = 32f;
                y = 16f;
                reload = 30F;
                targetInterval = 8.0F;
                targetSwitchInterval = 8.0F;
                shootCone = 10f;
                layerOffset = 0.1f;
                shoot = new ShootMulti(new ShootBarrel() {{
                    shots = 1;
                    barrels = new float[]{
                                    0, 4, 0
                            };
                }},
                 new ShootPattern() {{
                     shots = 1;
                     shotDelay = 4.5f;
                }}
                );

                BulletType b= UnitBullets.veil_laugra.copy();
                b.buildingDamageMultiplier = 1.2f;
                b.pierceDamageFactor = 0.6f;
                this.bullet = b;
            }});

        }};*/
    }
}
