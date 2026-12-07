package newhorizon.content.bullets;


import arc.Core;
import arc.graphics.g2d.*;
import arc.math.geom.Position;
import arc.math.geom.Rect;
import arc.scene.ui.layout.Scl;
import arc.struct.Seq;
import arc.util.pooling.Pools;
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
import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.StatusEffects;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import newhorizon.NHSetting;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.bullets.behavior.common.AccelBehavior;
import newhorizon.expand.bullets.behavior.basic.FlakBehavior;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.util.func.NHFunc;
import newhorizon.util.func.NHInterp;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.EffectWrapper;
import newhorizon.util.graphic.OptionalMultiEffect;
import newhorizon.content.NHBullets;
import newhorizon.content.NHColor;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.content.NHItems;
import newhorizon.content.NHStatusEffects;
import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;
import static newhorizon.content.FxPresets.EFFECT_BOTTOM;
import static newhorizon.content.FxPresets.EFFECT_MASK;
import mindustry.gen.Sounds;
import newhorizon.content.*;
import arc.math.Rand;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Lightning;
import mindustry.gen.Bullet;
import mindustry.gen.Hitboxc;
import static arc.graphics.g2d.Lines.lineAngle;
import static newhorizon.content.NHColor.zetaBulletBack;
import static newhorizon.content.NHColor.zetaBulletFront;

public class TurretBullets {
    private static final Rand rand = new Rand();

    public static final Color bloodStarHeat = Items.surgeAlloy.color.cpy().lerp(Color.white, 0.2f);

    public static BulletType
            hyperBlast_linker,
            hyperBlast,
            multipleLauncher_titanium,
            multipleLauncher_thorium,
            multipleLauncher_zeta,
            multipleLauncher_graphite,
            multipleLauncher_presstanium,
            synchro_titanium,
            synchro_tungsten,
            synchro_zeta,
            synchro_fusionEnergy,
            railGun_irayrondPanel,
            railGun_setonAlloy,
            railGun_nodexPlate,
            atomSeparator_beam,
            executor_thermoCorePositive,
            executor_thermoCoreNegative,
            ancientArtillery_fusionEnergy,
            endOfEra_darkEnergy_frag,
            endOfEra_darkEnergy,
            eternity_darkEnergy;

