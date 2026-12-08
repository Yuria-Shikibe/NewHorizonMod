package newhorizon.content.bullets;


import arc.Core;
import arc.graphics.Blending;
import arc.graphics.g2d.*;
import arc.math.Rand;
import arc.math.geom.Position;
import arc.math.geom.Rect;
import arc.scene.ui.layout.Scl;
import arc.util.pooling.Pools;
import mindustry.entities.Effect;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Fire;
import mindustry.graphics.Trail;
import mindustry.type.UnitType;
import mindustry.ui.Fonts;
import newhorizon.util.graphic.NHTrail;
import newhorizon.util.graphic.NHTrailPolyRenderer;
import newhorizon.util.struct.Vec2Seq;
import static arc.graphics.g2d.Draw.rect;
import static arc.graphics.g2d.Draw.*;
import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.content.Items;
import mindustry.content.StatusEffects;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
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
import newhorizon.expand.bullets.config.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.bullets.behavior.common.AccelBehavior;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.expand.entities.UltFire;
import newhorizon.expand.units.unitEntity.PesterEntity;
import newhorizon.util.func.NHFunc;
import newhorizon.util.func.NHInterp;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.EffectWrapper;
import newhorizon.util.graphic.OptionalMultiEffect;
import newhorizon.content.NHBullets;
import newhorizon.content.NHColor;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.content.NHStatusEffects;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;

public class UnitBullets {
    private static final Effect trailFade_nucleoidBullet = new Effect(600f, e -> {
        if (!(e.data instanceof Trail)) return;
        Trail trail = e.data();
        //lifetime is how many frames it takes to fade out the trail
        e.lifetime = trail.length * 1.4f;

        if (!state.isPaused()) {
            trail.shorten();
            trail.shorten();
        }
        trail.drawCap(e.color, e.rotation * e.foutpow());
        trail.draw(e.color, e.rotation * e.foutpow());
    });
    private static final Effect trailShuttle_nucleoidBlackHole = FxBuilder.shuttleTrail(true);
    public static BulletType
            pester_ancientShot, nucleoid_ancientBall,
            pester_blackHole, nucleoid_blackHole,
            collapser_shot,
            basicSkyFrag, declining_projectile, warper_bolt,
            veil_laugra, saviour_emp,
            sin_annMissile, guardian_shot, guardian_lightningBall;

