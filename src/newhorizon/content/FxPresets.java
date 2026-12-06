package newhorizon.content;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.*;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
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
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.effect.MultiEffect;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.gen.Fire;
import mindustry.graphics.Trail;
import mindustry.type.UnitType;
import mindustry.ui.Fonts;
import newhorizon.NHSetting;
import newhorizon.expand.entities.UltFire;
import newhorizon.util.func.NHFunc;
import newhorizon.util.func.NHInterp;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.NHTrail;
import newhorizon.util.graphic.NHTrailPolyRenderer;
import newhorizon.util.graphic.OptionalMultiEffect;
import newhorizon.util.struct.Vec2Seq;

import static arc.graphics.g2d.Draw.rect;
import static arc.graphics.g2d.Draw.*;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;
import static mindustry.Vars.state;
import static mindustry.Vars.tilesize;

public class FxPresets {
    public static final float EFFECT_MASK = Layer.effect + 0.0001f;
    public static final float EFFECT_BOTTOM = Layer.bullet - 0.11f;
    public static final float lightningAlign = 0.5f;
    private static final Rand rand = new Rand();
    private static final Vec2 v = new Vec2();

    public static Effect
    cautionOutline = new Effect(60f, e -> {
        Draw.color(e.color);
        Lines.stroke(e.fout() * 2f);
        Lines.square(e.x, e.y, e.rotation + e.rotation / 8 * e.fin(Interp.circleOut) + 1);
    }),

    missileShoot = new Effect(130f, 300f, e -> {
        color(e.color);
        alpha(0.67f * e.fout(0.9f));
        rand.setSeed(e.id);
        for (int i = 0; i < 35; i++) {
            v.trns(e.rotation + 180f + rand.range(21f), rand.random(e.finpow() * 90f)).add(rand.range(3f), rand.range(3f));
            e.scaled(e.lifetime * rand.random(0.2f, 1f), b -> {
                Fill.circle(e.x + v.x, e.y + v.y, b.fout() * 9f + 0.3f);
            });
        }
    }),

    crossSpinBlast = new Effect(150f, 600f, e -> {
        float scl = 1f;
        Draw.color(e.color, Color.white, e.fout() * 0.25f);
        float extend = Mathf.curve(e.fin(), 0f, 0.015f) * scl;
        float rot = e.fout(Interp.pow3In);

        for (int i : Mathf.signs) {
            DrawFunc.tri(e.x, e.y, 9f * e.foutpowdown() * scl, 100f + 300f * extend, e.rotation + 180f * rot + (float) (90 * i) + 45f);
            DrawFunc.tri(e.x, e.y, 9f * e.foutpowdown() * scl, 100f + 300f * extend, e.rotation + 180f * rot + (float) (90 * i) - 45f);
        }

        for (int i : Mathf.signs) {
            DrawFunc.tri(e.x, e.y, 6f * e.foutpowdown() * scl, 40f + 120f * extend, e.rotation + 270f * rot + (float) (90 * i) + 45f);
            DrawFunc.tri(e.x, e.y, 6f * e.foutpowdown() * scl, 40f + 120f * extend, e.rotation + 270f * rot + (float) (90 * i) - 45f);
        }
    }).followParent(true).layer(100f),

    energyUnitBlast = new Effect(150f, 1600f, e -> {
        float rad = e.rotation;
        rand.setSeed(e.id);

        Draw.color(Color.white, e.color, e.fin() / 5 + 0.6f);
        float circleRad = e.fin(Interp.circleOut) * rad;
        Lines.stroke(12 * e.fout());
        Lines.circle(e.x, e.y, circleRad);

        e.scaled(120f, i -> {
            Fill.circle(i.x, i.y, rad * i.fout() / 2);
            Lines.stroke(18 * i.fout());
            Lines.circle(i.x, i.y, i.fin(Interp.circleOut) * rad * 1.2f);

            Angles.randLenVectors(i.id, (int) (rad / 4), rad / 6, rad * (1 + i.fout(Interp.circleOut)) / 2f, (x, y) -> {
                float angle = Mathf.angle(x, y);
                float width = i.foutpowdown() * rand.random(rad / 8, rad / 10);
                float length = rand.random(rad / 2, rad) * i.fout(Interp.circleOut);

                Draw.color(i.color);
                DrawFunc.tri(i.x + x, i.y + y, width, rad / 8 * i.fout(Interp.circleOut), angle - 180);
                DrawFunc.tri(i.x + x, i.y + y, width, length, angle);

                Draw.color(Color.black);

                width *= i.fout();

                DrawFunc.tri(i.x + x, i.y + y, width / 2, rad / 8 * i.fout(Interp.circleOut) * 0.9f * i.fout(), angle - 180);
                DrawFunc.tri(i.x + x, i.y + y, width / 2, length / 1.5f * i.fout(), angle);
            });

            Draw.color(Color.black);
            Fill.circle(i.x, i.y, rad * i.fout() * 0.375f);
        });

        Drawf.light(e.x, e.y, rad * e.fout() * 4f * Mathf.curve(e.fin(), 0f, 0.05f), e.color, 0.7f);
    }).layer(Layer.effect + 0.001f),