    public static void load() {
        hyperBlast_linker = new NHBasicBulletType() {{
            LightningLinkerPreset preset = LightningLinkerPreset.apply(this);

            preset.effectLightningChance = 0.15f;
            damage = 220;
            backColor = trailColor = lightColor = lightningColor = hitColor = NHColor.thermoPst;
            preset.size = 8f;
            frontColor = NHColor.thermoPst.cpy().lerp(Color.white, 0.25f);
            preset.range = 200f;

            trailWidth = 8f;
            trailLength = 20;

            speed = 5f;

            preset.linkRange = 280f;

            preset.maxHit = 8;
            drag = 0.085f;
            //hitSound = Sounds.explosionbig;
            splashDamageRadius = 120f;
            splashDamage = lightningDamage = damage / 4f;
            lifetime = 50f;

            scaleLife = false;

            despawnEffect = FxBuilder.lightningHitLarge(hitColor);
            hitEffect = new OptionalMultiEffect(
                    FxBuilder.hitSpark(backColor, 65f, 22, splashDamageRadius, 4, 16),
                    FxBuilder.blast(backColor, splashDamageRadius / 2f)
            );
            shootEffect = FxBuilder.hitSpark(backColor, 45f, 12, 60, 3, 8);
            smokeEffect = FxPresets.hugeSmokeGray;
        }};

        hyperBlast = new NHBasicBulletType(3.3f, 400) {{
            lifetime = 60;

            trailLength = 15;
            drawSize = 250f;

            drag = 0.0075f;

            despawnEffect = hitEffect = FxBuilder.lightningHitLarge(NHItems.thermoCorePositive.color);
            knockback = 12f;
            width = 15f;
            height = 37f;
            splashDamageRadius = 40f;
            splashDamage = lightningDamage = damage * 0.75f;
            backColor = lightColor = lightningColor = trailColor = NHItems.thermoCorePositive.color;
            frontColor = Color.white;
            lightning = 3;
            lightningLength = 8;
            smokeEffect = Fx.shootBigSmoke2;
            trailChance = 0.6f;
            trailEffect = FxPresets.trailToGray;
            hitShake = 3f;
            //hitSound = Sounds.beamPlasma;
        }};

        multipleLauncher_titanium = new NHBasicBulletType(4.2f, 20f) {{
            width = height = 8f;
            shrinkY = 0f;
            drag = -0.01f;
            ammoMultiplier = 3f;
            lifetime = 58f;
            inaccuracy = 0f;

            backColor = trailColor = lightColor = Items.titanium.color.cpy().lerp(Color.white, 0.2f);
            frontColor = Items.titanium.color.cpy().lerp(Color.white, 0.2f).cpy().lerp(Color.white, 0.7f);
            hitEffect = FxBuilder.lightningHitSmall(backColor);
            despawnEffect = FxBuilder.shootCircleSmall(backColor);

            if (NHSetting.enableDetails()) {
                trailColor = NHColor.trail;
                trailWidth = 1f;
                trailLength = 12;
            }
            pierceCap = 1;
            splashDamageRadius = 6f;
            splashDamage = damage / 4f;
        }};

        multipleLauncher_thorium = new NHBasicBulletType(4.2f, 34f) {{
            width = height = 8f;
            shrinkY = 0f;
            drag = -0.01f;
            ammoMultiplier = 3f;
            lifetime = 58f;
            inaccuracy = 0f;

            backColor = trailColor = lightColor = Items.thorium.color.cpy().lerp(Color.white, 0.2f);
            frontColor = Items.thorium.color.cpy().lerp(Color.white, 0.2f).cpy().lerp(Color.white, 0.7f);
            hitEffect = FxBuilder.lightningHitSmall(backColor);
            despawnEffect = FxBuilder.shootCircleSmall(backColor);

            if (NHSetting.enableDetails()) {
                trailColor = NHColor.trail;
                trailWidth = 1f;
                trailLength = 12;
            }
            pierceCap = 2;
            knockback = 8f;
            homingPower = 0.08f;
            hitEffect = FxBuilder.instHit(backColor, 2, 30f);
        }};

        multipleLauncher_zeta = new NHBasicBulletType(4.2f, 36f) {{
            width = height = 8f;
            shrinkY = 0f;
            drag = -0.01f;
            ammoMultiplier = 3f;
            lifetime = 58f;
            inaccuracy = 0f;

            backColor = trailColor = lightColor = NHItems.zeta.color.cpy().lerp(Color.white, 0.2f);
            frontColor = NHItems.zeta.color.cpy().lerp(Color.white, 0.2f).cpy().lerp(Color.white, 0.7f);
            hitEffect = FxBuilder.lightningHitSmall(backColor);
            despawnEffect = FxBuilder.shootCircleSmall(backColor);

            if (NHSetting.enableDetails()) {
                trailColor = NHColor.trail;
                trailWidth = 1f;
                trailLength = 12;
            }
            splashDamageRadius = 4f;
            splashDamage = damage / 3f;
            despawnEffect = Fx.smoke;
            hitEffect = FxPresets.hitSpark;
            lightningDamage = damage / 2f;
            lightning = 2;
            lightningLength = 10;
            lightningColor = hitColor = backColor;
        }};

        multipleLauncher_graphite = new NHBasicBulletType(4.2f, 12f) {{
            width = height = 8f;
            shrinkY = 0f;
            drag = -0.01f;
            ammoMultiplier = 3f;
            lifetime = 58f;
            inaccuracy = 0f;

            if (NHSetting.enableDetails()) {
                trailColor = NHColor.trail;
                trailWidth = 1f;
                trailLength = 12;
            }
            splashDamageRadius = 8f;
            splashDamage = damage / 2f;
            hitEffect = Fx.flakExplosion;
            despawnEffect = Fx.flakExplosion;
        }};

        multipleLauncher_presstanium = new NHBasicBulletType(4.2f, 18f) {
            {
                width = height = 8f;
                shrinkY = 0f;
                drag = -0.01f;
                ammoMultiplier = 3f;
                lifetime = 58f;
                inaccuracy = 0f;

                backColor = trailColor = lightColor = NHItems.presstanium.color.cpy().lerp(Color.white, 0.3f);
                frontColor = backColor.cpy().lerp(Color.white, 0.7f);
                hitEffect = FxBuilder.lightningHitSmall(backColor);
                despawnEffect = FxBuilder.shootCircleSmall(backColor);

                if (NHSetting.enableDetails()) {
                    trailColor = NHColor.trail;
                    trailWidth = 1f;
                    trailLength = 12;
                }

                pierceCap = 6;
                homingPower = 0.125f;
                homingRange = 120f;
                splashDamageRadius = 6f;
                splashDamage = damage / 8f;
                ammoMultiplier = 10f;
            }

            @Override
            public void update(Bullet b) {
                if (homingPower > 0.0001f && b.time >= homingDelay) {
                    Teamc target = Units.closestTarget(b.team, b.x, b.y, homingRange, e -> !b.collided.contains(e.id), t -> collidesGround);
                    if (target != null) {
                        b.vel.setAngle(Angles.moveToward(b.rotation(), b.angleTo(target), homingPower * Time.delta * 50f));
                    }
                }

                if (trailChance > 0) {
                    if (Mathf.chanceDelta(trailChance)) {
                        trailEffect.at(b.x, b.y, trailParam, trailColor);
                    }
                }
            }
        };

        synchro_titanium = new NHBasicBulletType(8f, 60f) {{
            lifetime = 35f;
            shieldDamageMultiplier = 0.5f;

            buildingDamageMultiplier = 1f;

            width = 8f;
            height = 42f;
            shrinkX = 0f;

            trailWidth = 1.7f;
            trailLength = 9;

            trailColor = backColor = hitColor = lightColor = lightningColor = NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f);
            frontColor = (NHColor.lightSkyBack.cpy().lerp(Color.royal, 0.45f)).cpy().lerp(Color.white, 0.35f);

            shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
            smokeEffect = Fx.shootBigSmoke;

            despawnEffect = FxBuilder.square(backColor, 85f, 5, 52, 5);
            hitEffect = FxPresets.hitSparkLarge;

            pierceCap = 3;
            ammoMultiplier = 4f;
        }};

        synchro_tungsten = new NHBasicBulletType(7f, 80f) {{
            lifetime = 44f;
            shieldDamageMultiplier = 0.5f;

            buildingDamageMultiplier = 1f;

            width = 8f;
            height = 42f;
            shrinkX = 0f;

            trailWidth = 1.7f;
            trailLength = 9;

            trailColor = backColor = hitColor = lightColor = lightningColor = Items.tungsten.color;
            frontColor = (Items.tungsten.color).cpy().lerp(Color.white, 0.35f);

            shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
            smokeEffect = Fx.shootBigSmoke;

            despawnEffect = FxBuilder.square(backColor, 85f, 5, 52, 5);
            hitEffect = FxPresets.hitSparkLarge;

            pierceCap = 3;
            ammoMultiplier = 4f;
            reloadMultiplier = 0.75f;
            rangeChange = 40f;
            pierceCap = 4;
            ammoMultiplier = 6f;
        }};