    public static void load() {
        pester_ancientShot = new NHBasicBulletType(2.85f, 120f) {{
            behavior(
                    new AccelBehavior(8f, -5f, 0.1f, 0.85f),
                    new DrawConfig() {{
                        frontColor = NHColor.ancientLight;
                        backColor = NHColor.ancient;
                        width = 10f;
                        height = 35f;
                        shrinkX = shrinkY = 0;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 126f;
                    }},
                    new ImpactConfig() {{
                        knockback = 2f;
                        hitShake = despawnShake = 5f;
                    }},
                    new StatusConfig() {{
                        status = NHStatusEffects.entangled;
                        statusDuration = 30f;
                    }},
                    new SoundConfig() {{
                        hitSound = despawnSound = Sounds.explosionDull;
                        hitSoundVolume = 0.25f;
                    }},
                    new HomingConfig() {{
                        homingDelay = 20f;
                        homingPower = 0.05f;
                        homingRange = 120f;
                    }},
                    new PierceConfig() {{
                        pierceBuilding = true;
                        pierceCap = 8;
                    }},
                    new LightningConfig() {{
                        lightningColor = NHColor.ancient;
                        lightning = 1;
                        lightningCone = 360;
                        lightningLengthRand = 12;
                        lightningLength = 4;
                        lightningDamage = damage * 0.85f;
                    }},
                    new EffectConfig() {{
                        hitEffect = FxPresets.hitSparkLarge;
                        despawnEffect = FxPresets.square45_6_45;
                        shootEffect = FxBuilder.shootCircleSmall(NHColor.ancient);
                        smokeEffect = FxPresets.hugeSmokeGray;
                        hitColor = NHColor.ancient;
                    }},
                    new TrailConfig() {{
                        trailColor = NHColor.ancientLightMid;
                        trailEffect = FxPresets.trailToGray;
                        trailLength = 15;
                        trailWidth = 2f;
                    }},
                    new LightRenderConfig() {{
                        drawSize = 300f;
                        lightColor = NHColor.ancient;
                    }}
            );

            ammoMultiplier = 8f;
            despawnHit = true;
        }};

        nucleoid_ancientBall = new NHBasicBulletType(2.85f, 240f, NHBullets.MINE_BULLET) {{
            behavior(
                    new AccelBehavior(8f, -7.5f, 0.15f, 0.95f),
                    new DrawConfig() {{
                        sprite = NHBullets.MINE_BULLET;
                        frontColor = Color.white;
                        backColor = NHColor.ancient;
                        spin = 3f;
                        width = height = 30f;
                        shrinkX = shrinkY = 0;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 95f;
                        scaleLife = true;
                    }},
                    new StatusConfig() {{
                        status = NHStatusEffects.entangled;
                        statusDuration = 300f;
                    }},
                    new SoundConfig() {{
                        hitSound = despawnSound = Sounds.explosionTitan;
                    }},
                    new ImpactConfig() {{
                        hitShake = despawnShake = 18f;
                    }},
                    new SplashConfig() {{
                        splashDamage = 800f;
                        splashDamageRadius = 120f;
                        scaledSplashDamage = true;
                    }},
                    new LightningConfig() {{
                        lightningColor = NHColor.ancient;
                        lightning = 4;
                        lightningCone = 360;
                        lightningLengthRand = 12;
                        lightningLength = 10;
                        lightningDamage = damage * 0.85f;
                    }},
                    new TrailConfig() {{
                        trailColor = NHColor.ancient;
                        trailEffect = FxPresets.trailToGray;
                        trailLength = 15;
                        trailWidth = 5f;
                    }},
                    new LightRenderConfig() {{
                        drawSize = 300f;
                        lightColor = NHColor.ancient;
                    }},
                    new EffectConfig() {{
                        shootEffect = FxBuilder.instShoot(NHColor.ancient, Color.white);
                        smokeEffect = FxPresets.lightningHitLarge;
                        hitEffect = new Effect(90, e -> {
                            Draw.color(backColor, frontColor, e.fout() * 0.7f);
                            Fill.circle(e.x, e.y, e.fout() * height / 1.25f);
                            Lines.stroke(e.fout() * 3f);
                            Lines.circle(e.x, e.y, e.fin() * 80);
                            Lines.stroke(e.fout() * 2f);
                            Lines.circle(e.x, e.y, e.fin() * 50);
                            Angles.randLenVectors(e.id, 35, 18 + 100 * e.fin(), (x, y) -> lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 12 + 4));

                            Draw.color(frontColor);
                            Fill.circle(e.x, e.y, e.fout() * height / 1.75f);
                        });
                        despawnEffect = new OptionalMultiEffect(FxPresets.hitSparkHuge, FxBuilder.instHit(NHColor.ancient, 3, 120f));
                        hitColor = NHColor.ancient;
                    }}
            );

            collides = false;
            despawnHit = true;

            fragBullets = 3;
            fragBullet = new NHLaserBulletType() {
                {
                    behavior(
                            new StatusConfig() {{
                                status = NHStatusEffects.entangled;
                                statusDuration = 120f;
                            }},
                            new SplashConfig() {{
                                splashDamage = 800f;
                                splashDamageRadius = 120f;
                                scaledSplashDamage = true;
                            }}
                    );

                    length = 460f;
                    damage = 4060f;
                    width = 45f;

                    lifetime = 65f;

                    hitShake = 18f;

                    lightningSpacing = 35f;
                    lightningLength = 8;
                    lightningDelay = 1.1f;
                    lightningLengthRand = 15;
                    lightningDamage = 450;
                    lightningAngleRand = 40f;
                    largeHit = true;

                    lightningColor = trailColor = hitColor = lightColor = Items.surgeAlloy.color.cpy().lerp(Pal.accent, 0.055f);

                    despawnHit = false;
                    hitEffect = new Effect(90, 500, e -> {
                        Draw.color(backColor, frontColor, e.fout() * 0.7f);
                        Fill.circle(e.x, e.y, e.fout() * height / 1.55f);
                        Lines.stroke(e.fout() * 3f);
                        Lines.circle(e.x, e.y, e.fin(Interp.pow3Out) * 80);
                        Angles.randLenVectors(e.id, 18, 18 + 100 * e.fin(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 7f));

                        Draw.color(frontColor);
                        Fill.circle(e.x, e.y, e.fout() * height / 2f);
                    });

                    sideAngle = 15f;
                    sideWidth = 0f;
                    sideLength = 0f;
                    colors = new Color[]{hitColor.cpy().a(0.2f), hitColor, Color.white};
                }

                @Override
                public void despawned(Bullet b) {
                    //							super.despawned(b);
                }

                @Override
                public void init(Bullet b) {
                    Vec2 p = new Vec2().set(NHFunc.collideBuildOnLength(b.team, b.x, b.y, length, b.rotation(), bu -> true));

                    float resultLength = b.dst(p), rot = b.rotation();

                    b.fdata = resultLength;
                    laserEffect.at(b.x, b.y, rot, resultLength * 0.75f);

                    if (lightningSpacing > 0) {
                        int idx = 0;
                        for (float i = 0; i <= resultLength; i += lightningSpacing) {
                            float cx = b.x + Angles.trnsx(rot, i),
                                    cy = b.y + Angles.trnsy(rot, i);

                            int f = idx++;

                            for (int s : Mathf.signs) {
                                Time.run(f * lightningDelay, () -> {
                                    if (b.isAdded() && b.type == this) {
                                        Lightning.create(b, lightningColor,
                                                lightningDamage < 0 ? damage : lightningDamage,
                                                cx, cy, rot + 90 * s + Mathf.range(lightningAngleRand),
                                                lightningLength + Mathf.random(lightningLengthRand));
                                    }
                                });
                            }
                        }
                    }
                }

                @Override
                public void draw(Bullet b) {
                    float realLength = b.fdata;

                    float f = Mathf.curve(b.fin(), 0f, 0.2f);
                    float baseLen = realLength * f;
                    float cwidth = width;
                    float compound = 1f;

                    Tmp.v1.trns(b.rotation(), baseLen);

                    for (Color color : colors) {
                        Draw.color(color);
                        Lines.stroke((cwidth *= lengthFalloff) * b.fout());
                        Lines.lineAngle(b.x, b.y, b.rotation(), baseLen, false);

                        Fill.circle(Tmp.v1.x + b.x, Tmp.v1.y + b.y, Lines.getStroke() * 2.2f);
                        Fill.circle(b.x, b.y, 1f * cwidth * b.fout());
                        compound *= lengthFalloff;
                    }
                    Draw.reset();
                    Drawf.light(b.x, b.y, b.x + Tmp.v1.x, b.y + Tmp.v1.y, width * 1.4f * b.fout(), colors[0], 0.6f);
                }
            };
        }};

