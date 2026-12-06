package newhorizon.content.blocks;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.g2d.*;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Rand;
import arc.math.geom.Position;
import arc.math.geom.Rect;
import arc.math.geom.Vec2;
import arc.scene.ui.layout.Scl;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.entities.effect.MultiEffect;
import mindustry.graphics.Pal;
import mindustry.gen.Fire;
import mindustry.graphics.Trail;
import mindustry.type.UnitType;
import mindustry.ui.Fonts;
import newhorizon.expand.entities.UltFire;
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
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.StatusEffects;
import mindustry.entities.Effect;
import mindustry.entities.Lightning;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.type.Category;
import mindustry.type.ItemStack;
import mindustry.world.Block;
import mindustry.world.blocks.defense.AutoDoor;
import mindustry.world.blocks.defense.ForceProjector;
import mindustry.world.blocks.defense.ShieldWall;
import mindustry.world.blocks.defense.Wall;
import mindustry.world.consumers.ConsumeCoolant;
import mindustry.world.draw.*;
import newhorizon.NHSetting;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.content.NHColor;
import newhorizon.content.NHItems;
import newhorizon.content.NHLiquids;
import newhorizon.content.NHStatusEffects;
import newhorizon.expand.block.commandable.AirRaider;
import newhorizon.expand.block.commandable.BombLauncher;
import newhorizon.expand.block.defence.AdaptRegenProjector;
import newhorizon.expand.block.defence.AdaptWall;
import newhorizon.expand.block.defence.ChargeWall;
import newhorizon.expand.block.defence.FireExtinguisher;
import newhorizon.expand.block.defence.LaserWallBlock;
import newhorizon.expand.block.defence.QuantumVortexProjector;
import newhorizon.expand.block.defence.ShieldGenerator;
import newhorizon.expand.block.defence.ShockwaveGenerator;
import newhorizon.expand.bullets.behavior.common.LightningLinkerPreset;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import mindustry.entities.bullet.FlakBulletType;
import newhorizon.util.func.NHFunc;
import newhorizon.util.func.NHInterp;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.OptionalMultiEffect;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.stroke;
import static mindustry.Vars.renderer;
import static mindustry.type.ItemStack.with;

public class DefenseBlock {
    private static final Rand rand = new Rand();

    public static Block
            titaniumWall,
            presstaniumWall, refactoringMultiWall, setonPhasedWall, shapedWall,
            insulatedWall, setonWall, setonWallLarge, heavyDefenceWall, heavyDefenceWallLarge,
            heavyDefenceDoor, heavyDefenceDoorLarge, chargeWall, chargeWallLarge,
            standardRegenProjector, heavyRegenProjector, standardForceProjector, largeShieldGenerator, riftShield,
            plasmaMembrane,
            blaster, fireExtinguisher, bombLauncher, airRaider, laserWall, ancientLaserWall;