        synchro_zeta = new NHBasicBulletType(8f, 120f) {{
            lifetime = 35f;
            shieldDamageMultiplier = 0.7f;

            buildingDamageMultiplier = 1f;

            width = 8f;
            height = 42f;
            shrinkX = 0f;

            trailWidth = 1.7f;
            trailLength = 9;

            trailColor = backColor = hitColor = lightColor = lightningColor = zetaBulletBack;
            frontColor = zetaBulletFront;

            shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
            smokeEffect = Fx.shootBigSmoke;

            despawnEffect = FxBuilder.square(backColor, 85f, 5, 52, 5);
            hitEffect = FxPresets.hitSparkLarge;

            pierceCap = 3;
            ammoMultiplier = 4f;
            despawnEffect = hitEffect = FxBuilder.square(backColor, 85f, 5, 52, 5);
            status = NHStatusEffects.emp2;
            statusDuration = 180f;
            pierceCap = 6;
            ammoMultiplier = 6f;
        }};

        synchro_fusionEnergy = new NHBasicBulletType(7f, 180f) {{
            lifetime = 43f;
            shieldDamageMultiplier = 0.8f;

            buildingDamageMultiplier = 1f;

            width = 8f;
            height = 42f;
            shrinkX = 0f;

            trailWidth = 1.7f;
            trailLength = 9;

            trailColor = backColor = hitColor = lightColor = lightningColor = NHItems.fusionEnergy.color;
            frontColor = (NHItems.fusionEnergy.color).cpy().lerp(Color.white, 0.35f);

            shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
            smokeEffect = Fx.shootBigSmoke;

            despawnEffect = FxBuilder.square(backColor, 85f, 5, 52, 5);
            hitEffect = FxPresets.hitSparkLarge;

            pierceCap = 3;
            ammoMultiplier = 4f;
            frontColor = Color.white;
            splashDamage = 75f;
            splashDamageRadius = 32f;
            despawnEffect = hitEffect =
                new OptionalMultiEffect(FxBuilder.circleOut(backColor, splashDamageRadius * 1.25f), FxPresets.hitSparkLarge);
            ammoMultiplier = 4f;
            reloadMultiplier = 0.75f;
            rangeChange = 40f;
            status = StatusEffects.melting;
            statusDuration = 180f;
            makeFire = true;
        }};

        railGun_irayrondPanel = new NHBasicBulletType(35f, 1750f) {{
            width = 12f;
            height = 36f;
            trailLength = 20;
            shieldDamageMultiplier = 0.1f;
            pierceCap = 3;
            rangeChange = 0f;

            trailWidth = 2f;
            trailInterval = 1f;
            trailRotation = true;

            pierceArmor = pierce = pierceBuilding = true;
            ammoMultiplier = 1f;

            lightningColor = hitColor = backColor = trailColor = lightColor = NHItems.irayrondPanel.color;
            frontColor = NHItems.irayrondPanel.color;
            chargeEffect = FxBuilder.railShoot(NHItems.irayrondPanel.color, 620 + rangeChange + 20, 10, 90, 25);

            lightning = 4;
            lightningLength = 6;
            lightningLengthRand = 10;

            shootEffect = FxBuilder.instShoot(lightningColor, lightningColor.cpy().lerp(Color.white, 0.2f));
            hitEffect = FxBuilder.instHit(lightningColor);
            smokeEffect = Fx.smokeCloud;
            trailEffect = FxBuilder.instTrail(lightningColor, 60, true);
            despawnEffect = new OptionalMultiEffect(FxBuilder.instBomb(lightningColor), FxPresets.hitSparkLarge, FxPresets.square45_6_45);

            lightningDamage = damage / 8f;
            buildingDamageMultiplier = 0.5f;
            hitShake = 8f;
            knockback = 14f;

            hitSound = Sounds.explosion;
            despawnSound = Sounds.explosion;
        }};

        railGun_setonAlloy = new NHBasicBulletType(45f, 500f) {{
            width = 16f;
            height = 50f;
            trailLength = 18;
            shieldDamageMultiplier = 0.2f;
            pierceCap = 6;
            rangeChange = 60f;

            trailWidth = 2f;
            trailInterval = 1f;
            trailRotation = true;

            pierceArmor = pierce = pierceBuilding = true;
            ammoMultiplier = 1f;

            lightningColor = hitColor = backColor = trailColor = lightColor = NHItems.irayrondPanel.color.cpy().lerp(NHColor.deeperBlue, 0.4f);
            frontColor = NHItems.irayrondPanel.color;
            chargeEffect = FxBuilder.railShoot(NHItems.irayrondPanel.color, 620 + rangeChange + 20, 10, 90, 25);

            lightning = 4;
            lightningLength = 6;
            lightningLengthRand = 10;

            shootEffect = FxBuilder.instShoot(lightningColor, lightningColor.cpy().lerp(Color.white, 0.2f));
            hitEffect = FxBuilder.instHit(lightningColor);
            smokeEffect = Fx.smokeCloud;
            trailEffect = FxBuilder.instTrail(lightningColor, 60, true);
            despawnEffect = new OptionalMultiEffect(FxBuilder.instBomb(lightningColor), FxPresets.hitSparkLarge, FxPresets.square45_6_45);

            lightningDamage = damage / 8f;
            buildingDamageMultiplier = 0.5f;
            hitShake = 8f;
            knockback = 14f;

            hitSound = Sounds.explosion;
            despawnSound = Sounds.explosion;
            trailChance = 0.4f;
            splashDamage = 2000f;
            splashDamageRadius = 80f;
            hitEffect = FxBuilder.instHit(lightningColor, 6, 120);
            smokeEffect = FxPresets.hugeSmokeGray;
            trailEffect = FxBuilder.instTrail(lightningColor, 40, true);
            despawnEffect = new OptionalMultiEffect(FxBuilder.instBomb(lightningColor), FxPresets.hitSparkHuge, FxPresets.square45_8_45);
            lightningDamage = damage / 7.5f;
            hitShake = 12f;
            knockback = 22f;
        }};

