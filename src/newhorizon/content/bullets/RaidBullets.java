package newhorizon.content.bullets;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Vec2;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.content.StatusEffects;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.ShrapnelBulletType;
import newhorizon.expand.bullets.type.NHPointBulletType;
import newhorizon.expand.bullets.behavior.point.LightningBehavior;
import mindustry.entities.bullet.ArtilleryBulletType;
import newhorizon.expand.bullets.behavior.common.AccelBehavior;
import newhorizon.expand.bullets.behavior.common.DamageFieldBehavior;
import newhorizon.expand.bullets.drawer.DamageFieldDrawer;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.expand.bullets.behavior.common.MultiTrailBehavior;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Sounds;
import mindustry.content.Items;
import mindustry.gen.Bullet;
import mindustry.gen.Building;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import newhorizon.content.NHBullets;
import newhorizon.content.NHColor;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.content.NHItems;
import newhorizon.content.NHStatusEffects;
import newhorizon.content.NHSounds;
import newhorizon.util.graphic.EffectWrapper;
import newhorizon.expand.bullets.type.raid.BasicRaidBulletType;
import newhorizon.expand.bullets.type.raid.RandomRaidBulletType;
import newhorizon.expand.bullets.trail.RailTrailType;
import newhorizon.expand.bullets.trail.TracerTrailType;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.OptionalMultiEffect;

import static arc.graphics.g2d.Draw.alpha;
import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.lineAngle;
import static arc.graphics.g2d.Lines.stroke;
import static arc.math.Angles.randLenVectors;

public class RaidBullets {
    public static final Rand rand = new Rand();
    public static final Vec2 v = new Vec2();
    public static BulletType
            raid_defaultLight, raid_defaultMedium, raid_defaultHeavy, raid_explosive, raid_rail, raid_empShell, raid_zetaRound,
            raid_empMissile, raid_basic, raid_standard, raid_shieldDestroyer, raid_multiShell_frag, raid_ngtShell, raid_ngtShell_frag,
            raid_phaseShell, raid_synchroThermo, raid_hydroShell, raid_multiShell, raid_fusionShell;

    public static void load() {
        raid_shieldDestroyer = new NHBasicBulletType(22f, 1f, NHBullets.STRIKE) {{
            shieldDamageMultiplier = 3000f;
            hitColor = trailColor = lightningColor = backColor = lightColor = NHColor.ancientLightMid;
            frontColor = NHColor.ancientLight;

            absorbable = hittable = false;
            collides = false;
            shrinkX = shrinkY = 0;
            trailLength = 60;
            trailWidth = 2.2f;

            width = 18f;
            height = 55f;

            hitSoundVolume = 3;
            hitSound = NHSounds.shock;
            suppressionRange = splashDamageRadius;
            suppressionDuration = 600;

            scaledSplashDamage = true;
            splashDamageRadius = 240;
            status = NHStatusEffects.entangled;
            statusDuration = 300f;
            despawnHit = true;

            trailEffect = FxBuilder.polyCloud(backColor, 30f, 8f, 18f, 4);
            trailChance = 0.4f;
            trailInterval = 2;

            hitEffect = FxPresets.square45_8_45;
            despawnEffect = new OptionalMultiEffect(
                    FxPresets.hitSparkHuge,
                    FxBuilder.smoothColorCircle(hitColor, splashDamageRadius + 50f, 95f),
                    FxBuilder.spreadOutSpark(160f, splashDamageRadius + 40f, 72, 4, 72f, 13f, 4f, Interp.pow3Out)
            );
        }};

        raid_standard = new BasicRaidBulletType() {{
            speed = 7f;
            damage = 1000f;
            lifetime = 200f;

            trailEffect = FxPresets.hugeTrail;
            trailParam = 6f;
            trailChance = 0.2f;
            trailInterval = 3;
            trailWidth = 5f;
            trailLength = 55;
            trailInterp = Interp.slope;

            splashDamage = damage;
            splashDamageRadius = 120;
            splashDamagePierce = false;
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
                    }));
            despawnEffect = FxBuilder.circleOut(145f, splashDamageRadius + 15f, 3f);
            shootEffect = EffectWrapper.wrap(FxPresets.missileShoot, hitColor);
            smokeEffect = FxBuilder.instShoot(hitColor, frontColor);