        pester_blackHole = new EffectBulletType(120) {
            {
                behavior(
                        new SplashConfig() {{
                            splashDamage = 3800f;
                            splashDamageRadius = 240f;
                            scaledSplashDamage = true;
                        }},
                        new LightningConfig() {{
                            lightningDamage = 2000f;
                            lightning = 2;
                            lightningLength = 4;
                            lightningLengthRand = 8;
                        }}
                );

                despawnHit = true;
                collidesAir = collidesGround = collidesTiles = true;
                damage = 10000;
            }

            @Override
            public void draw(Bullet b) {
                if (!(b.data instanceof Seq)) return;
                Seq<Sized> data = (Seq<Sized>) b.data;

                Draw.color(b.team.color, Color.white, b.fin() * 0.7f);
                Draw.alpha(b.fin(Interp.pow3Out) * 1.1f);
                Lines.stroke(2 * b.fout());
                for (Sized s : data) {
                    if (s instanceof Building) {
                        Fill.square(s.getX(), s.getY(), s.hitSize() / 2);
                    } else {
                        Lines.spikes(s.getX(), s.getY(), s.hitSize() * (0.5f + b.fout() * 2f), s.hitSize() / 2f * b.fslope() + 12 * b.fin(), 4, 45);
                    }
                }

                Drawf.light(b.x, b.y, b.fdata, b.team.color, 0.3f + b.fin() * 0.8f);
            }

            public void hitT(Sized target, Entityc o, Team team, float x, float y) {
                for (int i = 0; i < lightning; i++) {
                    Lightning.create(team, team.color, lightningDamage, x, y, Mathf.random(360), lightningLength + Mathf.random(lightningLengthRand));
                }

                if (target instanceof Unit) {
                    if (((Unit) target).health > 1000) PesterEntity.hitter.create(o, team, x, y, 0);
                }
            }

            @Override
            public void update(Bullet b) {
                super.update(b);

                if (!(b.data instanceof Seq)) return;
                Seq<Sized> data = (Seq<Sized>) b.data;
                data.remove(d -> !((Healthc) d).isValid());
            }

            @Override
            public void despawned(Bullet b) {
                super.despawned(b);

                float rad = 33;

                Vec2 v = new Vec2().set(b);
                Team t = b.team;

                for (int i = 0; i < 5; i++) {
                    Time.run(i * 0.35f + Mathf.random(2), () -> {
                        Tmp.v1.rnd(rad / 3).scl(Mathf.random());
                        FxPresets.shuttle.at(v.x + Tmp.v1.x, v.y + Tmp.v1.y, Tmp.v1.angle(), t.color, Mathf.random(rad * 3f, rad * 12f));
                    });
                }

                if (!(b.data instanceof Seq)) return;
                Entityc o = b.owner();
                Seq<Sized> data = (Seq<Sized>) b.data;
                for (Sized s : data) {
                    float size = Math.min(s.hitSize(), 85);
                    Time.run(Mathf.random(44), () -> {
                        if (Mathf.chance(0.32) || data.size < 8)
                            FxPresets.shuttle.at(s.getX(), s.getY(), 45, t.color, Mathf.random(size * 3f, size * 12f));
                        hitT(s, o, t, s.getX(), s.getY());
                    });
                }

                createSplashDamage(b, b.x, b.y);
            }

            @Override
            public void init(Bullet b) {
                super.init(b);
                if (!(b.data instanceof Float)) return;
                float fdata = (Float) b.data();

                Seq<Sized> data = new Seq<>();

                Vars.indexer.eachBlock(null, b.x, b.y, fdata, bu -> bu.team != b.team, data::add);

                Groups.unit.intersect(b.x - fdata / 2, b.y - fdata / 2, fdata, fdata, u -> {
                    if (u.team != b.team) data.add(u);
                });

                b.data = data;

                FxPresets.circleOut.at(b.x, b.y, fdata * 1.25f, b.team.color);
            }
        };

        nucleoid_blackHole = new EffectBulletType(20) {
            {
                behavior(
                        new SplashConfig() {{
                            splashDamage = 0f;
                            splashDamageRadius = 36f;
                            scaledSplashDamage = true;
                        }},
                        new LightningConfig() {{
                            lightningDamage = 2000f;
                            lightning = 2;
                            lightningLength = 4;
                            lightningLengthRand = 8;
                        }}
                );

                despawnHit = true;
                hitColor = NHColor.ancientLightMid;
                collidesAir = collidesGround = collidesTiles = true;
                damage = 10000;
            }

            @Override
            public void draw(Bullet b) {
                if (!(b.data instanceof Seq)) return;
                Seq<Sized> data = (Seq<Sized>) b.data;

                Draw.color(b.team.color, Color.white, b.fin() * 0.7f);
                Draw.alpha(b.fin(Interp.pow3Out) * 1.1f);
                Lines.stroke(2 * b.fout());
                for (Sized s : data) {
                    if (s instanceof Building) {
                        Fill.square(s.getX(), s.getY(), s.hitSize() / 2);
                    } else {
                        Lines.spikes(s.getX(), s.getY(), s.hitSize() * (0.5f + b.fout() * 2f), s.hitSize() / 2f * b.fslope() + 12 * b.fin(), 4, 45);
                    }
                }

                Drawf.light(b.x, b.y, b.fdata, hitColor, 0.3f + b.fin() * 0.8f);
            }

            public void hitT(Entityc o, Team team, float x, float y) {
                for (int i = 0; i < lightning; i++) {
                    Lightning.create(team, team.color, lightningDamage, x, y, Mathf.random(360), lightningLength + Mathf.random(lightningLengthRand));
                }

                PesterEntity.hitter.create(o, team, x, y, 0, 3000, 1, 1, null);
            }

            @Override
            public void update(Bullet b) {
                super.update(b);

                if (!(b.data instanceof Seq) || b.timer(0, 5)) return;
                Seq<Sized> data = (Seq<Sized>) b.data;
                data.remove(d -> !((Healthc) d).isValid());
            }

            @Override
            public void despawned(Bullet b) {
                super.despawned(b);

                float rad = 33;

                if (!(b.data instanceof Seq)) return;
                Entityc o = b.owner();
                Seq<Sized> data = (Seq<Sized>) b.data;
                for (Sized s : data) {
                    float size = Math.min(s.hitSize(), 75);
                    if (Mathf.chance(0.32) || data.size < 8) {
                        float sd = Mathf.random(size * 3f, size * 12f);

                        trailShuttle_nucleoidBlackHole.at(s.getX() + Mathf.range(size), s.getY() + Mathf.range(size), 45, b.team.color, sd);
                    }
                    hitT(o, b.team, s.getX(), s.getY());
                }

                createSplashDamage(b, b.x, b.y);
            }

            @Override
            public void init(Bullet b) {
                super.init(b);
                b.fdata = splashDamageRadius;

                Seq<Sized> data = new Seq<>();

                Vars.indexer.eachBlock(null, b.x, b.y, b.fdata, bu -> bu.team != b.team, data::add);

                Groups.unit.intersect(b.x - b.fdata / 2, b.y - b.fdata / 2, b.fdata, b.fdata, u -> {
                    if (u.team != b.team) data.add(u);
                });

                b.data = data;

            }
        };