        railGun_nodexPlate = new NHBasicBulletType(60f, 3250f) {{
            width = 16f;
            height = 50f;
            trailLength = 18;
            shieldDamageMultiplier = 0.5f;
            pierceCap = 2;
            rangeChange = 120f;

            trailWidth = 2f;
            trailInterval = 1f;
            trailRotation = true;

            pierceArmor = pierce = pierceBuilding = true;
            ammoMultiplier = 1f;

            lightningColor = hitColor = backColor = trailColor = lightColor = NHItems.irayrondPanel.color.cpy().lerp(NHColor.darkEnrColor, 0.6f);
            frontColor = NHItems.irayrondPanel.color;
            chargeEffect = FxBuilder.railShoot(NHItems.darkEnergy.color, 620 + rangeChange + 20, 10, 90, 25);

            lightning = 4;
            lightningLength = 6;
            lightningLengthRand = 10;

            shootEffect = FxBuilder.instShoot(lightningColor, lightningColor.cpy().lerp(Color.white, 0.2f));
            hitEffect = FxBuilder.instHit(lightningColor);
            smokeEffect = Fx.smokeCloud;
            trailEffect = FxBuilder.instTrail(lightningColor, 60, true);
            despawnEffect = new OptionalMultiEffect(FxBuilder.instBomb(lightningColor), FxPresets.hitSparkLarge, FxPresets.square45_6_45);

            lightningDamage = damage / 8f;
            buildingDamageMultiplier = 0.5f;
            hitShake = 8f;
            knockback = 14f;

            hitSound = Sounds.explosion;
            despawnSound = Sounds.explosion;
            trailChance = 0.4f;
            lightning = 6;
            lightningLength = 12;
            lightningLengthRand = 20;
            smokeEffect = FxPresets.hugeSmoke;
            trailEffect = FxBuilder.instTrail(lightningColor, 40, true);
            despawnEffect = new OptionalMultiEffect(FxBuilder.instBomb(lightningColor), FxBuilder.sharpBlast(backColor, frontColor, 50f, 90f));
            lightningDamage = damage / 7f;
            splashDamage = 2000f;
            splashDamageRadius = 80f;
            intervalBullets = 2;
            bulletInterval = 5f;
            intervalBullet = new NHPointBulletType() {{
                behavior(new LightningBehavior());
                lightningColor = trailColor = hitColor = lightColor = NHColor.darkEnrColor;
                lightningLength = 4;
                lightningLengthRand = 15;
                damage = 200;
            }};
            buildingDamageMultiplier = 0.75f;
            hitShake = 22f;
            knockback = 32f;
        }};

        atomSeparator_beam = new ContinuousFlameBulletType(300) {
            {
                shake = 3;
                hitColor = flareColor = lightColor = lightningColor = NHColor.lightSkyBack;
                colors = new Color[]{
                        NHColor.lightSkyBack.cpy().mul(0.75f, 0.85f, 1f, 0.65f),
                        NHColor.lightSkyBack.cpy().mul(1f, 1f, 1f, 0.65f),
                        NHColor.lightSkyBack.cpy().lerp(NHColor.deeperBlue, 0.5f),
                        NHColor.deeperBlue
                };
                width = 6;
                length = 380f;
                oscScl = 0.9f;
                oscMag *= 2f;
                lifetime = 35f;
                lightning = 4;
                lightningLength = 2;
                lightningLengthRand = 18;
                flareLength = 75;
                flareWidth = 6;
                hitEffect = FxBuilder.shootCircleSmall(NHColor.lightSkyBack);
                shootEffect = FxBuilder.lightningHitLarge(NHColor.lightSkyBack);
                lightningDamage = damage / 6f;
                despawnHit = false;
                pierceArmor = true;
            }

            @Override
            public void update(Bullet b) {
                super.update(b);

                if (Mathf.chanceDelta(0.11)) for (int i = 0; i < lightning; i++) {
                    Lightning.create(b, lightningColor, lightningDamage < 0 ? damage : lightningDamage, b.x, b.y,
                            b.rotation() + Mathf.range(lightningCone / 2) + lightningAngle,
                            lightningLength + Mathf.random(lightningLengthRand));
                }
            }

            @Override
            public void hit(Bullet b, float x, float y) {
                hitEffect.at(x, y, b.rotation(), hitColor);
                hitSound.at(x, y, hitSoundPitch, hitSoundVolume);

                Effect.shake(hitShake, hitShake, b);

                Lightning.create(b, lightningColor, lightningDamage < 0 ? damage : lightningDamage, x, y,
                        b.rotation() + Mathf.range(lightningCone / 2) + lightningAngle,
                        lightningLength + Mathf.random(lightningLengthRand));
            }
        };