            despawnSound = hitSound = Sounds.explosion;
        }};

        raid_basic = new BasicRaidBulletType();

        raid_defaultLight = new BasicRaidBulletType() {{
            speed = 12f;
            lifetime = 120f;

            damage = 200;

            splashDamageRadius = 15f;
            splashDamage = 200f;

            splashDamagePierce = true;
            scaledSplashDamage = true;
            collides = true;
            collidesGround = true;
            collideFloor = true;
            collidesAir = true;

            hittable = true;
            reflectable = false;
            absorbable = true;

            trailLength = 25;
            trailChance = 1f;
            trailParam = 6;
            drawSize = 120f;
            hitShake = despawnShake = 16f;

            shrinkX = shrinkY = 0;
            height = 55f;
            width = 22f;

            sprite = NHBullets.STRIKE;
            hitSound = Sounds.explosion;

            trailRotation = true;
            trailEffect = FxBuilder.trailLine_raidDefaultLight(25, 15f);

            despawnEffect = new OptionalMultiEffect(
                    FxBuilder.impactSpark(90, 40), FxBuilder.impactSpark(40, 60), FxBuilder.impactSpark(60, 75),
                    FxBuilder.impactCircle(35, 35), FxBuilder.impactCircle(25, 40), FxBuilder.impactCircle(25, 50), FxBuilder.impactCircle(30, 60)
            );
        }};
        raid_defaultMedium = new BasicRaidBulletType() {{
            speed = 13.5f;
            lifetime = 120f;

            damage = 1200;

            splashDamageRadius = 75f;
            splashDamage = 750f;

            splashDamagePierce = true;
            scaledSplashDamage = true;
            collides = false;
            collidesGround = true;
            collideFloor = true;
            collidesAir = true;

            hittable = true;
            reflectable = false;
            absorbable = true;

            trailLength = 30;
            trailChance = 1f;
            trailParam = 7;
            drawSize = 120f;
            hitShake = despawnShake = 20f;

            shrinkX = shrinkY = 0;
            height = 65f;
            width = 32f;

            sprite = NHBullets.STRIKE;
            hitSound = Sounds.explosion;

            trailRotation = true;
            trailEffect = FxBuilder.trailSpark_raidDefaultMedium(25, 18f);

            despawnEffect = new OptionalMultiEffect(
                    FxBuilder.impactSpark(90, 60), FxBuilder.impactSpark(40, 80), FxBuilder.impactSpark(60, 85), FxBuilder.impactSpark(60, 95),
                    FxBuilder.impactCircle(35, 55), FxBuilder.impactCircle(25, 60), FxBuilder.impactCircle(25, 70), FxBuilder.impactCircle(30, 80)
            );
        }};
        raid_defaultHeavy = new BasicRaidBulletType() {{
            speed = 15f;
            lifetime = 120f;

            damage = 2000;

            splashDamageRadius = 100f;
            splashDamage = 1200f;

            splashDamagePierce = true;
            scaledSplashDamage = true;
            collides = false;
            collidesGround = true;
            collideFloor = true;
            collidesAir = true;

            hittable = true;
            reflectable = false;
            absorbable = true;

            trailLength = 40;
            trailChance = 1f;
            trailParam = 8.5f;
            drawSize = 120f;
            hitShake = despawnShake = 25f;

            shrinkX = shrinkY = 0;
            height = 75f;
            width = 40f;

            sprite = NHBullets.STRIKE;
            hitSound = Sounds.explosion;

            trailRotation = true;
            trailEffect = FxBuilder.trailSmoke_raidDefaultHeavy(40f, 18f);

            despawnEffect = new OptionalMultiEffect(
                    FxBuilder.impactSpark(90, 85),
                    FxBuilder.impactSpark(40, 90),
                    FxBuilder.impactSpark(60, 105),
                    FxBuilder.impactSpark(60, 125),
                    FxBuilder.impactSpark(50, 155),
                    FxBuilder.impactCircle(35, 80),
                    FxBuilder.impactCircle(25, 90),
                    FxBuilder.impactCircle(25, 100),
                    FxBuilder.impactCircle(30, 120)
            );
        }};

        raid_explosive = new BasicRaidBulletType() {{
            MultiTrailBehavior trail = new MultiTrailBehavior();
            TracerTrailType tracer = trail.tracer();
            tracer.count = 1;
            tracer.length = 12;
            tracer.width = 4f;
            tracer.randRange = 10f;
            tracer.updateSpacing = 0.75f;
            tracer.teamColor = true;
            trail.replaceVanilla = false;
            behavior(trail);

            speed = 4f;
            lifetime = 120f;

            damage = 5000;

            splashDamageRadius = 125f;
            splashDamage = 300f;

            splashDamagePierce = true;
            scaledSplashDamage = true;
            collides = false;
            collidesGround = false;
            collideFloor = true;
            collidesAir = true;

            hittable = true;
            reflectable = false;
            absorbable = false;

            trailLength = 35;
            trailChance = 1f;
            trailParam = 8;
            drawSize = 120f;
            hitShake = despawnShake = 16f;

            shrinkX = shrinkY = 0;
            height = 48f;
            width = 48f;

            sprite = "large-bomb";
            hitSound = Sounds.explosion;

            trailRotation = true;
            trailEffect = FxBuilder.trailBrownian_raidExplosive(50);

            despawnEffect = new OptionalMultiEffect(
                    FxBuilder.impactSpark(90, 40), FxBuilder.impactSpark(40, 60), FxBuilder.impactSpark(60, 75),
                    FxBuilder.impactCircle(35, 100), FxBuilder.impactCircle(25, 110), FxBuilder.impactCircle(25, 120), FxBuilder.impactCircle(30, 135)
            );
        }};

        raid_rail = new BasicRaidBulletType() {{
            MultiTrailBehavior trail = new MultiTrailBehavior();
            RailTrailType rail = trail.rail();
            rail.count = 2;
            rail.length = 15;
            rail.width = 4f;
            rail.railSpacing = 12f;
            rail.teamColor = true;
            trail.replaceVanilla = false;
            behavior(trail);

            speed = 15f;
            lifetime = 120f;

            damage = 5000;

            splashDamageRadius = 125f;
            splashDamage = 300f;

            splashDamagePierce = true;
            scaledSplashDamage = true;
            collides = false;
            collidesGround = false;
            collideFloor = true;
            collidesAir = true;

            hittable = true;
            reflectable = false;
            absorbable = false;

            drawSize = 120f;
            hitShake = despawnShake = 16f;

            shrinkX = shrinkY = 0;
            height = 60f;
            width = 32f;

            trailLength = -1;
            trailInterval = 1.25f;
            trailParam = 8;
            sprite = NHBullets.STRIKE;
            hitSound = Sounds.explosion;

            trailRotation = true;
            trailEffect = FxBuilder.trailTri_raidRail(15f);

            despawnEffect = new OptionalMultiEffect(
                    FxPresets.hitSpark,
                    FxBuilder.impactCircle(35, 100), FxBuilder.impactCircle(25, 110), FxBuilder.impactCircle(25, 120), FxBuilder.impactCircle(30, 135)
            );
        }};

        raid_empShell = new ArtilleryBulletType() {{
            damage = 75;
            speed = 6.5f;
            lifetime = 150f;
            hitShake = despawnShake = 2f;
            status = NHStatusEffects.emp3;
            hitSound = Sounds.none;

            fragBullet = new NHBasicBulletType() {{
                speed = 0f;
                lifetime = 120f;
                collides = false;
                hittable = absorbable = false;
                damage = 75f;
                buildingDamageMultiplier = 0f;
                hitEffect = despawnEffect = Fx.none;
                lightningColor = NHColor.ancient;

                behavior(new DamageFieldBehavior() {{
                    radius = 16f;
                    radiusGrowth = 0.28f;
                    status = NHStatusEffects.emp3;
                    sparkFx = FxPresets.triSpark2;
                }});
                drawer = new DamageFieldDrawer();
            }};
            fragBullets = 1;

            homingRange = 22f;
            homingPower = 0.13f;

            trailChance = 0.8f;
            trailEffect = FxPresets.triSpark2;

            backColor = lightColor = lightningColor = trailColor = hitColor = NHColor.ancient;
            rangeChange = 45;

            despawnEffect = Fx.none;
            hitEffect = new OptionalMultiEffect(
                    FxBuilder.subEffect(130f, 85f, 12, 30f, Interp.pow2Out, (i, x, y, rot, fin) -> {
                        float fout = Interp.pow2Out.apply(1 - fin);
                        float finpow = Interp.pow3Out.apply(fin);
                        Tmp.v1.trns(rot, 25 * finpow);
                        Draw.color(NHColor.ancient);
                        for (int s : Mathf.signs) {
                            Drawf.tri(x, y, 14 * fout, 30 * Mathf.curve(finpow, 0, 0.3f) * FxBuilder.fout(fin, 0.15f), rot + s * 90);
                        }
                    })
            );
        }};

        raid_zetaRound = new NHBasicBulletType(5.2f, 30f) {{
            damage = 30;
            splashDamage = 160f;
            splashDamageRadius = 16f;
            shieldDamageMultiplier = 0.6f;

            backSprite = "missile-large-back";
            sprite = "mine-bullet";

            height = 9f;
            width = 5.6f;

            frontColor = NHItems.zeta.color;
            backColor = trailColor = hitColor = Pal.bulletYellowBack;

            trailChance = 0.44f;
            trailLength = 12;
            trailWidth = 2f;
            trailEffect = FxPresets.triSpark;
            trailRotation = true;

            shootEffect = Fx.shootBig2;
            smokeEffect = Fx.shootSmokeDisperse;
            hitEffect = despawnEffect = FxPresets.hitSpark;

            despawnShake = 7f;

            speed = 5.2f;
            shrinkY = 0.3f;

            homingDelay = 0f;
            homingRange = 40f;
            homingPower = 0.05f;

            ammoMultiplier = 3f;
            lifetime = 80f;
        }};

        raid_empMissile = new NHBasicBulletType(5.2f, 75f, NHBullets.STRIKE) {{
            behavior(new AccelBehavior(1.4f, 8f, 0.005f, 0.75f));

            width = 7f;
            height = 13f;
            shrinkY = 0f;

            collideFloor = collidesGround = collidesTiles = false;
            ammoMultiplier = 8f;
            backColor = lightningColor = hitColor = Pal.bulletYellowBack;
            lightColor = frontColor = Pal.bulletYellow;
            splashDamageRadius = 12f;
            splashDamage = damage / 3;
            despawnEffect = Fx.smoke;
            hitEffect = FxPresets.hitSpark;
            lifetime = 100f;
            lightningDamage = damage / 2;
            lightning = 2;
            lightningLength = 3;
            lightningLengthRand = 12;

            status = NHStatusEffects.emp2;
            statusDuration = 180f;

            hitSound = despawnSound = Sounds.explosionDull;
            hitSoundVolume = 0.6f;
            hitSoundPitch -= 0.11f;
            hitShake = 1.1f;

            shootEffect = EffectWrapper.wrap(Fx.shootBigSmoke2, 180, true);
            smokeEffect = FxPresets.hugeSmokeGray;
            lightningType = SpecialBullets.lightningAir;

            inaccuracy = 0.3f;

            weaveMag = 3f;
            weaveScale = 3.55f;
            homingDelay = 5f;
            homingPower = 0.25f;
            homingRange = 160f;

            trailColor = NHColor.trail;
            trailWidth = 1f;
            trailLength = 15;
        }};

        raid_hydroShell = new ArtilleryBulletType(3f, 120f) {{
            scaledSplashDamage = true;
            splashDamage = 120f;
            splashDamageRadius = 16f;
            inaccuracy = 4f;

            backColor = hitColor = lightColor = lightningColor = trailColor = Pal.techBlue;
            frontColor = NHColor.lightSkyFront;

            sprite = NHBullets.MINE_BULLET;
            width = height = 10f;
            shrinkX = shrinkY = 0.2f;

            trailWidth = 2.1f;
            trailLength = 16;
            trailInterp = Interp.slope;

            shootEffect = FxBuilder.shootCircleSmall(backColor);
            smokeEffect = Fx.shootSmokeDisperse;

            reloadMultiplier = 1.3f;
            despawnEffect = EffectWrapper.wrap(FxBuilder.circleOut(backColor, splashDamageRadius + 5), backColor);
            hitEffect = FxPresets.circleSplash;
            trailParam = 1.2f;
        }};

        raid_multiShell_frag = new ShrapnelBulletType() {{
            lifetime = 18f;
            length = 25f;
            damage = 180f;
            serrations = 2;
            status = StatusEffects.shocked;
            statusDuration = 60f;
            fromColor = NHColor.lightSkyFront;
            toColor = NHColor.lightSkyBack;
            serrationSpaceOffset = 40f;
            width = 4f;
            despawnEffect = hitEffect = Fx.none;
        }};

        raid_multiShell = new ArtilleryBulletType(6f, 160f) {{
            scaledSplashDamage = true;
            splashDamage = 160f;
            splashDamageRadius = 8f;
            inaccuracy = -1f;

            backColor = hitColor = lightColor = lightningColor = trailColor = NHItems.multipleSteel.color;
            frontColor = NHColor.lightSkyFront;

            sprite = NHBullets.MINE_BULLET;
            width = height = 8f;
            shrinkX = shrinkY = 0.2f;

            trailWidth = 1.8f;
            trailLength = 10;
            trailInterp = Interp.slope;

            shootEffect = FxBuilder.shootCircleSmall(backColor);
            smokeEffect = Fx.shootSmokeDisperse;

            despawnEffect = FxPresets.square45_4_45;
            hitEffect = EffectWrapper.wrap(FxBuilder.lightningHitSmall(backColor), backColor, 10);
            trailParam = 1f;

            NHBullets.frag(this, raid_multiShell_frag, 2, 72f, 36f);
            fragRandomSpread = 0;
        }};

        raid_ngtShell_frag = new ShrapnelBulletType() {{
            lifetime = 18f;
            length = 22f;
            damage = 50f;
            serrations = 2;
            status = StatusEffects.shocked;
            statusDuration = 60f;
            fromColor = NHColor.lightSkyFront;
            toColor = NHColor.lightSkyBack;
            serrationSpaceOffset = 40f;
            width = 5f;
            despawnEffect = hitEffect = Fx.none;
        }};

        raid_ngtShell = new NHBasicBulletType(2f, 250) {{
            impact = true;
            behavior(new AccelBehavior(2f, 0f));

            MultiTrailBehavior trail = new MultiTrailBehavior();
            TracerTrailType tracer = trail.tracer();
            tracer.count = 1;
            tracer.width = 1.2f;
            tracer.randRange = 4f;
            tracer.updateSpacing = 2.3f;
            tracer.length = 32f;
            trail.replaceVanilla = false;
            behavior(trail);

            reloadMultiplier = 0.8f;

            collidesTiles = false;
            collides = false;
            collidesAir = false;
            scaleLife = true;
            hitShake = 1f;
            hitSound = Sounds.explosion;

            scaledSplashDamage = true;
            splashDamage = damage;
            splashDamageRadius = 55;
            inaccuracy = 2;

            lightning = 2;
            lightningLength = 3;
            lightningLengthRand = 6;

            bulletInterval = 3;
            intervalBullets = 1;
            intervalBullet = new NHPointBulletType() {{
                behavior(new LightningBehavior());
                lightColor = lightningColor = NHItems.thermoCoreNegative.color;
                lightningLength = 3;
                lightningLengthRand = 5;
            }};

            backColor = hitColor = lightColor = lightningColor = trailColor = NHItems.thermoCoreNegative.color;
            frontColor = Color.white;

            sprite = NHBullets.MINE_BULLET;
            width = height = 14;
            shrinkX = shrinkY = 0.2f;
            shrinkInterp = Interp.slope;

            trailWidth = 2.6f;
            trailLength = 22;
            trailInterp = Interp.slope;

            shootEffect = FxBuilder.shootCircleSmall(backColor);
            smokeEffect = Fx.shootSmokeDisperse;
            despawnEffect = FxBuilder.blast(backColor, 40);
            hitEffect = FxPresets.hitSparkHuge;

            NHBullets.frag(this, raid_ngtShell_frag, 4, 90f, 45f);
            fragRandomSpread = 0;
        }};

        raid_fusionShell = new ArtilleryBulletType(6f, 180f) {{
            scaledSplashDamage = true;
            splashDamage = 180f;
            splashDamageRadius = 63f;
            inaccuracy = 3f;

            backColor = hitColor = lightColor = lightningColor = trailColor = NHItems.fusionEnergy.color;
            frontColor = Color.white;

            sprite = NHBullets.MINE_BULLET;
            width = height = 10f;
            shrinkX = shrinkY = 0.2f;

            trailWidth = 2f;
            trailLength = 10;
            trailInterp = Interp.slope;

            shootEffect = FxBuilder.shootCircleSmall(backColor);
            smokeEffect = Fx.shootSmokeDisperse;

            despawnEffect = FxBuilder.blast(backColor, splashDamageRadius * 0.66f);
            hitEffect = Fx.none;
            trailParam = 1.15f;
            incendAmount = 2;
            incendChance = 0.7f;
            incendSpread = splashDamageRadius;
        }};

        raid_phaseShell = new NHBasicBulletType(6, 90) {
            {
                behavior(new AccelBehavior(3f, 9f, 0.075f, 0.77f));

                lifetime = 80;

                pierceCap = 2;
                inaccuracy = -1;

                backColor = hitColor = lightColor = lightningColor = trailColor = Items.phaseFabric.color;
                frontColor = Color.white;

                status = NHStatusEffects.emp3;
                statusDuration = 90f;

                shootEffect = EffectWrapper.wrap(FxBuilder.shootLine(30, 30), backColor);
                smokeEffect = Fx.shootSmokeDisperse;
                hitEffect = FxPresets.hitSparkLarge;
                despawnEffect = FxPresets.square45_4_45;

                ammoMultiplier = 6;
                reloadMultiplier = 0.2f;
                buildingDamageMultiplier = 0.75f;

                collidesAir = false;

                width = 12;
                height = 33;
                trailWidth = 2.6f;
                trailLength = 10;
                trailEffect = FxBuilder.instTrail(backColor, 32, false);
                trailParam = 4;
                trailInterval = 4;
            }

            @Override
            public void hitTile(Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
                super.hitTile(b, build, x, y, initialHealth, direct);

                build.applySlowdown(0.2f, statusDuration);
                build.applyHealSuppression(statusDuration);
            }
        };

        raid_synchroThermo = new BasicBulletType(8f, 80f) {{
            lifetime = 48f;

            width = 8f;
            height = 42f;

            shrinkX = 0;

            trailWidth = 1.7f;
            trailLength = 9;

            trailColor = backColor = hitColor = lightColor = lightningColor = NHColor.thermoPst;
            frontColor = backColor.cpy().lerp(Color.white, 0.35f);

            shootEffect = FxBuilder.square(backColor, 45f, 5, 38, 4);
            smokeEffect = Fx.shootBigSmoke;

            despawnEffect = hitEffect = FxPresets.lightningHitLarge;

            lightningDamage = damage;
            lightningLength = 6;
            lightningLengthRand = 12;
            lightning = 3;

            ammoMultiplier = 8;

            reloadMultiplier = 0.8f;

            status = StatusEffects.melting;
            statusDuration = 120f;
        }};

        RandomRaidBulletType.initPool();
    }
}