    absorbFix = new Effect(12, e -> {
        color(e.color);
        stroke(2f * e.fout());
        Lines.circle(e.x, e.y, 5f * e.fout());
    }),

    collapserBulletExplode = new Effect(300f, 1600f, e -> {
        float rad = 150f;
        rand.setSeed(e.id);

        Draw.color(Color.white, e.color, e.fin() + 0.6f);
        float circleRad = e.fin(Interp.circleOut) * rad * 4f;
        Lines.stroke(12 * e.fout());
        Lines.circle(e.x, e.y, circleRad);
        for (int i = 0; i < 24; i++) {
            Tmp.v1.set(1, 0).setToRandomDirection(rand).scl(circleRad);
            DrawFunc.tri(e.x + Tmp.v1.x, e.y + Tmp.v1.y, rand.random(circleRad / 16, circleRad / 12) * e.fout(), rand.random(circleRad / 4, circleRad / 1.5f) * (1 + e.fin()) / 2, Tmp.v1.angle() - 180);
        }

        if (NHSetting.enableDetails()) {
            Draw.blend(Blending.additive);
            Draw.z(Layer.effect + 0.1f);

            Fill.light(e.x, e.y, circleVertices(circleRad), circleRad, Color.clear, Tmp.c1.set(Draw.getColor()).a(e.fout(Interp.pow10Out)));
            Draw.blend();
            Draw.z(Layer.effect);
        }

        e.scaled(120f, i -> {
            Draw.color(Color.white, i.color, i.fin() + 0.4f);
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

                    Draw.color(i.color);
                    DrawFunc.tri(i.x + x, i.y + y, width, rad / 3 * i.fout(Interp.circleOut), angle - 180);
                    DrawFunc.tri(i.x + x, i.y + y, width, length, angle);

                    Draw.color(Color.black);

                    width *= i.fout();

                    DrawFunc.tri(i.x + x, i.y + y, width / 2, rad / 3 * i.fout(Interp.circleOut) * 0.9f * i.fout(), angle - 180);
                    DrawFunc.tri(i.x + x, i.y + y, width / 2, length / 1.5f * i.fout(), angle);
                });

            Draw.color(Color.black);
            Fill.circle(i.x, i.y, rad * i.fout() * 0.75f);
        });