        executor_thermoCorePositive = new NHBasicBulletType(0.85f, 280f, NHBullets.CIRCLE_BOLT) {{
            frontColor = Color.white;
            backColor = lightningColor = trailColor = lightColor = NHItems.thermoCorePositive.color.cpy().lerp(Color.white, 0.15f);

            lightningCone = 360f;
            lightningLength = 4;
            lightningLengthRand = 12;

            shrinkX = shrinkY = 0f;

            hitShake = despawnShake = 2f;
            shootEffect = FxBuilder.shootCircleSmall(backColor);
            smokeEffect = Fx.none;
            trailEffect = Fx.none;
            trailChance = 0f;
            lightRadius = 45f;
            lightOpacity = 0.55f;

            trailLength = 15;
            trailWidth = 2.2f;
            drawSize = 300f;

            behavior(new AccelBehavior(0.1f, 14f, 0.1f, 0.85f));
            lifetime = 64f;
            ammoMultiplier = 4f;
            lightning = 3;
            homingPower = 0.165f;
            homingRange = 600f;
            homingDelay = 33;
            width = height = 9f;
            splashDamageRadius = 30f;
            lightningDamage = damage * 0.65f;
            splashDamage = 0.65f * damage;
            hitEffect = FxBuilder.crossBlast(backColor);
            despawnEffect = FxBuilder.hyperBlast(backColor);
        }};

        executor_thermoCoreNegative = new NHBasicBulletType(3.85f, 200f, "bullet") {{
            frontColor = Color.white;
            backColor = lightningColor = trailColor = lightColor = NHItems.thermoCoreNegative.color;

            lightningCone = 360f;
            lightningLength = 4;
            lightningLengthRand = 12;

            shrinkX = shrinkY = 0f;

            hitShake = despawnShake = 2f;
            shootEffect = FxBuilder.shootCircleSmall(backColor);
            smokeEffect = Fx.none;
            trailEffect = Fx.none;
            trailChance = 0f;
            lightRadius = 45f;
            lightOpacity = 0.55f;

            trailLength = 15;
            trailWidth = 2.2f;
            drawSize = 300f;

            behavior(new AccelBehavior(0.1f, 18f, 0.1f, 0.85f));
            lifetime = 60f;
            knockback = 4f;
            rangeChange = 120f;
            ammoMultiplier = 8f;
            hitShake = despawnShake = 5f;
            lightning = 3;
            width = 11f;
            height = 46f;
            pierceCap = 4;
            splashDamageRadius = 120f;
            lightningDamage = damage * 0.85f;
            splashDamage = 0.85f * damage;
            hitEffect = FxBuilder.lightningHitLarge(backColor);
            despawnEffect = FxBuilder.crossBlast(backColor);
            reloadMultiplier = 1.25f;
            trailWidth = 1.5f;
        }};

        ancientArtillery_fusionEnergy = new NHBasicBulletType(7f, 6000f, NHBullets.MISSILE_LARGE) {{
            shieldDamageMultiplier = 7000f / 6000f;
            backColor = trailColor = lightColor = lightningColor = hitColor = NHColor.ancientLightMid;
            frontColor = NHColor.ancientLight;
            trailEffect = FxPresets.hugeTrail;
            trailParam = 6f;
            trailChance = 0.2f;
            trailInterval = 3;

            lifetime = 200f;
            scaleLife = true;

            trailWidth = 5f;
            trailLength = 55;
            trailInterp = Interp.slope;

            lightning = 6;
            lightningLength = lightningLengthRand = 22;
            splashDamage = damage;
            lightningDamage = damage / 15;
            splashDamageRadius = 120;
            scaledSplashDamage = true;
            despawnHit = true;
            collides = false;

            shrinkY = shrinkX = 0.33f;
            width = 17f;
            height = 55f;

            despawnShake = hitShake = 12f;

            hitEffect = new MultiEffect(
                    FxBuilder.square(hitColor, 200, 20, splashDamageRadius + 80, 10),
                    FxPresets.lightningHitLarge,
                    FxBuilder.hitSpark(hitColor, 130, 85, splashDamageRadius * 1.5f, 2.2f, 10f),
                    FxBuilder.subEffect(140, splashDamageRadius + 12, 33, 34f, Interp.pow2Out, (i, x, y, rot, fin) -> {
                        float fout = Interp.pow2Out.apply(1 - fin);
                        for (int s : Mathf.signs) {
                            Drawf.tri(x, y, 12 * fout, 45 * Mathf.curve(fin, 0, 0.1f) * FxBuilder.fout(fin, 0.25f), rot + s * 90);
                        }
                    })
            );
            despawnEffect = FxBuilder.circleOut(145f, splashDamageRadius + 15f, 3f);

            shootEffect = EffectWrapper.wrap(FxPresets.missileShoot, hitColor);//FxBuilder.blast(hitColor, 45f);
            smokeEffect = FxBuilder.instShoot(hitColor, frontColor);

            despawnSound = hitSound = Sounds.explosion;

            fragBullets = 22;
            fragBullet = new NHBasicBulletType(2f, 300, NHBullets.CIRCLE_BOLT) {{
                width = height = 10f;
                shrinkY = shrinkX = 0.7f;
                backColor = trailColor = lightColor = lightningColor = hitColor = NHColor.ancientLightMid;
                frontColor = NHColor.ancientLight;
                trailEffect = Fx.missileTrail;
                trailParam = 3.5f;
                splashDamage = 80;
                splashDamageRadius = 40;

                lifetime = 18f;

                lightning = 2;
                lightningLength = lightningLengthRand = 4;
                lightningDamage = 30;

                hitSoundVolume /= 2.2f;
                despawnShake = hitShake = 4f;
                despawnSound = hitSound = Sounds.explosionDull;

                trailWidth = 5f;
                trailLength = 35;
                trailInterp = Interp.slope;

                despawnEffect = FxBuilder.blast(hitColor, 40f);
                hitEffect = FxPresets.hitSparkHuge;
            }};

            fragLifeMax = 5f;
            fragLifeMin = 1.5f;
            fragVelocityMax = 2f;
            fragVelocityMin = 0.35f;
        }};