        collapser_shot = new NHBasicBulletType() {{
            LightningLinkerPreset preset = LightningLinkerPreset.apply(this);

            preset.effectLightningChance = 0.15f;
            backColor = lightColor = lightningColor = NHColor.thurmixRed;
            preset.size = 10f;
            frontColor = NHColor.thurmixRedLight;
            preset.range = 600f;
            preset.spreadEffect = Fx.none;

            preset.linkRange = 280f;

            preset.maxHit = 12;
            hitSound = Sounds.explosion;
            damage = 200f;

            behavior(
                    new MotionConfig() {{
                        speed = 6f;
                        drag = 0.0065f;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 130f;
                    }},
                    new SplashConfig() {{
                        splashDamage = damage / 3f;
                        splashDamageRadius = 60f;
                    }},
                    new EffectConfig() {{
                        despawnEffect = FxBuilder.lightningHitLarge(NHColor.thurmixRed);
                        hitEffect = FxBuilder.sharpBlast(NHColor.thurmixRed, NHColor.thurmixRedLight, 35, 75f);
                        shootEffect = FxBuilder.hitSpark(NHColor.thurmixRed, 45f, 12, 60, 3, 8);
                        smokeEffect = FxPresets.hugeSmoke;
                        hitColor = NHColor.thurmixRed;
                    }},
                    new TrailConfig() {{
                        trailColor = NHColor.thurmixRed;
                        trailWidth = 8f;
                        trailLength = 20;
                    }}
            );

            lightningDamage = damage / 3f;
        }};

        basicSkyFrag = new NHBasicBulletType(3.8f, 50) {
            {
                behavior(
                        new MotionConfig() {{
                            speed = 6f;
                            drag = 0.015f;
                        }},
                        new LifetimeConfig() {{
                            lifetime = 60f;
                        }},
                        new DrawConfig() {{
                            backColor = NHColor.lightSkyBack;
                            frontColor = NHColor.lightSkyFront;
                            width = 15f;
                            height = 37f;
                        }},
                        new ImpactConfig() {{
                            knockback = 4f;
                            hitShake = 2f;
                        }},
                        new LightningConfig() {{
                            lightningColor = NHColor.lightSkyBack;
                            lightning = 2;
                            lightningLength = 3;
                            lightningLengthRand = 3;
                            lightningDamage = damage * 0.65f;
                        }},
                        new TrailConfig() {{
                            trailColor = NHColor.lightSkyBack;
                            trailChance = 0.2f;
                            trailEffect = FxPresets.skyTrail;
                            trailLength = 12;
                            trailWidth = 2f;
                        }},
                        new EffectConfig() {{
                            despawnEffect = FxPresets.square45_4_45;
                            hitEffect = new Effect(45f, e -> {
                                Fx.rand.setSeed(e.id);
                                Draw.color(NHColor.lightSkyFront, NHColor.lightSkyBack, e.fin());
                                Lines.stroke(1.75f * e.fout());
                                if (NHSetting.enableDetails())
                                    Lines.spikes(
                                            e.x, e.y,
                                            Fx.rand.random(14, 28) * e.finpow(),
                                            Fx.rand.random(1, 5) * e.fout() + Fx.rand.random(5, 8) * e.fin(NHInterp.parabola4Reversed),
                                            4, 45
                                    );
                                Lines.square(e.x, e.y, Fx.rand.random(4, 14) * e.fin(Interp.pow3Out), 45);
                            });
                            smokeEffect = Fx.shootBigSmoke2;
                            hitColor = NHColor.lightSkyBack;
                        }}
                );

                lightColor = NHColor.lightSkyBack;
                hitSound = Sounds.explosion;
            }

            @Override
            public void hit(Bullet b) {
                super.hit(b);
                UltFire.createChance(b, 12, 0.0075f);
            }
        };

        declining_projectile = new NHBasicBulletType() {
            {
                damage = 350f;

                behavior(
                        new LifetimeConfig() {{
                            lifetime = 122f;
                            scaleLife = true;
                        }},
                        new MotionConfig() {{
                            speed = 9.25f;
                        }},
                        new DrawConfig() {{
                            backColor = NHColor.lightSkyBack;
                            frontColor = NHColor.lightSkyFront;
                            width = 25f;
                            height = 55f;
                            shrinkX = 0.75f;
                            shrinkY = 0.4f;
                            shrinkInterp = NHInterp.artilleryPlus;
                        }},
                        new SplashConfig() {{
                            splashDamage = damage;
                            splashDamageRadius = 76f;
                            scaledSplashDamage = true;
                        }},
                        new LightningConfig() {{
                            lightningColor = NHColor.lightSkyBack;
                            lightning = 6;
                            lightningLength = 4;
                            lightningLengthRand = 32;
                            lightningDamage = damage * 0.5f;
                        }},
                        new TrailConfig() {{
                            trailColor = NHColor.lightSkyBack;
                            trailInterp = NHInterp.artilleryPlus;
                            trailWidth = 4.7f;
                            trailLength = 60;
                            trailChance = 0.6f;
                            trailEffect = FxPresets.trailToGray;
                        }},
                        new ImpactConfig() {{
                            knockback = 20f;
                            despawnShake = 22f;
                        }},
                        new EffectConfig() {{
                            shootEffect = despawnEffect = FxBuilder.square(NHColor.lightSkyBack, 40f, 4, 40f, 6f);
                            smokeEffect = FxPresets.hugeSmokeGray;
                            hitEffect = new OptionalMultiEffect(
                                    FxBuilder.blast(NHColor.lightSkyBack, 45f),
                                    FxBuilder.crossBlast(NHColor.lightSkyBack, 120f, 45f),
                                    FxBuilder.hitSpark(NHColor.lightSkyBack, 150f, 45, 170f, 2f, 13)
                            );
                            hitColor = NHColor.lightSkyBack;
                        }}
                );

                hittable = false;
                maxRange = 740f;
                pierce = pierceBuilding = false;
                collideTerrain = collideFloor = collidesTiles = false;
                lightColor = NHColor.lightSkyBack;
                hitSound = Sounds.explosion;

                NHBullets.frag(this, basicSkyFrag, 7, 0.25f, 0.5f, 0.075f, 0.72f);
            }

            @Override
            public void removed(Bullet b) {
                if (trailLength > 0 && b.trail != null && b.trail.size() > 0) {
                    trailFade_nucleoidBullet.at(b.x, b.y, trailWidth, trailColor, b.trail.copy());
                }
            }

            @Override
            public void init(Bullet b) {
                super.init(b);
                b.lifetime *= Mathf.random(0.955f, 1.025f);
            }

            @Override
            public void hitTile(Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
                super.hitTile(b, build, x, y, initialHealth, direct);
                UltFire.createChance(b, splashDamageRadius, 0.1f);
            }
        };