        Drawf.light(e.x, e.y, rad * e.fout(Interp.circleOut) * 4f, e.color, 0.7f);
    }).layer(Layer.effect + 0.001f),

    hitSpark = FxBuilder.hitSparkDynamic(45f, 8, 20f, 1.95f, 4.25f, 1f),

    hitSparkLarge = FxBuilder.hitSparkDynamic(40f, 18, 27f, 4f, 8f, 2f),

    hitSparkHuge = FxBuilder.hitSparkDynamic(70f, 26, 65f, 6f, 9f, 3f),

    /**
     * {@link Effect.EffectContainer#data}<{@link Position}> as Target
     */

    chainLightningFade = new Effect(220f, 500f, e -> {
        if (!(e.data instanceof Position)) return;
        Position p = e.data();
        float tx = p.getX(), ty = p.getY(), dst = Mathf.dst(e.x, e.y, tx, ty);
        Tmp.v1.set(p).sub(e.x, e.y).nor();

        e.lifetime = dst * 0.3f;
        float normx = Tmp.v1.x, normy = Tmp.v1.y;
        float range = e.rotation;
        int links = Mathf.ceil(dst / range);
        float spacing = dst / links;

        stroke(2.5f * Mathf.curve(e.fout(), 0, 0.7f));
        color(e.color, Color.white, e.fout() * 0.6f);

        beginLine();

        Fill.circle(e.x, e.y, getStroke() / 2);
        linePoint(e.x, e.y);

        rand.setSeed(e.id);

        float fin = Mathf.curve(e.fin(), 0, lightningAlign);
        int i;
        float nx = e.x, ny = e.y;
        for (i = 0; i < (int) (links * fin); i++) {
            if (i == links - 1) {
                nx = tx;
                ny = ty;
            } else {
                float len = (i + 1) * spacing;
                Tmp.v1.setToRandomDirection(rand).scl(range / 2f);
                nx = e.x + normx * len + Tmp.v1.x;
                ny = e.y + normy * len + Tmp.v1.y;
            }

            linePoint(nx, ny);
        }

        if (NHSetting.enableDetails() && i < links) {
            float f = Mathf.clamp(fin * links % 1);
            float len = (i + 1) * spacing;
            Tmp.v1.setToRandomDirection(rand).scl(range / 2f);
            Tmp.v2.set(nx, ny);
            if (i == links - 1) Tmp.v2.lerp(tx, ty, f);
            else Tmp.v2.lerp(e.x + (normx * len + Tmp.v1.x), e.y + (normy * len + Tmp.v1.y), f);

            linePoint(Tmp.v2.x, Tmp.v2.y);
            Fill.circle(Tmp.v2.x, Tmp.v2.y, getStroke() / 2);
        }

        endLine();
    }).followParent(false),

    /**
     * {@link Effect.EffectContainer} as Target
     */

    chainLightningFadeReversed = new Effect(220f, 500f, e -> {
        if (!(e.data instanceof Position)) return;
        Position p = e.data();
        float tx = e.x, ty = e.y, dst = Mathf.dst(p.getX(), p.getY(), tx, ty);
        Tmp.v1.set(e.x, e.y).sub(p).nor();

        e.lifetime = dst * 0.3f;
        float normx = Tmp.v1.x, normy = Tmp.v1.y;
        float range = e.rotation;
        int links = Mathf.ceil(dst / range);
        float spacing = dst / links;

        Lines.stroke(2.5f * Mathf.curve(e.fout(), 0, 0.7f));
        color(e.color, Color.white, e.fout() * 0.6f);

        Lines.beginLine();

        Fill.circle(p.getX(), p.getY(), Lines.getStroke() / 2);
        Lines.linePoint(p);

        rand.setSeed(e.id);

        float fin = Mathf.curve(e.fin(), 0, lightningAlign);
        int i;
        float nx = p.getX(), ny = p.getY();
        for (i = 0; i < (int) (links * fin); i++) {
            if (i == links - 1) {
                nx = tx;
                ny = ty;
            } else {
                float len = (i + 1) * spacing;
                Tmp.v1.setToRandomDirection(rand).scl(range / 2f);
                nx = p.getX() + normx * len + Tmp.v1.x;
                ny = p.getY() + normy * len + Tmp.v1.y;
            }

            linePoint(nx, ny);
        }

        if (NHSetting.enableDetails() && i < links) {
            float f = Mathf.clamp(fin * links % 1);
            float len = (i + 1) * spacing;
            Tmp.v1.setToRandomDirection(rand).scl(range / 2f);
            Tmp.v2.set(nx, ny);
            if (i == links - 1) Tmp.v2.lerp(tx, ty, f);
            else Tmp.v2.lerp(p.getX() + (normx * len + Tmp.v1.x), p.getY() + (normy * len + Tmp.v1.y), f);

            linePoint(Tmp.v2.x, Tmp.v2.y);
            Fill.circle(Tmp.v2.x, Tmp.v2.y, getStroke() / 2);
        }

        Lines.endLine();
    }).followParent(false),

    lightningHitLarge = FxBuilder.lightningHitLargeDynamic(),

    lightningHitSmall = new Effect(Fx.chainLightning.lifetime, e -> {
        color(Color.white, e.color, e.fin() + 0.25f);

        e.scaled(7f, s -> {
            stroke(0.5f + s.fout());
            Lines.circle(e.x, e.y, s.fin() * (e.rotation + 12f));
        });

        stroke(0.75f + e.fout());

        randLenVectors(e.id, 6, e.fin() * e.rotation + 7f, (x, y) -> lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fout() * 4 + 2f));

        Fill.circle(e.x, e.y, 2.5f * e.fout());
    }),

    absorb = new Effect(20f, e -> {
        color(e.color);
        stroke(e.rotation * e.fout());
        Lines.poly(e.x, e.y, 6, (e.rotation + e.rotation * e.fin(Interp.pow2In) * 1.75f) / 2f);
    }),

    project = new Effect(60f, 1600f, e -> {
        if (!(e.data instanceof Position)) return;
        Position data = e.data();
        color(e.color);

        Lines.stroke(e.rotation * e.fout(0.5f));
        Lines.line(e.x, e.y, data.getX(), data.getY(), false);
        Fill.circle(e.x, e.y, Lines.getStroke() * 1.25f);
        Fill.circle(data.getX(), data.getY(), Lines.getStroke() * 2f);
    }),

    transport = new Effect(22f, 400, e -> {
        if (!(e.data instanceof Position)) return;
        Position to = e.data();
        Tmp.v1.set(e.x, e.y).interpolate(Tmp.v2.set(to), e.fin(), Interp.pow3)
                .add(Tmp.v2.sub(e.x, e.y).nor().rotate90(1).scl(Mathf.randomSeedRange(e.id, 1f) * e.fslope() * 10f));
        float x = Tmp.v1.x, y = Tmp.v1.y;
        float size = 1f;

        color(e.color, Color.white, e.fout() * 0.75f);
        Fill.circle(x, y, e.fslope() * e.rotation * size);
    }),

    square45_4_45 = FxBuilder.squareSparkDynamic(45f, 5, 20f, 4f, 6f, false),

    square45_6_45 = FxBuilder.squareSparkDynamic(45f, 6, 27f, 5f, 9f, true),

    square45_8_45 = FxBuilder.squareSparkDynamic(45f, 7, 34f, 8f, 12f, true),

    poly = FxBuilder.polyPulseDynamic(25f, null, 2f, 2f),

    healEffectSky = FxBuilder.polyPulse(11f, NHColor.lightSkyBack, 2f, 2f, 79f),

    activeEffectSky = FxBuilder.polyPulseDynamic(22f, NHColor.lightSkyBack, 3f, 4f),

    spawnWave = FxBuilder.circlePulse(60f, false, 3f),

    trailToGray = FxBuilder.trailDust(50f, true, false),

    trailFromWhite = FxBuilder.trailDust(50f, false, true),

    boolSelector = new Effect(0, 0, e -> {
    }),

    skyTrail = new Effect(22, e -> {
        color(NHColor.lightSkyBack, Pal.gray, e.fin() * 0.6f);

        rand.setSeed(e.id);
        randLenVectors(e.id, 3, e.finpow() * 13, e.rotation - 180, 30f, (x, y) -> {
            Fill.poly(e.x + x, e.y + y, 6, rand.random(2, 4) * e.foutpow(), e.rotation);
        });
    }),

    circleOut = FxBuilder.circleOutDynamic(60f, 2.5f),

    circleOutQuick = FxBuilder.circleOutDynamic(30f, 2.5f),

    circleOutLong = FxBuilder.circleOutDynamic(120f, 2.5f),

    shuttle = FxBuilder.shuttleTrail(false),

    shuttleLerp = new Effect(180f, 800f, e -> {
        if (!(e.data instanceof Float)) return;
        float f = Mathf.curve(e.fin(Interp.pow5In), 0f, 0.07f) * Mathf.curve(e.fout(), 0f, 0.4f);
        float len = e.data();

        color(e.color);
        v.trns(e.rotation - 90, (len + Mathf.randomSeed(e.id, 0, len)) * e.fin(Interp.circleOut));
        for (int i : Mathf.signs)
            DrawFunc.tri(e.x + v.x, e.y + v.y, Mathf.clamp(len / 8, 8, 25) * (f + e.fout(0.2f) * 2f) / 3.5f, len * 1.75f * e.fin(Interp.circleOut), e.rotation + 90 + i * 90);
    }),

    circle = FxBuilder.circlePulse(25f, true, 0f),

    spawn = new Effect(100f, e -> {
        TextureRegion pointerRegion = NHContent.pointerRegion;

        Draw.color(e.color);

        for (int j = 1; j <= 3; j++) {
            for (int i = 0; i < 4; i++) {
                float length = e.rotation * 3f + tilesize;
                float x = Angles.trnsx(i * 90, -length), y = Angles.trnsy(i * 90, -length);
                e.scaled(30 * j, k -> {
                    float signSize = e.rotation / tilesize / 3f * Draw.scl * k.fout();
                    Draw.rect(pointerRegion, e.x + x * k.finpow(), e.y + y * k.finpow(), pointerRegion.width * signSize, pointerRegion.height * signSize, Angles.angle(x, y) - 90);
                    Drawf.light(e.x + x, e.y + y, e.fout() * signSize * pointerRegion.height, e.color, 0.7f);
                });
            }
        }
    }),

    jumpTrail = new Effect(120f, 5000, e -> {
        if (!(e.data instanceof UnitType)) return;
        UnitType type = e.data();
        color(type.engineColor == null ? e.color : type.engineColor);

        if (type.engineLayer > 0) Draw.z(type.engineLayer);
        else Draw.z((type.lowAltitude ? Layer.flyingUnitLow : Layer.flyingUnit) - 0.001f);

        for (int index = 0; index < type.engines.size; index++) {
            UnitType.UnitEngine engine = type.engines.get(index);

            if (Angles.angleDist(engine.rotation, -90) > 75) return;
            float ang = Mathf.slerp(engine.rotation, -90, 0.75f);

            //noinspection SuspiciousNameCombination
            Tmp.v1.trns(e.rotation, engine.y, -engine.x);

            e.scaled(80, i -> {
                DrawFunc.tri(i.x + Tmp.v1.x, i.y + Tmp.v1.y, engine.radius * 1.5f * i.fout(Interp.slowFast), 3000 * engine.radius / (type.engineSize + 4), i.rotation + ang - 90);
                Fill.circle(i.x + Tmp.v1.x, i.y + Tmp.v1.y, engine.radius * 1.5f * i.fout(Interp.slowFast));
            });

            randLenVectors(e.id + index, 22, 400 * engine.radius / (type.engineSize + 4), e.rotation + ang - 90, 0f, (x, y) -> lineAngle(e.x + x + Tmp.v1.x, e.y + y + Tmp.v1.y, Mathf.angle(x, y), e.fout() * 60));
        }

        Draw.color();
        Draw.mixcol(e.color, 1);
        Draw.rect(type.fullIcon, e.x, e.y, type.fullIcon.width * e.fout(Interp.pow2Out) * Draw.scl * 1.2f, type.fullIcon.height * e.fout(Interp.pow2Out) * Draw.scl * 1.2f, e.rotation - 90f);
        Draw.reset();
    }),

    dataTransport = new Effect(60f, 100f, e -> {
        rand.setSeed(e.id);
        int i = rand.random(8, 10000);

        Vec2 vec2 = Tmp.v1.setToRandomDirection(rand).scl(rand.random(36f, 80f) * e.rotation * e.fout(Interp.pow2Out)).add(e.x, e.y);

        String text = Integer.toBinaryString(i).substring(1);

        Font font = Fonts.tech;
        GlyphLayout layout = Pools.obtain(GlyphLayout.class, GlyphLayout::new);
        boolean ints = font.usesIntegerPositions();
        font.setUseIntegerPositions(false);
        font.getData().setScale(Mathf.curve(e.fin(), 0, 0.1f) * e.rotation * (e.fout(Interp.pow2In) * 3 + 1) / 4 / Scl.scl(1f) + 0.01f);
        layout.setText(font, text);
        font.setColor(e.color);

        font.draw(text, vec2.x, vec2.y, 1);

        font.setUseIntegerPositions(ints);
        font.setColor(Color.white);
        font.getData().setScale(1f);
        Draw.reset();
        Pools.free(layout);
    }),

    darkEnergySpread = new Effect(32f, e -> randLenVectors(e.id, 2, 6 + 45 * e.fin(), (x, y) -> {
        color(NHColor.darkEnrColor);
        Fill.circle(e.x + x, e.y + y, e.fout() * 15f);
        color(NHColor.darkEnr);
        Fill.circle(e.x + x, e.y + y, e.fout() * 9f);
        Drawf.light(e.x + x, e.y + y, e.fout() * 25f, NHColor.darkEnrColor, 0.7f);
    })),

    largeDarkEnergyHitCircle = new Effect(20f, e -> {
        Color base = FxBuilder.energyColor(e.color);
        Color dark = FxBuilder.energyDark(base);
        color(base);
        Fill.circle(e.x, e.y, e.fout() * 44);
        randLenVectors(e.id, 5, 60f * e.fin(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 8));
        color(dark);
        Fill.circle(e.x, e.y, e.fout() * 30);
        Drawf.light(e.x, e.y, e.fout() * 55f, base, 0.7f);
    }),

    largeDarkEnergyHit = new Effect(50, e -> {
        Color base = FxBuilder.energyColor(e.color);
        Color dark = FxBuilder.energyDark(base);
        color(base);
        Fill.circle(e.x, e.y, e.fout() * 44);
        stroke(e.fout() * 3.2f);
        circle(e.x, e.y, e.fin() * 80);
        stroke(e.fout() * 2.5f);
        circle(e.x, e.y, e.fin() * 50);
        stroke(e.fout() * 3.2f);
        randLenVectors(e.id, 30, 18 + 80 * e.fin(), (x, y) -> {
            lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 14 + 5);
        });

        Draw.z(EFFECT_MASK);
        color(dark);
        Fill.circle(e.x, e.y, e.fout() * 30);
        Drawf.light(e.x, e.y, e.fout() * 80f, base, 0.7f);

        Draw.z(EFFECT_BOTTOM);
        Fill.circle(e.x, e.y, e.fout() * 31);
        Draw.z(Layer.effect - 0.0001f);
    }).layer(Layer.effect - 0.0001f),

    mediumDarkEnergyHit = new Effect(23, e -> {
        Color base = FxBuilder.energyColor(e.color);
        Color dark = FxBuilder.energyDark(base);
        color(base);
        stroke(e.fout() * 2.8f);
        circle(e.x, e.y, e.fin() * 60);
        stroke(e.fout() * 2.12f);
        circle(e.x, e.y, e.fin() * 35);

        stroke(e.fout() * 2.25f);
        randLenVectors(e.id, 9, 7f + 60f * e.finpow(), (x, y) -> lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), 4f + e.fout() * 12f));

        Fill.circle(e.x, e.y, e.fout() * 22);
        color(dark);
        Fill.circle(e.x, e.y, e.fout() * 14);
        Drawf.light(e.x, e.y, e.fout() * 80f, base, 0.7f);
    }),

    darkEnergySmokeBig = new Effect(30f, e -> {
        Color base = FxBuilder.energyColor(e.color);
        Color dark = FxBuilder.energyDark(base);
        color(base);
        Fill.circle(e.x, e.y, e.fout() * 32);
        color(dark);
        Fill.circle(e.x, e.y, e.fout() * 20);
        Drawf.light(e.x, e.y, e.fout() * 36f, base, 0.7f);
    }),

    darkEnergyShootBig = FxBuilder.dualRingShockwave(null, 40f, 120f),

    polyTrail = new Effect(25f, e -> {
        color(e.color, Pal.gray, e.fin());
        randLenVectors(e.id, 4, 46f * e.fin(), (x, y) -> {
            Fill.poly(e.x + x, e.y + y, 6, e.rotation * e.fslope() * e.fout());
            Drawf.light(e.x + x, e.y + y, e.fout() * e.rotation * 1.15f, e.color, 0.7f);
        });
    }),

    darkEnergyLaserShoot = new Effect(26f, 880, e -> {
        color(Color.white, NHColor.darkEnrColor, e.fin() * 0.75f);
        float length = !(e.data instanceof Float) ? 70f : (Float) e.data;
        randLenVectors(e.id, 9, length, e.rotation, 0f, (x, y) -> {
            lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fout() * (length / 14));
            Drawf.light(e.x + x, e.y + y, e.fout() * (length / 12), NHColor.darkEnrColor, 0.7f);
        });
    }),

    circleShieldBreak = new Effect(30f, 600f, e -> {
        color(e.color);
        stroke(3f * e.fout());
        Lines.circle(e.x, e.y, e.rotation + e.fin() * 5f);
    }).followParent(true),

    darkEnergySmoke = new Effect(25, e -> {
        color(NHColor.darkEnrColor);
        randLenVectors(e.id, 4, 60 * e.fin(), e.rotation, 30, (x, y) -> {
            Fill.circle(e.x + x, e.y + y, e.fout() * 4);
            Drawf.light(e.x + x, e.y + y, e.fout() * 4.5f, NHColor.darkEnrColor, 0.7f);
        });
    }),

    darkEnergyShoot = new Effect(25, e -> {
        color(NHColor.darkEnrColor);
        for (int i : Mathf.signs) {
            DrawFunc.tri(e.x, e.y, 2 + 2 * e.fout(), 28 * e.fout(), e.rotation + 90 * i);
        }
    }),

    hugeTrail = new Effect(40f, e -> {
        Draw.color(e.color);
        Draw.alpha(e.fout(0.85f) * 0.85f);
        Angles.randLenVectors(e.id, 6, 2f + e.rotation * 5f * e.finpow(), (x, y) -> {
            Fill.circle(e.x + x / 2f, e.y + y / 2f, e.fout(Interp.pow3Out) * e.rotation);
        });
    }),

    hugeSmokeGray = FxBuilder.hugeSmoke(40f, Color.gray, Color.darkGray),

    hugeSmoke = FxBuilder.hugeSmoke(40f),

    hugeSmokeLong = FxBuilder.hugeSmoke(120f),

    darkEnergyChargeBegin = new Effect(130f, e -> {
        Color base = FxBuilder.energyColor(e.color);
        Color dark = FxBuilder.energyDark(base);
        color(base);
        Fill.circle(e.x, e.y, e.fin() * 32);
        stroke(e.fin() * 3.7f);
        circle(e.x, e.y, e.fout() * 80);
        Draw.z(EFFECT_MASK);
        color(dark);
        Fill.circle(e.x, e.y, e.fin() * 20);

        Draw.z(EFFECT_BOTTOM);
        color(dark);
        Fill.circle(e.x, e.y, e.fin() * 22);
        Drawf.light(e.x, e.y, e.fin() * 35f, base, 0.7f);
    }),

    upgrading = new Effect(30, e -> {
        color(e.color);
        float drawSize = e.rotation * tilesize * e.fout();
        rect(Core.atlas.find("new-horizon-upgrade"), e.x, e.y + e.rotation * tilesize * 1.35f * e.finpow(), drawSize, drawSize);
    }),

    darkErnExplosion = new Effect(40, e -> {
        Color base = FxBuilder.energyColor(e.color);
        color(base);
        e.scaled(20, i -> {
            stroke(3f * i.foutpow());
            circle(e.x, e.y, 3f + i.finpow() * 80f);
        });

        stroke(e.fout());
        randLenVectors(e.id + 1, 8, 1f + 60f * e.finpow(), (x, y) -> lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), 1f + e.fout() * 3f));

        color(Color.gray);

        randLenVectors(e.id, 5, 2f + 70 * e.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 4f + 0.5f));

        Drawf.light(e.x, e.y, e.fout(Interp.pow2Out) * 100f, base, 0.7f);
    }),

    lightSkyCircleSplash = FxBuilder.splashDust(NHColor.lightSkyBack, 3f, 3.5f, false),

    darkEnrCircleSplash = FxBuilder.splashDust(NHColor.darkEnrColor, 4.5f, 5f, false),

    circleSplash = FxBuilder.splashDust(3f, 3.5f, true),

    thurmixHit = new Effect(35f, 80f, e -> {
        color(NHColor.thurmixRedLight, Color.white, e.fin());
        stroke(3 * e.fout());
        circle(e.x, e.y, 75f * e.fin());

        stroke(1.3f * e.fslope());
        e.scaled(20f, i -> randLenVectors(e.id, 11, 1f + 60f * i.finpow(), (x, y) -> lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), 5f + i.fslope() * 8f)));

        color(Color.gray);
        randLenVectors(e.id + 1, 7, 8f + 70 * e.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 6f + 0.5f));
        Drawf.light(e.x, e.y, e.fout() * 80f, NHColor.thurmixRedLight, 0.7f);
    }),

    hyperCloud = new Effect(140f, 400f, e -> {
        randLenVectors(e.id, 20, e.finpow() * 160f, (x, y) -> {
            float size = e.fout() * 15f;
            Draw.color(e.color, Color.lightGray, e.fin());
            Fill.circle(e.x + x, e.y + y, size / 2f);
            Drawf.light(e.x + x, e.y + y, e.fout() * size, e.color, 0.7f);
        });
    }),

    hyperExplode = new Effect(30f, e -> {
        color(e.color, Color.white, e.fout() * 0.75f);
        stroke(1.3f * e.fslope());
        circle(e.x, e.y, 45f * e.fin());
        randLenVectors(e.id + 1, 5, 8f + 60 * e.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 7f));
        Drawf.light(e.x, e.y, e.fout() * 70f, e.color, 0.7f);
    }),

    emped = new Effect(20f, e -> {
        color(Color.valueOf("#F7B080"), Color.valueOf("#915923"), e.fin());

        stroke(e.fout() * 2.4f);
        randLenVectors(e.id, 4, 7 + 50 * e.fin(), (x, y) -> {
            lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 5 + 1);
        });

        color(Color.gray, Color.darkGray, e.fin());
        randLenVectors(e.id, 3, 3 + 28 * e.fin(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 4f));
    }),

    hyperSpace = new Effect(600f, 300f, e -> {
        color(e.color);
        final float step = 0.2475f;
        float finX = Mathf.curve(e.fslope(), 0, step);
        float finY = Mathf.curve(e.fslope(), step + 0.05f, step * 2);

        Fill.rect(e.x, e.y, e.rotation * finX, (e.rotation - 1) * finY + 1);
    }),

    triTrail = new Effect(28f, 50f, e -> {
        Rand rand = NHFunc.rand;
        rand.setSeed(e.id);
        Draw.color(e.color, Color.white, e.fout() * 0.6f);
        for (int i : Mathf.signs) {
            float ang = e.rotation - 180 + rand.random(10, 45) * i;
            Tmp.v1.trns(ang, rand.random(4, 14) * (0.75f + e.fin() * 1.5f)).scl(0.3f + e.fin(Interp.pow3Out)).add(e.x, e.y);
            DrawFunc.arrow(Tmp.v1.x, Tmp.v1.y, rand.random(3, 6.5f) * e.fout(), rand.random(17, 28) * e.fout(Interp.pow3Out) * Mathf.curve(e.fin(), 0, 0.05f), rand.random(-4, -8) * e.fout(), ang);
        }
    }),

    ultFireBurn = new Effect(25f, e -> {
        color(NHColor.lightSkyBack, Color.gray, e.fin() * 0.75f);

        randLenVectors(e.id, 2, 2f + e.fin() * 7f, (x, y) -> {
            Fill.square(e.x + x, e.y + y, 0.2f + e.fout() * 1.5f, 45);
        });
    }).layer(Layer.bullet + 1),

    lightningFade = new Effect(PosLightning.lifetime, 1200f, e -> {
        if (!(e.data instanceof Vec2Seq)) return;
        Vec2Seq points = e.data();

        e.lifetime = points.size() < 2 ? 0 : 1000;
        int strokeOffset = (int) e.rotation;

        if (points.size() > strokeOffset + 1 && strokeOffset > 0 && points.size() > 2) {
            points.removeRange(0, points.size() - strokeOffset - 1);
        }

        if (!state.isPaused() && points.any()) {
            points.remove(0);
        }

        if (points.size() < 2) return;

        Vec2 data = points.peekTmp(); //x -> stroke, y -> fadeOffset;
        float stroke = data.x;
        float fadeOffset = data.y;

        Draw.color(e.color);
        for (int i = 1; i < points.size() - 1; i++) {
//				Draw.alpha(Mathf.clamp((float)(i + fadeOffset - e.time) / points.size()));
            Lines.stroke(Mathf.clamp((i + fadeOffset / 2f) / points.size() * (strokeOffset - (points.size() - i)) / strokeOffset) * stroke);
            Vec2 from = points.setVec2(i - 1, Tmp.v1);
            Vec2 to = points.setVec2(i, Tmp.v2);
            Lines.line(from.x, from.y, to.x, to.y, false);
            Fill.circle(from.x, from.y, Lines.getStroke() / 2);
        }

        Vec2 last = points.tmpVec2(points.size() - 2);
        Fill.circle(last.x, last.y, Lines.getStroke() / 2);
    }).layer(Layer.effect - 0.001f),

    crossBlastArrow45 = new Effect(65, 140, e -> {
        color(e.color, Color.white, e.fout() * 0.55f);
        Drawf.light(e.x, e.y, e.fout() * 70, e.color, 0.7f);

        e.scaled(10f, i -> {
            stroke(1.35f * i.fout());
            circle(e.x, e.y, 49 * i.finpow());
        });

        rand.setSeed(e.id);
        float sizeDiv = 138;
        float randL = rand.random(sizeDiv);

        float f = Mathf.curve(e.fin(), 0, 0.05f);

        for (int i = 0; i < 4; i++) {
            Tmp.v1.trns(45 + i * 90, 66);
            DrawFunc.arrow(e.x + Tmp.v1.x, e.y + Tmp.v1.y, 27.5f * (e.fout() * 3f + 1) / 4 * e.fout(Interp.pow3In), (sizeDiv + randL) * f * e.fout(Interp.pow3), -randL / 6f * f, i * 90 + 45);
        }
    }),

    crossBlast = new Effect(35, 140, e -> {
        color(e.color, Color.white, e.fout() * 0.55f);
        Drawf.light(e.x, e.y, e.fout() * 70, e.color, 0.7f);

        e.scaled(10f, i -> {
            stroke(1.35f * i.fout());
            circle(e.x, e.y, 49 * i.finpow());
        });

        rand.setSeed(e.id);
        float sizeDiv = 35;
        float randL = rand.random(sizeDiv);

        for (int i = 0; i < 4; i++) {
            DrawFunc.tri(e.x, e.y, 3.5f * (e.fout() * 3f + 1) / 4 * (e.fout(Interp.pow3In) + 0.5f) / 1.5f, (sizeDiv + randL) * Mathf.curve(e.fin(), 0, 0.05f) * e.fout(Interp.pow3), i * 90);
        }
    }),

    crossBlast_45 = new Effect(35, 140, e -> {
        color(e.color, Color.white, e.fout() * 0.55f);
        Drawf.light(e.x, e.y, e.fout() * 70, e.color, 0.7f);

        e.scaled(10f, i -> {
            stroke(1.35f * i.fout());
            circle(e.x, e.y, 55 * i.finpow());
        });

        rand.setSeed(e.id);
        float sizeDiv = 60;
        float randL = rand.random(sizeDiv);

        for (int i = 0; i < 4; i++) {
            DrawFunc.tri(e.x, e.y, 5.85f * (e.fout() * 3f + 1) / 4 * (e.fout(Interp.pow3In) + 0.5f) / 1.5f, (sizeDiv + randL) * Mathf.curve(e.fin(), 0, 0.05f) * e.fout(Interp.pow3), i * 90 + 45);
        }
    }),

    triSpark = FxBuilder.triSparkSmall(),

    triSpark1 = FxBuilder.triSparkFixed(Pal.techBlue),

    triSpark2 = FxBuilder.triSparkFixed(NHColor.ancient);
    public static final Effect triEnd = new Effect(16f, e -> {
        color(e.color);
        Drawf.tri(e.x, e.y, e.fout() * 1.5f, 6f, e.rotation);
    });

    public static final Effect triShoot = new Effect(16f, e -> {
        color(e.color);
        float w = 1.2f + 4 * e.fout();

        Drawf.tri(e.x, e.y, w, 30f * e.fout(), e.rotation);
        color(e.color);

        for (int i : Mathf.signs) {
            Drawf.tri(e.x, e.y, w * 0.9f, 22f * e.fout(), e.rotation + i * 60f);
        }

        Drawf.tri(e.x, e.y, w, 4f * e.fout(), e.rotation + 180f);
    });
    public static final Effect factorySmoke = new Effect(80f, e -> {
        Fx.rand.setSeed(e.id);
        Draw.color(Color.lightGray, Color.gray, e.fin());
        Angles.randLenVectors(e.id, 4, 2f + 12f * e.fin(Interp.pow3Out), (x, y) ->
                Fill.circle(e.x + x, e.y + y, e.fout() * Fx.rand.random(1, 2.5f))
        );
    }).layer(Layer.blockOver + 1);
    public static final Effect shieldBreakPoly = new Effect(40, e -> {
        color(e.color);
        stroke(3f * e.fout());
        Lines.poly(e.x, e.y, 4, e.rotation + e.fin(), 45f);
    }).followParent(true);
    public static final Effect drillDustSquare45 = new Effect(30f, e -> {
        Draw.color(e.color, Color.white, e.fout() * 0.66f);
        Draw.alpha(0.55f * e.fout() + 0.5f);
        Angles.randLenVectors(e.id, 2, 4f + e.finpow() * 17f, (x, y) -> {
            Fill.square(e.x + x, e.y + y, e.fout() * NHFunc.rand(e.id).random(2.5f, 4), 45);
        });
    });

    public static final Effect drillDustPoly = new Effect(30f, e -> {
        Draw.color(e.color, Color.white, e.fout() * 0.66f);
        Draw.alpha(0.55f * e.fout() + 0.5f);
        Angles.randLenVectors(e.id, 4, 4f + e.finpow() * 17f, (x, y) -> {
            Fill.poly(e.x + x, e.y + y, 3, e.fout() * NHFunc.rand(e.id).random(2.5f, 4), NHFunc.rand(e.id).random(360f));
        });
    });
    public static final Effect energyTeleport = new Effect(90, 150, e -> {
        color(e.color, Color.white, e.fin() * 0.7f);
        Fill.circle(e.x, e.y, e.fout() * e.rotation * 1.25f);
        stroke(e.fout() * 3.2f);
        circle(e.x, e.y, e.fin() * e.rotation * 1.75f);
        stroke(e.fout() * 2.5f);
        circle(e.x, e.y, e.fin() * e.rotation * 1.5f);
        stroke(e.fout() * 3.2f);
        randLenVectors(e.id, (int) e.rotation * 2, e.rotation / 1.5f + e.rotation * e.fin() * 2.75f, (x, y) -> {
            lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 14 + 5);
        });

        Fx.rand.setSeed(e.id + 100);

        randLenVectors(e.id + 100, (int) e.rotation, e.rotation / 2f + e.rotation * e.fin() * 3f, (x, y) -> {
            Fill.circle(e.x + x, e.y + y, Fx.rand.random(e.rotation, e.rotation * 2f) * e.foutpow());
        });

        color(Color.black);
        Fill.circle(e.x, e.y, e.fout() * e.rotation * 0.7f);
    });
}