        endOfEra_darkEnergy_frag = new NHBasicBulletType(3.75f, 200, "shell") {{
            behavior(new FlakBehavior());

            trailColor = lightColor = lightningColor = hitColor = NHColor.darkEnrColor;
            backColor = NHColor.darkEnrColor;
            frontColor = NHColor.darkEnrFront;

            trailLength = 14;
            trailWidth = 2.7f;
            trailRotation = true;
            trailInterval = 3;

            trailEffect = FxBuilder.polyTrail(4.65f, 22f);
            trailChance = 0f;
            despawnEffect = hitEffect = FxPresets.darkErnExplosion;
            knockback = 12f;
            lifetime = 90f;
            width = 17f;
            height = 42f;
            collidesTiles = false;
            splashDamageRadius = 60f;
            splashDamage = damage * 0.6f;
            lightning = 3;
            lightningLength = 8;
            smokeEffect = Fx.shootBigSmoke2;
            hitShake = 8f;
            status = StatusEffects.sapped;

            statusDuration = 60f * 10;
        }};

        endOfEra_darkEnergy = new NHBasicBulletType(2.75f, 200) {
            LightningLinkerPreset preset = LightningLinkerPreset.apply(this);

            {
                trailWidth = 4.5f;
                trailLength = 66;

                chargeEffect = new OptionalMultiEffect(
                        new Effect(130f, e -> {
                            Color base = FxBuilder.energyColor(e.color);
                            Color dark = FxBuilder.energyDark(base);
                            rand.setSeed(e.id);
                            randLenVectors(e.id, 12, 140f * e.fout(Interp.pow3Out), (x, y) -> {
                                color(base);
                                float rad = rand.random(9f, 18f);
                                float scl = rand.random(0.6f, 1f);
                                float dx = e.x + scl * x, dy = e.y + scl * y;
                                Fill.circle(dx, dy, e.fin() * rad);
                                color(dark);
                                Draw.z(FxPresets.EFFECT_MASK);
                                Fill.circle(dx, dy, e.fin() * rad / 1.8f);
                                Draw.z(FxPresets.EFFECT_BOTTOM);
                                Fill.circle(dx, dy, e.fin() * rad / 1.8f);
                                Draw.z(Layer.effect);
                                Drawf.light(dx, dy, e.fin() * rad * 1.5f, base, 0.7f);
                            });
                        }),
                        FxPresets.darkEnergyChargeBegin
                );

                preset.spreadEffect = preset.slopeEffect = Fx.none;
                trailEffect = FxPresets.hitSparkHuge;
                trailInterval = 5;

                backColor = trailColor = hitColor = lightColor = lightningColor = NHColor.darkEnrColor;
                frontColor = NHColor.darkEnr;
                preset.randomGenerateRange = 340f;
                preset.randomLightningNum = 3;
                preset.linkRange = 280f;
                preset.range = 800f;

                drawSize = 500f;

                drag = 0.0035f;
                NHBullets.frag(this, endOfEra_darkEnergy_frag, 14, 0.3f, 1f, 0.3f, 1.25f);
                intervalBullets = 2;
                intervalBullet = endOfEra_darkEnergy_frag;
                hitSound = Sounds.explosion;
                splashDamageRadius = 120f;
                splashDamage = 1000;
                lightningDamage = 375f;

                collidesTiles = true;
                pierce = false;
                collides = false;
                ammoMultiplier = 1f;
                lifetime = 300;
                despawnEffect = FxBuilder.energyCircleOut(splashDamageRadius * 1.5f);
                hitEffect = FxPresets.largeDarkEnergyHit;
                shootEffect = FxPresets.darkEnergyShootBig;
                smokeEffect = FxPresets.darkEnergySmokeBig;
                preset.hitSpacing = 3;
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
                DrawFunc.surround(b.id, b.x, b.y, preset.size * 1.45f, 14, 7, 11, (b.fin(NHInterp.parabola4Reversed) + 1f) / 2 * b.fout(0.1f));

                drawTrail(b);

                color(backColor);
                Fill.circle(b.x, b.y, preset.size);

                Draw.z(FxPresets.EFFECT_MASK);
                color(frontColor);
                Fill.circle(b.x, b.y, preset.size * 0.62f);
                Draw.z(FxPresets.EFFECT_BOTTOM);
                color(frontColor);
                Fill.circle(b.x, b.y, preset.size * 0.66f);
                Draw.z(Layer.bullet);

                Drawf.light(b.x, b.y, preset.size * 1.85f, backColor, 0.7f);
            }
        };