        warper_bolt = new NHBasicBulletType(4f, 20f, NHBullets.CIRCLE_BOLT) {{
            behavior(
                    new AccelBehavior(0.5f, 3f, 0.01f, 0.9f),
                    new DamageConfig() {{
                        damage = 20f;
                        buildingDamageMultiplier = 1.5f;
                    }},
                    new MotionConfig() {{
                        speed = 4f;
                        keepVelocity = false;
                    }},
                    new SplashConfig() {{
                        splashDamage = damage * 0.3f;
                        splashDamageRadius = 20f;
                    }},
                    new DrawConfig() {{
                        sprite = NHBullets.CIRCLE_BOLT;
                        backColor = NHColor.lightSkyBack;
                        frontColor = NHColor.lightSkyFront;
                        width = height = 8f;
                        shrinkX = shrinkY = 0.35f;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 120f;
                    }},
                    new TrailConfig() {{
                        trailColor = NHColor.lightSkyBack;
                        trailChance = 0.2f;
                        trailParam = 1.75f;
                        trailEffect = FxPresets.trailToGray;
                    }},
                    new EffectConfig() {{
                        hitEffect = FxPresets.square45_4_45;
                        shootEffect = FxPresets.circleSplash;
                        smokeEffect = Fx.shootBigSmoke;
                        despawnEffect = FxBuilder.crossBlast(NHColor.lightSkyBack, 50);
                        hitColor = NHColor.lightSkyBack;
                    }}
            );

            homingPower = 0;
            lightningColor = lightColor = NHColor.lightSkyBack;
            collidesAir = false;
            hitSound = Sounds.explosion;
        }};

        veil_laugra = new NHBasicBulletType(1000f, NHBullets.STRIKE) {
            {
                behavior(
                        new AccelBehavior(1f, 18f, 0.05f, 0.55f),
                        new StatusConfig() {{
                            status = NHStatusEffects.entangled;
                            statusDuration = 320f;
                        }},
                        new DamageConfig() {{
                            damage = 1000f;
                            buildingDamageMultiplier = 3f;
                            pierceArmor = true;
                        }},
                        new PierceConfig() {{
                            pierce = pierceBuilding = true;
                            pierceCap = 7;
                        }},
                        new ImpactConfig() {{
                            knockback = 3f;
                            impact = true;
                            hitShake = 8f;
                        }},
                        new LightRenderConfig() {{
                            lightOpacity = 0.7f;
                            lightRadius = 70f;
                            lightColor = NHColor.ancient;
                        }},
                        new DrawConfig() {{
                            sprite = NHBullets.STRIKE;
                            backColor = NHColor.ancient;
                            frontColor = Color.white;
                            width = 13f;
                            height = 35f;
                        }},
                        new LightningConfig() {{
                            lightningColor = NHColor.ancient;
                            lightning = 2;
                            lightningDamage = 200f;
                            lightningLength = 7;
                            lightningLengthRand = 16;
                        }},
                        new SplashConfig() {{
                            splashDamage = damage / 2f;
                            splashDamageRadius = 36f;
                        }},
                        new MotionConfig() {{
                            speed = 7f;
                            keepVelocity = true;
                        }},
                        new LifetimeConfig() {{
                            lifetime = 40f;
                        }},
                        new TrailConfig() {{
                            trailColor = NHColor.ancient;
                            trailLength = 20;
                            trailWidth = 2.3f;
                            trailInterval = 1.76f;
                            trailRotation = true;
                            trailEffect = new Effect(10f, e -> {
                                color(NHColor.ancient, Color.white, e.fout() * 0.66f);
                                for (int s : Mathf.signs) {
                                    DrawFunc.tri(e.x, e.y, 3f, 30f * Mathf.curve(e.fin(), 0, 0.1f) * e.fout(0.9f), e.rotation + 145f * s);
                                }
                            });
                        }},
                        new EffectConfig() {{
                            shootEffect = new EffectWrapper(FxBuilder.shootLine(33f, 32), NHColor.ancient);
                            smokeEffect = FxPresets.hugeSmokeLong;
                            hitEffect = new OptionalMultiEffect(FxPresets.square45_6_45, FxPresets.hitSparkLarge);
                            despawnEffect = FxPresets.lightningHitLarge;
                            hitColor = NHColor.ancient;
                        }}
                );

                reflectable = false;
                hitSound = Sounds.beamPlasma;
            }

            @Override
            public void hitTile(Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
                super.hitTile(b, build, x, y, initialHealth, direct);

                if (build.block.armor > 10 || build.block.absorbLasers) b.time(b.lifetime());
            }
        };