    public static void load() {
        titaniumWall = new AdaptWall("titanium-wall") {{
            health = 750;
            armor = 2f;
            maxShareStep = 1;
            damageReduction = 0.05f;
            requirements(Category.defense, with(NHItems.titanium, 12));
        }};
        presstaniumWall = new AdaptWall("presstanium-wall") {{
            health = 1200;
            armor = 2f;
            maxShareStep = 1;
            damageReduction = 0.1f;

            requirements(Category.defense, with(NHItems.presstanium, 10, NHItems.juniorProcessor, 6));
        }};

        refactoringMultiWall = new AdaptWall("refactoring-multi-wall") {{
            health = 1800;
            armor = 4f;
            maxShareStep = 2;
            damageReduction = 0.2f;

            requirements(Category.defense, with(NHItems.metalOxhydrigen, 8, Items.carbide, 12));
        }};

        setonPhasedWall = new AdaptWall("seton-phased-wall") {{
            health = 2400;
            armor = 8f;
            maxShareStep = 2;
            damageReduction = 0.3f;

            requirements(Category.defense, with(NHItems.setonAlloy, 6, NHItems.irayrondPanel, 8));
        }};

        shapedWall = new AdaptWall("shaped-wall") {{
            health = 3000;
            armor = 10f;
            damageReduction = 0.5f;

            crushDamageMultiplier = 0.5f;

            requirements(Category.defense, with(NHItems.nodexPlate, 8, NHItems.ancimembrane, 8));
        }};

        final int healthMult2 = 4;

        insulatedWall = new Wall("insulated-wall") {{
            size = 1;
            health = 300;
            requirements(Category.defense, with(Items.titanium, 10, Items.copper, 5));
            insulated = true;
            absorbLasers = true;
        }};

        setonWall = new Wall("seton-wall") {{
            armor = 15f;
            insulated = true;
            crushDamageMultiplier = 0.15f;
            size = 1;
            health = 1250;
            chanceDeflect = 15f;
            flashHit = true;
            requirements(Category.defense, with(NHItems.irayrondPanel, 10, Items.silicon, 15, NHItems.presstanium, 15));
        }};

        setonWallLarge = new Wall("seton-wall-large") {{
            armor = 15f;
            insulated = true;
            crushDamageMultiplier = 0.15f;
            size = 2;
            health = 1250 * healthMult2;
            chanceDeflect = 15f;
            flashHit = true;
            requirements(Category.defense, with(
                    NHItems.irayrondPanel, 10 * healthMult2,
                    Items.silicon, 15 * healthMult2,
                    NHItems.presstanium, 15 * healthMult2
            ));
        }};

        heavyDefenceWall = new ShieldWall("heavy-defence-wall") {{
            shieldHealth = 1000f;
            breakCooldown = 30f * 10f;
            regenSpeed = 5f;
            glowColor = NHColor.darkEnrColor.cpy().lerp(NHColor.lightSkyFront, 0.3f).a(0.5f);
            consumePower(8f / 60f);
            crushDamageMultiplier = 0.05f;

            outputsPower = false;
            hasPower = true;
            consumesPower = true;
            conductivePower = true;

            armor = 30f;
            size = 1;
            health = 1750;
            absorbLasers = true;
            requirements(Category.defense, with(NHItems.setonAlloy, 10, NHItems.multipleSteel, 20));

            buildType = () -> new ShieldWallBuild() {
                @Override
                public void draw() {
                    Draw.rect(block.region, x, y);

                    if (shieldRadius > 0) {
                        float radius = shieldRadius * mindustry.Vars.tilesize / 2f;

                        Draw.z(Layer.shields);
                        Draw.color(team.color, Color.white, Mathf.clamp(hit));

                        if (renderer.animateShields) {
                            Fill.square(x, y, radius);
                        } else {
                            Lines.stroke(1.5f);
                            Draw.alpha(0.09f + Mathf.clamp(0.08f * hit));
                            Fill.square(x, y, radius);
                            Draw.alpha(1f);
                            Lines.poly(x, y, 4, radius, 45f);
                            Draw.reset();
                        }

                        Draw.reset();
                        Drawf.additive(glowRegion, glowColor, (1f - glowMag + Mathf.absin(glowScl, glowMag)) * shieldRadius, x, y, 0f, Layer.blockAdditive);
                    }
                }
            };
        }};

        heavyDefenceWallLarge = new ShieldWall("heavy-defence-wall-large") {{
            shieldHealth = 1200f * healthMult2;
            breakCooldown = 30f * 10f;
            regenSpeed = 5f * healthMult2;
            glowColor = NHColor.darkEnrColor.cpy().lerp(NHColor.lightSkyFront, 0.3f).a(0.5f);
            consumePower(8f / 60f * healthMult2);

            armor = 30f;
            crushDamageMultiplier = 0.05f;
            outputsPower = false;
            hasPower = true;
            consumesPower = true;
            conductivePower = true;
            size = 2;
            health = 1750 * healthMult2;
            absorbLasers = true;
            requirements(Category.defense, with(NHItems.setonAlloy, 10 * healthMult2, NHItems.multipleSteel, 20 * healthMult2));
        }};

        heavyDefenceDoor = new AutoDoor("heavy-defence-door") {{
            size = 1;
            health = 1750;
            armor = 30f;
            crushDamageMultiplier = 0.05f;
            requirements(Category.defense, with(NHItems.setonAlloy, 10, NHItems.presstanium, 20, NHItems.juniorProcessor, 5));
        }};

        heavyDefenceDoorLarge = new AutoDoor("heavy-defence-door-large") {{
            size = 2;
            health = 1750 * healthMult2;
            armor = 30f;
            openfx = Fx.dooropenlarge;
            closefx = Fx.doorcloselarge;
            crushDamageMultiplier = 0.05f;
            requirements(Category.defense, with(
                    NHItems.setonAlloy, 10 * healthMult2,
                    NHItems.presstanium, 20 * healthMult2,
                    NHItems.juniorProcessor, 5 * healthMult2
            ));
        }};

        chargeWall = new ChargeWall("charge-wall") {{
            requirements(Category.defense, with(NHItems.hadronicomp, 5, NHItems.hyperProcessor, 5));
            size = 1;
            absorbLasers = true;
            range = 120f;
            health = 2500;
            effectColor = NHColor.lightSkyBack;
            armor = 60f;
        }};

        chargeWallLarge = new ChargeWall("charge-wall-large") {{
            requirements(Category.defense, ItemStack.mult(chargeWall.requirements, healthMult2));
            size = 2;
            absorbLasers = true;
            range = 200f;
            health = 2500 * healthMult2;
            effectColor = NHColor.lightSkyBack;
            armor = 80f;
        }};

        standardRegenProjector = new AdaptRegenProjector("standard-regen-projector") {{
            requirements(Category.effect, with(
                    NHItems.presstanium, 60,
                    NHItems.juniorProcessor, 50

            ));
            size = 2;
            health = 1200;
            armor = 8;
            range = 25;
            healPercent = (100 / 15f) / 60f;
            baseHeal = 50f / 60f;

            consumePower(2f);
            consumeLiquid(NHLiquids.xenFluid, 12f / 60f);
            consumeItem(NHItems.phaseFabric).boost();
        }};

        heavyRegenProjector = new AdaptRegenProjector("heavy-regen-projector") {{
            requirements(Category.effect, with(
                    NHItems.multipleSteel, 60,
                    NHItems.seniorProcessor, 50
            ));
            size = 3;
            health = 3000;
            armor = 20;
            range = 40;
            healPercent = (100 / 6f) / 60f;
            baseHeal = 200f / 60f;
            optionalMultiplier = 4f;

            consumePower(5f);
            consumeLiquid(NHLiquids.irdryonFluid, 6f / 60f);
            consumeItem(NHItems.ancimembrane).boost();
        }};

        Effect forceShrink = new Effect(20, e -> {
            color(e.color, e.fout());
            if (Vars.renderer.animateShields) {
                Fill.poly(e.x, e.y, 4, e.rotation * e.fout(), 45f);
            } else {
                stroke(1.5f);
                Draw.alpha(0.09f);
                Fill.poly(e.x, e.y, 4, e.rotation * e.fout(), 45f);
                Draw.alpha(1f);
                Lines.poly(e.x, e.y, 4, e.rotation * e.fout(), 45f);
            }
        }).layer(Layer.shields);

        standardForceProjector = new ForceProjector("standard-shield-generator") {{
            requirements(Category.effect, with(NHItems.juniorProcessor, 150, NHItems.presstanium, 150, Items.carbide, 50));

            size = 2;
            sides = 4;
            health = 1500;
            armor = 10;
            itemCapacity = 20;
            liquidCapacity = 25f;
            shieldRotation = 45f;
            radius = 140f;
            shieldHealth = 2500f;
            cooldownNormal = 10f;
            cooldownBrokenBase = shieldHealth / (5f * 60);
            phaseRadiusBoost = 80f;
            phaseShieldBoost = 2500f;
            itemConsumer = consumeItem(NHItems.zeta).boost();
            consumePower(5f);

            shieldBreakEffect = FxPresets.shieldBreakPoly;

            buildType = () -> new ForceBuild() {
                @Override
                public void onRemoved() {
                    float radius = realRadius();
                    if (!broken && radius > 1f) forceShrink.at(x, y, radius, team.color);
                }
            };
        }};

        largeShieldGenerator = new ForceProjector("large-shield-generator") {{
            requirements(Category.effect, with(NHItems.seniorProcessor, 200, NHItems.presstanium, 200, Items.phaseFabric, 150, NHItems.multipleSteel, 100));

            size = 4;
            sides = 4;
            health = 3000;
            armor = 20;
            itemCapacity = 20;
            liquidCapacity = 50f;
            shieldRotation = 45f;
            radius = 240f;
            shieldHealth = 25000f;
            cooldownNormal = 25f;
            cooldownBrokenBase = shieldHealth / (20f * 60);
            phaseRadiusBoost = 120f;
            phaseShieldBoost = 25000f;
            itemConsumer = consumeItem(NHItems.fusionEnergy).boost();
            consumePower(25f);

            shieldBreakEffect = FxPresets.shieldBreakPoly;

            buildType = () -> new ForceBuild() {
                @Override
                public void onRemoved() {
                    float radius = realRadius();
                    if (!broken && radius > 1f) forceShrink.at(x, y, radius, team.color);
                }
            };
        }};

        riftShield = new ShieldGenerator("rift-shield") {{
            requirements(Category.effect, with(NHItems.setonAlloy, 300, NHItems.ancimembrane, 350, NHItems.seniorProcessor, 400, NHItems.nodexPlate, 300));
        }};

        plasmaMembrane = new QuantumVortexProjector("plasma-membrane") {{
            requirements(Category.effect, with(NHItems.seniorProcessor, 100, NHItems.nodexPlate, 20, Items.phaseFabric, 50, NHItems.multipleSteel, 100));

            size = 2;
            sides = 4;
            health = 1500;
            armor = 10;
            itemCapacity = 20;
            liquidCapacity = 25f;
            shieldRotation = 45f;
            radius = 120f;
            shieldHealth = 5000f;
            cooldownNormal = 12f;
            cooldownLiquid = 2f;
            cooldownBrokenBase = 2.5f;

            // Phase fabric increases shared capacity only; it never changes
            // the connection or display radius.
            phaseRadiusBoost = 0f;
            phaseShieldBoost = 2500f;

            consumePower(12f);
            itemConsumer = consumeItem(Items.phaseFabric).boost();
            coolantConsumer = new ConsumeCoolant(0.1f);
            consume(coolantConsumer).boost().update(false);

            // A quiet expanding lattice pulse for a newly active shared field.
            shieldActivateEffect = new Effect(36f, 800f, e -> {
                float radius = Math.max(e.rotation, 1f);
                float pulse = radius * (0.20f + 0.90f * e.fin());
                Draw.color(e.color, Color.white, 0.35f * e.fout());
                Lines.stroke(2.4f * e.fout());
                Lines.poly(e.x, e.y, 4, pulse, 45f + e.fin() * 8f);

                Draw.color(e.color, Color.white, 0.18f * e.fout());
                Lines.stroke(1f * e.fout());
                Lines.poly(e.x, e.y, 4, radius * (0.62f + 0.30f * e.fin()), 45f - e.fin() * 12f);

                Angles.randLenVectors(e.id, 4, radius * 0.12f + radius * 0.24f * e.fin(), (x, y) -> {
                    Lines.lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), 4f * e.fout());
                });
            }).layer(Layer.shields + 0.01f);

            // Break pulse: the polygon tears outward into short luminous
            // fragments instead of flashing the entire shared shield.
            shieldBreakEffect = new Effect(48f, 1000f, e -> {
                float radius = Math.max(e.rotation, 1f);
                float pulse = radius * (0.72f + 0.48f * e.fin());
                Draw.color(Color.white, e.color, 0.75f * e.fout());
                Lines.stroke(3f * e.fout());
                Lines.poly(e.x, e.y, 4, pulse, 45f + e.fin() * 18f);

                Draw.color(e.color, Color.white, 0.25f * e.fout());
                Lines.stroke(1.2f * e.fout());
                Angles.randLenVectors(e.id, 12, radius * 0.18f, radius * (0.45f + 0.35f * e.fin()), (x, y) -> {
                    float angle = Mathf.angle(x, y);
                    Lines.lineAngle(e.x + x, e.y + y, angle, (8f + 12f * e.fin()) * e.fout());
                });
            }).layer(Layer.shields + 0.01f);
        }};

        blaster = new ShockwaveGenerator("blaster") {{
            requirements(Category.defense, with(NHItems.presstanium, 120, NHItems.juniorProcessor, 120, NHItems.multipleSteel, 30));

            squareSprite = false;
            size = 3;
            chargerOffset = 5.65f;
            rotateOffset = -45f;
            damage = 150;
            lightningDamage = 200;
            generateLiNum = 3;
            generateLiLen = 12;
            generateLenRand = 20;
            gettingBoltNum = 1;
            lightningColor = NHColor.darkEnrColor;
            generateEffect = new MultiEffect(new Effect(40f, 600, e -> {
                color(NHColor.darkEnrColor);
                stroke(e.fout() * 3.7f);
                circle(e.x, e.y, e.fin(Interp.pow3Out) * 240 + 15);
                rand.setSeed(e.id);
                randLenVectors(e.id, 12, 8 + 60 * e.fin(Interp.pow5Out), (x, y) ->
                        Fill.circle(e.x + x, e.y + y, e.fout(Interp.circleIn) * (6f + rand.random(6f)))
                );
                Drawf.light(e.x, e.y, e.fout() * 320f, NHColor.darkEnrColor, 0.7f);
            }), FxBuilder.circleOut(NHColor.darkEnrColor, 120f));
            acceptEffect = new Effect(20f, e -> {
                color(NHColor.darkEnrColor);
                randLenVectors(e.id, 3, 5 + 30 * e.fin(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 4f));
            });
            //blastSound = Sounds.explosionbig;
            status = NHStatusEffects.emp2;
            range = 240;
            health = 1200;
            knockback = 10f;
            consumePower(8f);
            itemCapacity = 30;
            consumeItem(NHItems.zeta, 3);

            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawArcSmelt() {{
                midColor = flameColor = NHColor.darkEnrColor;
                circleStroke = 1.125f;
                circleSpace = 1.9f;
            }}, new DrawDefault());
        }};

        fireExtinguisher = new FireExtinguisher("fire-extinguisher") {{
            size = 3;
            health = 920;
            intensity = 1600;

            consumeItem(NHItems.metalOxhydrigen, 2);
            consumePowerCond(3f, FireExtinguisherBuild::isActive);

            requirements(Category.defense, with(NHItems.juniorProcessor, 60, NHItems.presstanium, 120));
        }};

        airRaider = new AirRaider("air-raider") {{
            requirements(Category.defense, with(NHItems.multipleSteel, 160, NHItems.presstanium, 260, NHItems.juniorProcessor, 200, Items.phaseFabric, 150));

            drawer = new DrawMulti(new DrawRegion("-bottom"), new DrawCrucibleFlame() {{
                alpha = 0.375f;
                particles = 20;
                particleSize = 2.6f;
                particleRad = 7f;
                flameColor = NHColor.darkEnrColor;
                midColor = NHColor.darkEnrColor.cpy().lerp(Color.white, 0.1f);
            }}, new DrawDefault());

            size = 3;
            consumePower(6f);
            health = 4500;
        }};

        bombLauncher = new BombLauncher("bomb-launcher") {{
            requirements(Category.defense, with(NHItems.multipleSteel, 100, NHItems.presstanium, 300, NHItems.juniorProcessor, 200, Items.surgeAlloy, 75));
            //NHTechTree.add(Blocks.massDriver, this);
            size = 3;
            storage = 2;

            bullet = new NHBasicBulletType(0f, 200) {
                LightningLinkerPreset preset = LightningLinkerPreset.apply(this);

                {
                    trailWidth = 4.5f;
                    trailLength = 66;

                    preset.spreadEffect = preset.slopeEffect = Fx.none;
                    trailEffect = FxPresets.hitSparkHuge;
                    trailInterval = 5;

                    backColor = trailColor = hitColor = lightColor = lightningColor = NHColor.thurmixRed;
                    frontColor = NHColor.thurmixRed;
                    preset.randomGenerateRange = 240f;
                    preset.randomLightningNum = 1;
                    preset.linkRange = 120f;
                    preset.range = 200f;

                    drawSize = 20f;

                    drag = 0.0035f;
                    fragLifeMin = 0.3f;
                    fragLifeMax = 1f;
                    fragVelocityMin = 0.3f;
                    fragVelocityMax = 1.25f;
                    fragBullets = 3;
                    fragBullet = new FlakBulletType(3.75f, 50) {{
                        trailColor = lightColor = lightningColor = NHColor.thurmixRed;
                        backColor = NHColor.thurmixRed;
                        frontColor = NHColor.thurmixRed;

                        trailLength = 14;
                        trailWidth = 2.7f;
                        trailRotation = true;
                        trailInterval = 3;

                        trailEffect = FxBuilder.polyTrail(backColor, frontColor, 4.65f, 22f);
                        trailChance = 0f;
                        knockback = 12f;
                        lifetime = 40f;
                        width = 17f;
                        height = 42f;
                        collidesTiles = false;
                        splashDamageRadius = 60f;
                        splashDamage = damage * 0.6f;
                        lightning = 3;
                        lightningLength = 8;
                        smokeEffect = Fx.shootBigSmoke2;
                        hitShake = 8f;
                        //hitSound = Sounds.plasmaboom;
                        status = StatusEffects.sapped;

                        statusDuration = 60f * 10;
                    }};
                    //hitSound = Sounds.explosionbig;
                    splashDamageRadius = 120f;
                    splashDamage = 200;
                    lightningDamage = 40f;

                    collidesTiles = true;
                    pierce = false;
                    collides = false;
                    lifetime = 10;
                    despawnEffect = new OptionalMultiEffect(
                            FxBuilder.crossBlast(hitColor, splashDamageRadius * 0.8f),
                            FxBuilder.blast(hitColor, splashDamageRadius * 0.8f),
                            FxBuilder.circleOut(hitColor, splashDamageRadius * 0.8f)
                    );
                }

                @Override
                public void update(Bullet b) {
                    super.update(b);

                    if (NHSetting.enableDetails() && b.timer(1, 6)) for (int j = 0; j < 2; j++) {
                        NHFunc.randFadeLightningEffect(b.x, b.y, Mathf.random(360), Mathf.random(7, 12), backColor, Mathf.chance(0.5));
                    }
                }

                @Override
                public void draw(Bullet b) {
                    Draw.color(backColor);
                    DrawFunc.surround(b.id, b.x, b.y, size * 1.45f, 14, 7, 11, (b.fin(NHInterp.parabola4Reversed) + 1f) / 2 * b.fout(0.1f));

                    drawTrail(b);

                    color(backColor);
                    Fill.circle(b.x, b.y, size);

                    Draw.z(FxPresets.EFFECT_MASK);
                    color(frontColor);
                    Fill.circle(b.x, b.y, size * 0.62f);
                    Draw.z(FxPresets.EFFECT_BOTTOM);
                    color(frontColor);
                    Fill.circle(b.x, b.y, size * 0.66f);
                    Draw.z(Layer.bullet);

                    Drawf.light(b.x, b.y, size * 1.85f, backColor, 0.7f);
                }
            };

            reloadTime = 300f;

            consumePowerCond(6f, BombLauncherBuild::isCharging);
            consumeItem(NHItems.fusionEnergy, 2);
            itemCapacity = 16;
            health = 1200;
        }};

        ancientLaserWall = new LaserWallBlock("ancient-laser-wall") {{
            size = 2;
            consumePowerCond(80f, LaserWallBuild::canActivate);
            health = 8000;
            range = 800;
            armor = 20f;
            crushDamageMultiplier = 0.025f;

            generateType = new LaserWallBlock.Shooter(300) {
                {
                    Color color = NHColor.ancient;
                    colors = new Color[]{
                            color.cpy().mul(0.9f, 0.9f, 0.9f, 0.3f),
                            color.cpy().mul(1f, 1f, 1f, 0.6f),
                            color,
                            Color.white
                    };
                    hitColor = lightColor = lightningColor = color;
                    width = 4.5f;
                    oscMag = 0.5f;
                    status = NHStatusEffects.entangled;
                    statusDuration = 60f;
                    lightningDamage = 200;
                }

                @Override
                public void hit(Bullet bullet, float x, float y) {
                    super.hit(bullet, x, y);

                    for (int i = 0; i < 2; i++) {
                        Lightning.create(bullet, lightningColor, lightningDamage < 0 ? damage : lightningDamage,
                                x, y, Mathf.range(180), lightningLength + Mathf.random(lightningLengthRand));
                    }
                }
            };

            requirements(Category.defense, with(NHItems.seniorProcessor, 120, NHItems.ancimembrane, 200, NHItems.zeta, 800));
        }};

        laserWall = new LaserWallBlock("laser-wall") {{
            size = 3;
            consumePowerCond(30f, LaserWallBuild::canActivate);
            health = 4000;
            armor = 10f;
            requirements(Category.defense, with(NHItems.juniorProcessor, 120,NHItems.multipleSteel, 80,Items.graphite, 80,NHItems.thorium,80));
        }};

    }
}