        eternity_darkEnergy = new NHBasicBulletType(10f, 1000f) {
            {
                behavior(new AccelBehavior(6f, -5.9f, 0.1f, 0.75f, Interp.pow2));

                drawSize = 1200f;
                width = height = shrinkX = shrinkY = 0;
                collides = false;
                despawnHit = false;
                collidesAir = collidesGround = collidesTiles = true;
                splashDamage = 4000f;

                trailInterp = Interp.pow10Out;

                despawnSound = Sounds.explosionQuad;
                hitSound = Sounds.explosion;
                hitShake = 60;
                despawnShake = 100;
                lightning = 12;
                lightningDamage = 2000f;
                lightningLength = 50;
                lightningLengthRand = 80;

                status = NHStatusEffects.end;
                statusDuration = 1200f;
                //					ammoMultiplier = 0.1f;

                NHBullets.frag(this, endOfEra_darkEnergy, 1, 0.5f, 0.7f, 0.4f, 0.6f);
                /*
                intervalBullet =new AccelBulletType(4f, 2000) {
                {
                    width = 44f;
                    height = 80f;

                    velocityBegin = 2f;
                    velocityIncrease = 11f;
                    accelInterp = NHInterp.inOut;
                    accelerateBegin = 0.045f;
                    accelerateEnd = 0.675f;

                    pierceCap = 3;
                    splashDamage = damage / 4;
                    splashDamageRadius = 24f;

                    trailLength = 30;
                    trailWidth = 3f;

                    lifetime = 100f;

                    trailEffect = FxPresets.trailFromWhite;

                    pierceArmor = true;
                    trailRotation = false;
                    trailChance = 0.35f;
                    trailParam = 4f;

                    homingRange = 640F;
                    homingPower = 0.12f;
                    homingDelay = 6;

                    lightning = 3;
                    lightningLengthRand = 10;
                    lightningLength = 5;
                    lightningDamage = damage / 4;

                    shootEffect = smokeEffect = Fx.none;
                    hitEffect = new OptionalMultiEffect(FxBuilder.hit_darkEnergy_endOfEra(NHColor.darkEnrColor), FxPresets.hitSparkLarge);
                    despawnEffect = new OptionalMultiEffect(
                            FxBuilder.crossBlast(NHColor.darkEnrColor, 80),
                            FxBuilder.circleOut(NHColor.darkEnrColor, 60)
                    );

                    despawnHit = false;

                    rangeOverride = 480f;
                }

                @Override
                public void update(Bullet b) {
                    super.update(b);
                }

                public void updateTrailEffects(Bullet b) {
                    if (trailChance > 0) {
                        if (Mathf.chanceDelta(trailChance)) {
                            trailEffect.at(b.x, b.y, trailRotation ? b.rotation() : trailParam,  NHColor.darkEnrColor);
                        }
                    }

                    if (trailInterval > 0f) {
                        if (b.timer(0, trailInterval)) {
                            trailEffect.at(b.x, b.y, trailRotation ? b.rotation() : trailParam,  NHColor.darkEnrColor);
                        }
                    }
                }

                @Override
                public void hit(Bullet b, float x, float y) {
                    b.hit = true;
                    hitEffect.at(x, y, b.rotation(), NHColor.darkEnrColor);
                    hitSound.at(x, y, hitSoundPitch, hitSoundVolume);

                    Effect.shake(hitShake, hitShake, b);

                    if (splashDamageRadius > 0 && !b.absorbed) {
                        Damage.damage(b.team, x, y, splashDamageRadius, splashDamage * b.damageMultiplier(), collidesAir, collidesGround);

                        if (status != StatusEffects.none) {
                            Damage.status(b.team, x, y, splashDamageRadius, status, statusDuration, collidesAir, collidesGround);
                        }
                    }

                    for (int i = 0; i < lightning; i++)
                        Lightning.create(b,NHColor.darkEnrColor, lightningDamage < 0 ? damage : lightningDamage, b.x, b.y, b.rotation() + Mathf.range(lightningCone / 2) + lightningAngle, lightningLength + Mathf.random(lightningLengthRand));

                    if (!(b.owner instanceof Unit)) return;
                    Unit from = (Unit) b.owner;
                    if (from.dead || !from.isAdded() || from.healthf() > 0.99f) return;
                    FxPresets.chainLightningFade.at(b.x, b.y, Mathf.random(12, 20), NHColor.darkEnrColor, from);
                    from.heal(damage / 8);
                }

                @Override
                public void despawned(Bullet b) {
                    despawnEffect.at(b.x, b.y, b.rotation(), NHColor.darkEnrColor);
                    Effect.shake(despawnShake, despawnShake, b);
                }

                @Override
                public void removed(Bullet b) {
                    if (trailLength > 0 && b.trail != null && b.trail.size() > 0) {
                        Fx.trailFade.at(b.x, b.y, trailWidth, NHColor.darkEnrColor, b.trail.copy());
                    }
                }

                @Override
                public void init(Bullet b) {
                    super.init(b);

                    b.vel.rotate(NHFunc.rand(b.id).random(360));
                }

                @Override
                public void draw(Bullet b) {
                    Tmp.c1.set(NHColor.darkEnrColor).lerp(Color.white, Mathf.absin(4f, 0.3f));

                    if (trailLength > 0 && b.trail != null) {
                        float z = Draw.z();
                        Draw.z(z - 0.01f);
                        b.trail.draw(Tmp.c1, trailWidth);
                        Draw.z(z);
                    }

                    Draw.color(NHColor.darkEnrColor, Color.white, 0.35f);
                    DrawFunc.arrow(b.x, b.y, 5, 35, -6, b.rotation());
                    Draw.color(Tmp.c1);
                    DrawFunc.arrow(b.x, b.y, 5, 35, 12, b.rotation());

                    Draw.reset();
                }
            };
                */
                //bulletInterval = 3f;
                //intervalRandomSpread = 20f;
                //intervalBullets = 2;
                //intervalAngle = 360f;
                //intervalSpread = 360f;

                trailWidth = 12f;
                trailLength = 120;
                ammoMultiplier = 1;

                hittable = false;

                scaleLife = true;
                splashDamageRadius = 400f;
                hitColor = lightColor = lightningColor = trailColor = NHColor.darkEnrColor;
                Effect effect = FxBuilder.crossBlast(hitColor, 420f, 45, 180f);
                despawnEffect = FxBuilder.circleOut(hitColor, splashDamageRadius);
                hitEffect = new OptionalMultiEffect(
                        FxBuilder.blast(hitColor, 200f),
                        new Effect(180f, 600f, e -> {
                            float rad = 120f;

                            float f = (e.fin(Interp.pow10Out) + 8) / 9 * Mathf.curve(Interp.slowFast.apply(e.fout(0.75f)), 0f, 0.85f);

                            Draw.alpha(0.9f * e.foutpowdown());
                            Draw.color(Color.white, e.color, e.fin() + 0.6f);
                            Fill.circle(e.x, e.y, rad * f);

                            e.scaled(45f, i -> {
                                Lines.stroke(7f * i.fout());
                                Lines.circle(i.x, i.y, rad * 3f * i.finpowdown());
                                Lines.circle(i.x, i.y, rad * 2f * i.finpowdown());
                            });

                            Draw.color(Color.white);
                            Fill.circle(e.x, e.y, rad * f * 0.75f);

                            Drawf.light(e.x, e.y, rad * f * 2f, Draw.getColor(), 0.7f);
                        }).layer(Layer.effect + 0.001f),
                        effect,
                        new Effect(260, 460f, e -> {
                            Draw.blend(Blending.additive);
                            Draw.z(Layer.flyingUnit - 0.8f);
                            float radius = e.fin(Interp.pow3Out) * 230;
                            Fill.light(e.x, e.y, circleVertices(radius), radius, Color.clear, Tmp.c1.set(NHColor.darkEnrColor).a(e.fout(Interp.pow10Out)));
                            Draw.blend();
                        })
                );
            }

            @Override
            public void draw(Bullet b) {
                super.draw(b);

                Draw.color(NHColor.darkEnrColor, Color.white, b.fout() * 0.25f);

                float rand = Mathf.randomSeed(b.id, 60f);
                float extend = Mathf.curve(b.fin(Interp.pow10Out), 0.075f, 1f);
                float rot = b.fout(Interp.pow10In);

                float chargeCircleFrontRad = 20;
                float width = chargeCircleFrontRad * 1.2f;
                Fill.circle(b.x, b.y, width * (b.fout() + 4) / 3.5f);

                float rotAngle = b.fdata;

                for (int i : Mathf.signs) {
                    DrawFunc.tri(b.x, b.y, width * b.foutpowdown(), 200 + 570 * extend, rotAngle + 90 * i - 45);
                }

                for (int i : Mathf.signs) {
                    DrawFunc.tri(b.x, b.y, width * b.foutpowdown(), 200 + 570 * extend, rotAngle + 90 * i + 45);
                }

                if (NHSetting.enableDetails()) {
                    float cameraFin = (1 + 2 * DrawFunc.cameraDstScl(b.x, b.y, Vars.mobile ? 200 : 320)) / 3f;
                    float triWidth = b.fout() * chargeCircleFrontRad * cameraFin;

                    for (int i : Mathf.signs) {
                        Fill.tri(
                                b.x, b.y + triWidth,
                                b.x, b.y - triWidth,
                                b.x + i * cameraFin * chargeCircleFrontRad * (23 + Mathf.absin(10f, 0.75f)) * (b.fout() * 1.25f + 1f),
                                b.y
                        );
                    }
                }

                float rad = splashDamageRadius * b.fin(Interp.pow5Out) * Interp.circleOut.apply(b.fout(0.15f));
                Lines.stroke(8f * b.fin(Interp.pow2Out));
                Lines.circle(b.x, b.y, rad);

                Draw.color(Color.white);
                Fill.circle(b.x, b.y, width * (b.fout() + 4) / 5.5f);

                Drawf.light(b.x, b.y, rad, hitColor, 0.5f);
            }

            @Override
            public void init(Bullet b) {
                super.init(b);
                b.fdata = Mathf.randomSeed(b.id, 90);
            }

            @Override
            public void update(Bullet b) {
                super.update(b);
                b.fdata += b.vel.len() / 3f;
            }

            @Override
            public void despawned(Bullet b) {
                super.despawned(b);

                float rad = 120;
                float spacing = 3f;

                Angles.randLenVectors(b.id, 8, splashDamageRadius / 1.25f, (x, y) -> {
                    float nowX = b.x + x;
                    float nowY = b.y + y;

                    //					hitEffect.at(nowX, nowY, 0, hitColor);
                    //					hit(b, nowX, nowY);

                    Vec2 vec2 = new Vec2(nowX, nowY);
                    Team team = b.team;
                    float mul = b.damageMultiplier();
                    Time.run(Mathf.random(6f, 24f) + Mathf.sqrt(x * x + y * y) / splashDamageRadius * 3f, () -> {
                        if (Mathf.chanceDelta(0.4f)) hitSound.at(vec2.x, vec2.y, hitSoundPitch, hitSoundVolume);
                        despawnSound.at(vec2);
                        Effect.shake(hitShake, hitShake, vec2);

                        for (int i = 0; i < lightning / 2; i++) {
                            Lightning.create(
                                    team, lightningColor, lightningDamage, vec2.x, vec2.y, Mathf.random(360f),
                                    lightningLength + Mathf.random(lightningLengthRand)
                            );
                        }

                        hitEffect.at(vec2.x, vec2.y, 0, hitColor);
                        hitSound.at(vec2.x, vec2.y, hitSoundPitch, hitSoundVolume);

                        if (fragBullet != null) {
                            for (int i = 0; i < fragBullets; i++) {
                                fragBullet.create(
                                        team.cores().firstOpt(), team, vec2.x, vec2.y, Mathf.random(360),
                                        Mathf.random(fragVelocityMin, fragVelocityMax), Mathf.random(fragLifeMin, fragLifeMax)
                                );
                            }
                        }

                        if (splashDamageRadius > 0 && !b.absorbed) {
                            Damage.damage(team, vec2.x, vec2.y, splashDamageRadius, splashDamage * mul, collidesAir, collidesGround);

                            if (status != StatusEffects.none) {
                                Damage.status(team, vec2.x, vec2.y, splashDamageRadius, status, statusDuration, collidesAir, collidesGround);
                            }
                        }
                    });
                });
            }
        };
    }
}