        saviour_emp = new EmpBulletType() {
            {
                float rad = 100f;

                rangeOverride = 400f;
                scaleLife = true;
                lightOpacity = 0.7f;
                healPercent = 20f;
                timeIncrease = 3f;
                timeDuration = 60f * 20f;
                powerDamageScl = 3f;
                damage = 100;
                hitColor = lightColor = Pal.heal;
                lightRadius = 70f;
                shootEffect = Fx.hitEmpSpark;
                smokeEffect = Fx.healWave;
                lifetime = 60f;
                lightningColor = backColor = Pal.heal;
                frontColor = Color.white;

                lightning = 3;
                lightningDamage = damage;
                lightningLength = 7;
                lightningLengthRand = 16;

                width = 16f;
                height = 35f;
                speed = 8f;
                trailLength = 20;
                trailWidth = 2.7f;
                trailColor = Pal.heal;
                trailInterval = 3f;
                splashDamage = damage * 0.75f;
                splashDamageRadius = rad;
                hitShake = 4f;
                trailRotation = true;
                status = StatusEffects.electrified;
                hitSound = Sounds.beamPlasma;

                trailEffect = new Effect(16f, e -> {
                    color(Pal.heal);
                    for (int s : Mathf.signs) {
                        DrawFunc.tri(e.x, e.y, 4f, 30f * Mathf.curve(e.fin(), 0, 0.1f) * e.fout(0.9f), e.rotation + 135f * s);
                    }
                });

                hitEffect = new OptionalMultiEffect(FxBuilder.blast(backColor, rad), FxBuilder.hitSpark(backColor, 120f, 40, rad * 1.7f, 2.5f, 12f));
                despawnEffect = FxBuilder.crossBlast(backColor, rad * 1.8f, 45);
            }

            @Override
            public void hit(Bullet b) {
                super.hit(b);

                NHFunc.extinguish(b, splashDamageRadius, 3000);
            }
        };

        sin_annMissile = new NHBasicBulletType(5.6f, 80f, NHBullets.STRIKE) {{
            behavior(
                    new DrawConfig() {{
                        sprite = NHBullets.STRIKE;
                        backColor = NHColor.lightSkyBack;
                        frontColor = NHColor.lightSkyFront;
                        width = 12f;
                        height = 30f;
                    }},
                    new LifetimeConfig() {{
                        lifetime = 50f;
                        scaleLife = true;
                    }},
                    new SplashConfig() {{
                        splashDamage = damage * 0.7f;
                        splashDamageRadius = 60f;
                    }},
                    new LightningConfig() {{
                        lightningColor = NHColor.lightSkyBack;
                        lightning = 3;
                        lightningCone = 360;
                        lightningLengthRand = 9;
                        lightningLength = 9;
                        lightningDamage = damage * 0.7f;
                    }},
                    new HomingConfig() {{
                        homingDelay = 10f;
                        homingPower = 0.05f;
                        homingRange = 150f;
                    }},
                    new TrailConfig() {{
                        trailColor = NHColor.lightSkyBack;
                        trailLength = 15;
                        trailParam = 1.4f;
                        trailChance = 0.35f;
                    }},
                    new LightRenderConfig() {{
                        drawSize = 250f;
                        lightColor = NHColor.lightSkyBack;
                    }},
                    new EffectConfig() {{
                        hitEffect = FxBuilder.lightningHitLarge(NHColor.lightSkyBack);
                        shootEffect = FxPresets.hugeSmokeGray;
                        smokeEffect = new Effect(45f, e -> {
                            color(lightColor, Color.white, e.fout() * 0.7f);
                            randLenVectors(e.id, 8, 5 + 55 * e.fin(), e.rotation, 45, (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 3f));
                        });
                        despawnEffect = new Effect(32f, e -> {
                            color(Color.gray);
                            Angles.randLenVectors(e.id + 1, 8, 2f + 30f * e.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 4f + 0.5f));
                            color(lightColor, Color.white, e.fin());
                            stroke(e.fout() * 2);
                            Fill.circle(e.x, e.y, e.fout() * e.fout() * 13);
                            randLenVectors(e.id, 4, 7 + 40 * e.fin(), (x, y) -> lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 8 + 3));
                        });
                    }}
            );

            range = 320f;
        }};

        guardian_lightningBall = new NHBasicBulletType(3f, 120) {
            LightningLinkerPreset preset = LightningLinkerPreset.apply(this);
            private final Effect RshootEffect = new Effect(24f, e -> {
                e.scaled(10f, b -> {
                    Draw.color(e.color);
                    Lines.stroke(b.fout() * 3f + 0.2f);
                    Lines.circle(b.x, b.y, b.fin() * 70f);
                });
                Draw.color(e.color);

                for (int i : Mathf.signs) {
                    DrawFunc.tri(e.x, e.y, 8f * e.fout(), 85f, e.rotation + 90f * i);
                }

                if (!NHSetting.enableDetails()) return;

                Draw.color(Color.black);

                for (int i : Mathf.signs) {
                    DrawFunc.tri(e.x, e.y, 3f * e.fout(), 38f, e.rotation + 90f * i);
                }
            });
            private final Effect RsmokeEffect = FxPresets.hitSparkLarge;

            {
                behavior(
                        new MotionConfig() {{
                            speed = 3f;
                            keepVelocity = false;
                        }},
                        new LifetimeConfig() {{
                            lifetime = 120f;
                        }},
                        new SplashConfig() {{
                            splashDamage = 80f;
                            splashDamageRadius = 50f;
                        }},
                        new HomingConfig() {{
                            homingDelay = 20f;
                            homingRange = 300f;
                            homingPower = 0.025f;
                        }},
                        new ImpactConfig() {{
                            hitShake = despawnShake = 5f;
                        }},
                        new SoundConfig() {{
                            hitSound = despawnSound = Sounds.beamPlasma;
                        }},
                        new TrailConfig() {{
                            trailEffect = FxPresets.trailFromWhite;
                            trailWidth = 3f;
                            trailLength = 16;
                        }},
                        new EffectConfig() {{
                            smokeEffect = shootEffect = Fx.none;
                            despawnEffect = hitEffect = new OptionalMultiEffect(FxPresets.lightningHitLarge, FxPresets.hitSparkHuge);
                        }}
                );

                lightningDamage = damage = 80f;

                preset.effectLingtning = 0;

                preset.maxHit = 6;

                preset.size = 7.2f;

                preset.linkRange = 80f;

                scaleLife = false;
                despawnHit = false;

                collidesAir = collidesGround = true;

                preset.slopeEffect = FxPresets.trailFromWhite;
                preset.spreadEffect = new Effect(32f, e -> {
                    randLenVectors(e.id, 2, 6 + 45 * e.fin(), (x, y) -> {
                        color(e.color);
                        Fill.circle(e.x + x, e.y + y, e.fout() * preset.size / 2f);
                        color(Color.black);
                        Fill.circle(e.x + x, e.y + y, e.fout() * (preset.size / 3f - 1f));
                    });
                }).layer(Layer.effect + 0.00001f);
            }

            public Color getColor(Bullet b) {
                return Tmp.c1.set(b.team.color).lerp(Color.white, 0.1f + Mathf.absin(4f, 0.15f));
            }

            @Override
            public void update(Bullet b) {
                updateTrail(b);
                updateHoming(b);
                updateWeaving(b);
                updateBulletInterval(b);

                Effect.shake(hitShake, hitShake, b);
                if (b.timer(5, preset.hitSpacing)) {
                    preset.slopeEffect.at(b.x + Mathf.range(preset.size / 4f), b.y + Mathf.range(preset.size / 4f), Mathf.random(2f, 4f), b.team.color);
                    preset.spreadEffect.at(b.x, b.y, b.team.color);
                    PosLightning.createRange(
                            b, collidesAir, collidesGround, b, b.team, preset.linkRange, preset.maxHit, b.team.color,
                            Mathf.chanceDelta(preset.randomLightningChance), lightningDamage, lightningLength,
                            PosLightning.WIDTH, preset.boltNum, p -> {
                                preset.liHitEffect.at(p.getX(), p.getY(), b.team.color);
                            });
                }

                if (Mathf.chanceDelta(0.1)) {
                    preset.slopeEffect.at(b.x + Mathf.range(preset.size / 4f), b.y + Mathf.range(preset.size / 4f), Mathf.random(2f, 4f), b.team.color);
                    preset.spreadEffect.at(b.x, b.y, b.team.color);
                }

                if (preset.randomGenerateRange > 0f && Mathf.chance(Time.delta * preset.randomGenerateChance) && b.lifetime - b.time > PosLightning.lifetime)
                    PosLightning.createRandomRange(
                            b, b.team, b, preset.randomGenerateRange, backColor, Mathf.chanceDelta(preset.randomLightningChance),
                            0, 0, preset.boltWidth, preset.boltNum, preset.randomLightningNum, hitPos -> {
                                preset.randomGenerateSound.at(hitPos, Mathf.random(0.9f, 1.1f));
                                Damage.damage(
                                        b.team, hitPos.getX(), hitPos.getY(), splashDamageRadius / 8,
                                        splashDamage * b.damageMultiplier() / 8, collidesAir, collidesGround
                                );
                                FxPresets.lightningHitLarge.at(hitPos.getX(), hitPos.getY(), b.team.color);

                                preset.hitModifier.get(hitPos);
                            });

                if (Mathf.chanceDelta(preset.effectLightningChance) && b.lifetime - b.time > PosLightning.lifetime && NHSetting.enableDetails()) {
                    for (int i = 0; i < preset.effectLingtning; i++) {
                        Vec2 v = LightningLinkerPreset.randVec.rnd(preset.effectLightningLength + Mathf.random(preset.effectLightningLengthRand)).add(b)
                                .add(Tmp.v1.set(b.vel).scl(PosLightning.lifetime / 2));
                        PosLightning.createEffect(b, v, b.team.color, 1, preset.boltWidth);
                        FxPresets.lightningHitSmall.at(v.x, v.y, 20f, b.team.color);
                    }
                }
            }

            @Override
            public void init(Bullet b) {
                super.init(b);

                b.lifetime *= Mathf.randomSeed(b.id, 0.875f, 1.125f);

                RsmokeEffect.at(b.x, b.y, b.team.color);
                RshootEffect.at(b.x, b.y, b.rotation(), b.team.color);
            }

            @Override
            public void drawTrail(Bullet b) {
                if (trailLength > 0 && b.trail != null) {
                    float z = Draw.z();
                    Draw.z(z - 0.0001f);
                    b.trail.draw(getColor(b), trailWidth);
                    Draw.z(z);
                }
            }

            @Override
            public void draw(Bullet b) {
                drawTrail(b);

                Draw.color(Tmp.c1);
                Fill.circle(b.x, b.y, preset.size);

                float[] param = {
                        9f, 28f, 1f,
                        9f, 22f, -1.25f,
                        12f, 16f, -0.45f,
                };

                for (int i = 0; i < param.length / 3; i++) {
                    for (int j : Mathf.signs) {
                        Drawf.tri(b.x, b.y, param[i * 3] * b.fout(), param[i * 3 + 1] * b.fout(), b.rotation() + 90f * j + param[i * 3 + 2] * Time.time);
                    }
                }

                Draw.color(Color.black);

                Fill.circle(b.x, b.y, preset.size / 6.125f + preset.size / 3 * Mathf.curve(b.fout(), 0.1f, 0.35f));

                Drawf.light(b.x, b.y, preset.size * 6.85f, b.team.color, 0.7f);
            }

            @Override
            public void despawned(Bullet b) {
                PosLightning.createRandomRange(
                        b, b.team, b, preset.randomGenerateRange, b.team.color, Mathf.chanceDelta(preset.randomLightningChance),
                        0, 0, preset.boltWidth, preset.boltNum, preset.randomLightningNum, hitPos -> {
                            Damage.damage(
                                    b.team, hitPos.getX(), hitPos.getY(), splashDamageRadius,
                                    splashDamage * b.damageMultiplier(), collidesAir, collidesGround
                            );
                            FxPresets.lightningHitLarge.at(hitPos.getX(), hitPos.getY(), b.team.color);
                            preset.liHitEffect.at(hitPos);
                            for (int j = 0; j < lightning; j++) {
                                Lightning.create(
                                        b, b.team.color, lightningDamage < 0f ? damage : lightningDamage, b.x, b.y,
                                        b.rotation() + Mathf.range(lightningCone / 2f) + lightningAngle,
                                        lightningLength + Mathf.random(lightningLengthRand)
                                );
                            }
                            hitSound.at(hitPos, Mathf.random(0.9f, 1.1f));

                            preset.hitModifier.get(hitPos);
                        });

                if (despawnHit) {
                    hit(b);
                } else {
                    createUnits(b, b.x, b.y);
                }

                if (!fragOnHit) {
                    createFrags(b, b.x, b.y);
                }

                despawnEffect.at(b.x, b.y, b.rotation(), b.team.color);
                despawnSound.at(b);

                Effect.shake(despawnShake, despawnShake, b);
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
                    //bullets are pooled, require separate Vec2 instance
                    Damage.applySuppression(b.team, b.x, b.y, suppressionRange, suppressionDuration, 0f, suppressionEffectChance, new Vec2(b.x, b.y));
                }

                createSplashDamage(b, x, y);

                for (int i = 0; i < lightning; i++) {
                    Lightning.create(
                            b, b.team.color, lightningDamage < 0 ? damage : lightningDamage, b.x, b.y,
                            b.rotation() + Mathf.range(lightningCone / 2) + lightningAngle,
                            lightningLength + Mathf.random(lightningLengthRand)
                    );
                }
            }

            @Override
            public void removed(Bullet b) {
                if (trailLength > 0 && b.trail != null && b.trail.size() > 0) {
                    Fx.trailFade.at(b.x, b.y, trailWidth, b.team.color, b.trail.copy());
                }
            }
        };

        guardian_shot = new NHBasicBulletType(2f, 180f) {
            {
                behavior(
                        new AccelBehavior(1f, 11f, 0.045f, 0.675f, NHInterp.inOut),
                        new SplashConfig() {{
                            splashDamage = damage / 4f;
                            splashDamageRadius = 24f;
                        }},
                        new LifetimeConfig() {{
                            lifetime = 160f;
                        }},
                        new HomingConfig() {{
                            homingDelay = 5f;
                            homingPower = 0.075f;
                            homingRange = 640f;
                        }},
                        new TrailConfig() {{
                            trailLength = 30;
                            trailWidth = 3f;
                            trailEffect = FxPresets.trailFromWhite;
                            trailRotation = false;
                            trailChance = 0.35f;
                            trailParam = 4f;
                        }},
                        new LightningConfig() {{
                            lightning = 3;
                            lightningLength = 5;
                            lightningLengthRand = 10;
                            lightningDamage = damage / 4f;
                        }},
                        new EffectConfig() {{
                            shootEffect = smokeEffect = Fx.none;
                            hitEffect = despawnEffect = new OptionalMultiEffect(FxBuilder.hit_darkEnergy_unitBullet(), FxPresets.hitSparkLarge);
                        }}
                );

                width = 22f;
                height = 40f;

                pierceCap = 3;

                pierceArmor = true;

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
                        trailEffect.at(b.x, b.y, trailRotation ? b.rotation() : trailParam, b.team.color);
                    }
                }

                if (trailInterval > 0f) {
                    if (b.timer(0, trailInterval)) {
                        trailEffect.at(b.x, b.y, trailRotation ? b.rotation() : trailParam, b.team.color);
                    }
                }
            }

            @Override
            public void hit(Bullet b, float x, float y) {
                b.hit = true;
                hitEffect.at(x, y, b.rotation(), b.team.color);
                hitSound.at(x, y, hitSoundPitch, hitSoundVolume);

                Effect.shake(hitShake, hitShake, b);

                if (splashDamageRadius > 0 && !b.absorbed) {
                    Damage.damage(b.team, x, y, splashDamageRadius, splashDamage * b.damageMultiplier(), collidesAir, collidesGround);

                    if (status != StatusEffects.none) {
                        Damage.status(b.team, x, y, splashDamageRadius, status, statusDuration, collidesAir, collidesGround);
                    }
                }

                for (int i = 0; i < lightning; i++)
                    Lightning.create(
                            b, b.team.color, lightningDamage < 0 ? damage : lightningDamage, b.x, b.y,
                            b.rotation() + Mathf.range(lightningCone / 2) + lightningAngle,
                            lightningLength + Mathf.random(lightningLengthRand)
                    );

                if (!(b.owner instanceof Unit)) return;
                Unit from = (Unit) b.owner;
                if (from.dead || !from.isAdded() || from.healthf() > 0.99f) return;
                FxPresets.chainLightningFade.at(b.x, b.y, Mathf.random(12, 20), b.team.color, from);
                from.heal(damage / 8);
            }

            @Override
            public void despawned(Bullet b) {
                despawnEffect.at(b.x, b.y, b.rotation(), b.team.color);
                Effect.shake(despawnShake, despawnShake, b);
            }

            @Override
            public void removed(Bullet b) {
                if (trailLength > 0 && b.trail != null && b.trail.size() > 0) {
                    Fx.trailFade.at(b.x, b.y, trailWidth, b.team.color, b.trail.copy());
                }
            }

            @Override
            public void init(Bullet b) {
                super.init(b);

                b.vel.rotate(NHFunc.rand(b.id).random(360));
            }

            @Override
            public void draw(Bullet b) {
                Tmp.c1.set(b.team.color).lerp(Color.white, Mathf.absin(4f, 0.3f));

                if (trailLength > 0 && b.trail != null) {
                    float z = Draw.z();
                    Draw.z(z - 0.01f);
                    b.trail.draw(Tmp.c1, trailWidth);
                    Draw.z(z);
                }

                Draw.color(b.team.color, Color.white, 0.35f);
                DrawFunc.arrow(b.x, b.y, 5, 35, -6, b.rotation());
                Draw.color(Tmp.c1);
                DrawFunc.arrow(b.x, b.y, 5, 35, 12, b.rotation());

                Draw.reset();
            }
        };
    }
}