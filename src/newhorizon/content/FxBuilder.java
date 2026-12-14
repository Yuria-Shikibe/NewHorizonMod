package newhorizon.content;

import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Vec2;
import arc.struct.IntMap;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.Fires;
import mindustry.entities.effect.MultiEffect;
import mindustry.gen.Bullet;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.world.Tile;
import newhorizon.NHSetting;
import newhorizon.expand.entities.UltFire;
import newhorizon.util.func.NHFunc;
import newhorizon.util.func.NHInterp;
import newhorizon.util.graphic.DrawFunc;

import java.util.Arrays;

import static arc.graphics.g2d.Draw.*;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.randLenVectors;
import static mindustry.Vars.tilesize;

public class FxBuilder {
    public static final IntMap<Effect> same = new IntMap<>();
    private static final Rand rand = new Rand();
    private static final Rand rand2 = new Rand();
    private static final Vec2 v = new Vec2();
    private static final int[] oneArr = {1};

    public static void drawDark(Runnable runnable) {
        Draw.draw(FxPresets.EFFECT_BOTTOM, runnable);
        Draw.draw(FxPresets.EFFECT_MASK, runnable);
    }

    public static Color energyColor(Color color) {
        if (color == null || color.equals(Color.white) || color.a < 0.02f) {
            return NHColor.darkEnergy;
        }
        return color;
    }

    public static Color energyDark(Color color) {
        return Tmp.c1.set(energyColor(color)).lerp(Color.black, 0.85f);
    }

    public static Color energyFront(Color color) {
        return Tmp.c2.set(energyColor(color)).lerp(Color.white, 0.45f);
    }

    public static float fout(float fin, float margin) {
        if (fin >= 1f - margin) {
            return 1f - (fin - (1f - margin)) / margin;
        } else {
            return 1f;
        }
    }

    public static float fslope(float fin) {
        return (0.5f - Math.abs(fin - 0.5f)) * 2f;
    }

    public static Effect get(String m, Color c, Effect effect) {
        int hash = hash(m, c);
        Effect or = same.get(hash);
        if (or == null) same.put(hash, effect);
        return or == null ? effect : or;
    }

    public static int hash(String m, Color c) {
        return Arrays.hashCode(new int[]{m.hashCode(), c.hashCode()});
    }

    public static Effect cargoTransfer(boolean receive) {
        return new Effect(receive ? 26f : 28f, 20f, e -> {
            float fin = receive ? Interp.pow2In.apply(e.fout()) : Interp.pow2In.apply(e.fin());

            rand.setSeed(e.id);

            Draw.color(e.color);
            Lines.stroke((receive ? 1.6f : 1.8f) * e.fout());
            Lines.circle(e.x, e.y, receive ? 16f * (1f - fin) + 2f : 3f + fin * 15f);

            for (int i = 0; i < 10; i++) {
                float angle = rand.random(360f);
                float len = receive ? Mathf.lerp(10f + rand.random(12f), 2f, fin) : fin * (8f + rand.random(14f));
                float size = 1.2f + rand.random(2.2f);

                Fill.circle(
                        e.x + Angles.trnsx(angle, len),
                        e.y + Angles.trnsy(angle, len),
                        size * e.fout()
                );
            }

            Draw.reset();
        });
    }

    public static Effect circleOutDynamic(float lifetime, float thick) {
        return new Effect(lifetime, 500f, e -> {
            Lines.stroke(thick * e.fout(), e.color);
            Lines.circle(e.x, e.y, e.rotation * e.fin(Interp.pow3Out));
        });
    }

    public static Effect circlePulse(float lifetime, boolean whiteBlend, float strokeScale) {
        return new Effect(lifetime, e -> {
            if (whiteBlend) color(e.color, Color.white, e.fout() * 0.65f);
            else color(e.color);
            stroke((whiteBlend ? Mathf.clamp(e.rotation / 18f, 2, 6) : strokeScale) * e.fout());
            Lines.circle(e.x, e.y, e.rotation * e.finpow());
        });
    }

    public static Effect dualRingShockwave(Color color, float lifetime, float lightRadius) {
        return new Effect(lifetime, 100f, e -> {
            Color base = color == null ? energyColor(e.color) : color;
            color(base);
            stroke(e.fout() * 3.7f);
            circle(e.x, e.y, e.fin() * 100 + 15);
            stroke(e.fout() * 2.5f);
            circle(e.x, e.y, e.fin() * 60 + 15);
            randLenVectors(e.id, 15, 7f + 60f * e.finpow(), (x, y) -> lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), 4f + e.fout() * 16f));
            if (lightRadius > 0f) Drawf.light(e.x, e.y, e.fout() * lightRadius, base, 0.7f);
        });
    }

    public static Effect healTransfer(boolean receive) {
        if (receive) {
            return new Effect(11f, e -> {
                Draw.color(e.color);
                Lines.stroke(e.fout() * 1.667f);
                Lines.circle(e.x, e.y, 2f + e.finpow() * 7f);
            });
        }
        return new Effect(22f, e -> {
            Draw.color(e.color);
            Lines.stroke(e.fout() * 2f);
            Lines.circle(e.x, e.y, e.finpow() * e.rotation);
        });
    }

    public static Effect hitSparkDynamic(float lifetime, int num, float range, float lenMin, float lenMax, float lenOffset) {
        return new Effect(lifetime, e -> {
            color(e.color, Color.white, e.fout() * 0.3f);
            stroke(e.fout() * 1.6f);

            rand.setSeed(e.id);
            randLenVectors(e.id, num, e.finpow() * range, (x, y) -> {
                float ang = Mathf.angle(x, y);
                lineAngle(e.x + x, e.y + y, ang, e.fout() * rand.random(lenMin, lenMax) + lenOffset);
            });
        });
    }

    public static Effect hugeSmoke(float lifetime) {
        return hugeSmoke(lifetime, null, null);
    }

    public static Effect hugeSmoke(float lifetime, Color from, Color to) {
        return new Effect(lifetime, e -> {
            if (from == null) Draw.color(e.color);
            else Draw.color(from, to, e.fin());
            Angles.randLenVectors(e.id, 6, 2f + 19f * e.finpow(), (x, y) -> Fill.circle(e.x + x / 2f, e.y + y / 2f, e.fout() * 2f));
            e.scaled(25f, i -> Angles.randLenVectors(e.id, 6, 2f + 19f * i.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, i.fout() * 4f)));
        });
    }

    public static Effect impactCircle(float lifetime, float radius) {
        return new Effect(lifetime, e -> {
            color(e.color, Color.white, e.fout() * 0.75f);
            Lines.stroke((radius / 30f) * e.fslope());
            Lines.circle(e.x, e.y, radius * e.fin());
            Drawf.light(e.x, e.y, e.fout() * radius * 1.25f, e.color, 0.7f);
        });
    }

    public static Effect impactHexSpark(float lifetime, float radius) {
        return new Effect(lifetime, e -> {
            rand.setSeed(e.id);
            Draw.color(e.color, Color.white, e.fin());
            randLenVectors(e.id, (int) (radius / 8), 3f + radius * e.fin(), 5f, (x, y) -> {
                float randN = rand.random(120f);
                Fill.poly(e.x + x, e.y + y, 6, e.fout() * (radius / 3f) * rand.random(0.8f, 1.2f), e.rotation + randN * e.fin());
            });
        });
    }

    public static Effect impactSpark(float lifetime, float radius) {
        return new Effect(lifetime, e -> {
            color(e.color, Color.white, e.fout() * 0.3f);
            stroke(e.fout() * Mathf.sqrt(radius / 6f) * 1.5f);

            rand.setSeed(e.id);
            randLenVectors(e.id, (int) (radius / 6f), e.finpow() * radius, (x, y) -> lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fout() * rand.random(2f, 4f) * radius / 10f + 1f));
        });
    }

    public static Effect impactTriSpark(float lifetime, float radius) {
        return new Effect(lifetime, e -> {
            rand.setSeed(e.id);
            Draw.color(e.color, Color.white, e.fin());
            randLenVectors(e.id, (int) (radius / 8), 3f + radius * e.fin(), 5f, (x, y) -> {
                float randN = rand.random(120f);
                Fill.poly(e.x + x, e.y + y, 3, e.fout() * (radius / 3f) * rand.random(0.8f, 1.2f), e.rotation + randN * e.fin());
            });
        });
    }

    public static Effect polyPulse(float lifetime, Color color, float stroke, float baseRadius, float growRadius) {
        return new Effect(lifetime, e -> {
            Draw.color(color == null ? e.color : color);
            Lines.stroke(e.fout() * stroke);
            Lines.poly(e.x, e.y, 6, baseRadius + e.finpow() * growRadius);
        });
    }

    public static Effect polyPulseDynamic(float lifetime, Color color, float stroke, float baseRadius) {
        return new Effect(lifetime, e -> {
            Draw.color(color == null ? e.color : color);
            Lines.stroke(e.fout() * stroke);
            Lines.poly(e.x, e.y, 6, baseRadius + e.finpow() * e.rotation);
        });
    }

    public static Effect shuttleTrail(boolean dark) {
        Effect effect = new Effect(70f, 800f, e -> {
            if (!(e.data instanceof Float)) return;
            float len = e.data();

            color(e.color, Color.white, e.fout() * 0.3f);
            stroke(e.fout() * 2.2f);

            randLenVectors(e.id, (int) Mathf.clamp(len / 12, 10, 40), e.finpow() * len, e.rotation, 360f, (x, y) -> {
                float ang = Mathf.angle(x, y);
                lineAngle(e.x + x, e.y + y, ang, e.fout() * len * 0.15f + len * 0.025f);
            });

            float fout = e.fout(Interp.exp10Out);
            for (int i : Mathf.signs) {
                DrawFunc.tri(e.x, e.y, len / 17f * fout * (Mathf.absin(0.8f, 0.07f) + 1), len * 3f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), e.rotation + 90 + i * 90);
            }

            if (!dark) return;

            float len1 = len * 0.66f;
            z(FxPresets.EFFECT_MASK);
            color(Color.black);
            for (int i : Mathf.signs) {
                DrawFunc.tri(e.x, e.y, len1 / 17f * fout * (Mathf.absin(0.8f, 0.07f) + 1), len1 * 3f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), e.rotation + 90 + i * 90);
            }

            z(FxPresets.EFFECT_BOTTOM);
            for (int i : Mathf.signs) {
                DrawFunc.tri(e.x, e.y, len1 / 17f * fout * (Mathf.absin(0.8f, 0.07f) + 1), len1 * 3f * Interp.swingOut.apply(Mathf.curve(e.fin(), 0, 0.7f)) * (Mathf.absin(0.8f, 0.12f) + 1) * e.fout(0.2f), e.rotation + 90 + i * 90);
            }
        });
        return dark ? effect.layer(Layer.effect - 1f) : effect;
    }

    public static Effect splashDust(float size, float light, boolean whiteBlend) {
        return splashDust(null, size, light, whiteBlend);
    }

    public static Effect splashDust(Color fixedColor, float size, float light, boolean whiteBlend) {
        return new Effect(26f, e -> {
            if (fixedColor != null) Draw.color(fixedColor);
            else if (whiteBlend) color(Color.white, e.color, e.fin() + 0.15f);
            else color(e.color);
            randLenVectors(e.id, 4, 3 + 23 * e.fin(), (x, y) -> {
                Fill.circle(e.x + x, e.y + y, e.fout() * size);
                Drawf.light(e.x + x, e.y + y, e.fout() * light, fixedColor == null ? e.color : fixedColor, 0.7f);
            });
        });
    }

    public static Effect squareSparkDynamic(float lifetime, int num, float range, float size, float light, boolean whiteBlend) {
        return new Effect(lifetime, e -> {
            if (whiteBlend) Draw.color(e.color, Color.white, e.fout() * 0.6f);
            else Draw.color(e.color);
            randLenVectors(e.id, num, range * e.finpow(), (x, y) -> {
                Fill.square(e.x + x, e.y + y, size * e.fout(), 45);
                Drawf.light(e.x + x, e.y + y, e.fout() * light, e.color, 0.7f);
            });
        });
    }

    public static Effect trailDust(float lifetime, boolean toGray, boolean fromWhite) {
        return new Effect(lifetime, e -> {
            if (toGray) Draw.color(e.color, Color.gray, e.fin());
            else if (fromWhite) Draw.color(e.color, Color.white, e.fout() * 0.35f);
            else Draw.color(e.color);
            randLenVectors(e.id, 2, tilesize * e.fin(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.rotation * e.fout()));
        });
    }

    public static Effect triSparkFixed(Color color) {
        return new Effect(26, e -> {
            rand.setSeed(e.id);
            Draw.color(color, Color.white, e.fin());
            randLenVectors(e.id, 3, 3f + 24f * e.fin(), 5f, (x, y) -> {
                float randN = rand.random(120f);
                Fill.poly(e.x + x, e.y + y, 3, e.fout() * 8f * rand.random(0.8f, 1.2f), e.rotation + randN * e.fin());
            });
        });
    }

    public static Effect triSparkSmall() {
        return new Effect(30, e -> {
            rand.setSeed(e.id);
            Draw.color(e.color, Color.white, e.fin());
            randLenVectors(e.id, 2, 1f + 8f * e.fin(), 4f, (x, y) -> {
                float randN = rand.random(120f);
                Fill.poly(e.x + x, e.y + y, 3, e.fout() * 4f * rand.random(0.8f, 1.2f), e.rotation + randN * e.fin());
            });
        });
    }

    public static Effect hit_darkEnergy_endOfEra(Color color) {
        return hit_darkEnergyImpact(color);
    }

    public static Effect hit_darkEnergy_unitBullet() {
        return hit_darkEnergyImpact(null);
    }

    private static Effect hit_darkEnergyImpact(Color fixedColor) {
        return new Effect(65f, b -> {
            Draw.color(fixedColor == null ? b.color : fixedColor);

            Fill.circle(b.x, b.y, 6f * b.fout(Interp.pow3Out));

            Angles.randLenVectors(b.id, 6, 35 * b.fin() + 5, (x, y) -> Fill.circle(b.x + x, b.y + y, 4 * b.fout(Interp.pow2Out)));
        });
    }

    public static Effect hitLaser_assaulter(Color color) {
        return get("laserHit", color, new Effect(20, e -> {
            color(color, Color.white, e.fout() * 0.7f);
            randLenVectors(e.id, 9, 18 * e.fin(), e.rotation, 40f, (x, y) -> {
                lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 8 + 2);
                Drawf.light(e.x + x, e.y + y, e.fout(0.25f) * 12f, color, 0.7f);
            });
        }));
    }

    public static Effect hitSpark(Color color, float lifetime, int num, float range, float stroke, float length) {
        return new Effect(lifetime, e -> {
            color(color, Color.white, e.fout() * 0.3f);
            stroke(e.fout() * stroke);

            randLenVectors(e.id, num, e.finpow() * range, e.rotation, 360f, (x, y) -> {
                float ang = Mathf.angle(x, y);
                lineAngle(e.x + x, e.y + y, ang, e.fout() * length * 0.85f + length * 0.15f);
            });
        });
    }

    public static Effect lightningHitLarge(Color color) {
        return get("lightningHitLarge", color, lightningHitLargeInternal(color));
    }

    public static Effect lightningHitLargeDynamic() {
        return lightningHitLargeInternal(null);
    }

    private static Effect lightningHitLargeInternal(Color fixedColor) {
        return new Effect(50f, 180f, e -> {
            Color color = fixedColor == null ? e.color : fixedColor;
            color(color);
            Drawf.light(e.x, e.y, e.fout() * 90f, color, 0.7f);
            e.scaled(25f, t -> {
                stroke(3f * t.fout());
                circle(e.x, e.y, 3f + t.fin(Interp.pow3Out) * 80f);
            });
            Fill.circle(e.x, e.y, e.fout() * 8f);
            randLenVectors(e.id + 1, 4, 1f + 60f * e.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 5f));

            color(Color.gray);
            Angles.randLenVectors(e.id, 8, 2f + 30f * e.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 4f + 0.5f));
        });
    }

    public static Effect lightningHitSmall(Color color) {
        return get("lightningHitSmall", color, new Effect(20, e -> {
            color(color, Color.white, e.fout() * 0.7f);
            randLenVectors(e.id, 5, 18 * e.fin(), (x, y) -> {
                lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 6 + 2);
                Drawf.light(e.x + x, e.y + y, e.fin() * 12 * e.fout(0.25f), color, 0.7f);
            });
        }));
    }

    public static Effect blast(Color color, float range) {
        float lifetime = Mathf.clamp(range * 1.5f, 90f, 600f);
        return new Effect(lifetime, range * 2.5f, e -> {
            color(color);
            Drawf.light(e.x, e.y, e.fout() * range, color, 0.7f);

            e.scaled(lifetime / 3, t -> {
                stroke(3f * t.fout());
                circle(e.x, e.y, 8f + t.fin(Interp.circleOut) * range * 1.35f);
            });

            e.scaled(lifetime / 2, t -> {
                Fill.circle(t.x, t.y, t.fout() * 8f);
                if (NHSetting.enableDetails())
                    Angles.randLenVectors(t.id + 1, (int) (range / 13), 2 + range * 0.75f * t.finpow(), (x, y) -> {
                        Fill.circle(t.x + x, t.y + y, t.fout(Interp.pow2Out) * Mathf.clamp(range / 15f, 3f, 14f));
                        Drawf.light(t.x + x, t.y + y, t.fout(Interp.pow2Out) * Mathf.clamp(range / 15f, 3f, 14f), color, 0.5f);
                    });
            });

            if (!NHSetting.enableDetails()) return;
            Draw.z(Layer.bullet - 0.001f);
            color(Color.gray);
            alpha(0.85f);
            float intensity = Mathf.clamp(range / 10f, 5f, 25f);
            for (int i = 0; i < 4; i++) {
                rand.setSeed(((long) e.id << 1) + i);
                float lenScl = rand.random(0.4f, 1f);
                int fi = i;
                e.scaled(e.lifetime * lenScl, eIn -> {
                    randLenVectors(eIn.id + fi - 1, eIn.fin(Interp.pow10Out), (int) (intensity / 2.5f), 8f * intensity, (x, y, in, out) -> {
                        float fout = eIn.fout(Interp.pow5Out) * rand.random(0.5f, 1f);
                        Fill.circle(eIn.x + x, eIn.y + y, fout * ((2f + intensity) * 1.8f));
                    });
                });
            }
        });
    }

    public static Effect circleSplash(Color color, float lifetime, int num, float range, float size) {
        return new Effect(lifetime, e -> {
            Draw.color(color);
            rand.setSeed(e.id);
            randLenVectors(e.id, num, range * e.finpow(), (x, y) -> {
                float s = e.fout(Interp.pow3In) * (size + rand.range(size / 3f));
                Fill.circle(e.x + x, e.y + y, s);
                Drawf.light(e.x + x, e.y + y, s * 2.25f, color, 0.7f);
            });
        });
    }

    public static Effect craftSquareLine_phaseRectificatior(Color color, float lifetime, int num, float range, float size) {
        return new Effect(lifetime, e -> {
            Draw.color(color);
            rand.setSeed(e.id);
            randLenVectors(e.id, num, range * e.finpow(), (x, y) -> {
                float s1 = e.fslope() * (size + rand.range(size / 3f));
                float s2 = e.fout(Interp.pow3In) * (size + rand.range(size / 3f));
                Lines.stroke(s2 * 0.75f);
                Lines.square(e.x + x, e.y + y, s1, 45);
                Drawf.light(e.x + x, e.y + y, s1 * 2.25f, color, 0.7f);
            });
        });
    }

    public static Effect crossBlast(Color color) {
        return get("crossBlast", color, crossBlast(color, 72));
    }

    public static Effect crossBlast(Color color, float size) {
        return crossBlast(color, size, 0);
    }

    public static Effect crossBlast(Color color, float size, float rotate) {
        return crossBlast(color, size, rotate, 0f);
    }

    public static Effect crossBlast(Color color, float size, float rotate, float extraLifetime) {
        float lifetime = Mathf.clamp(size / 3f, 35f, 240f) + extraLifetime;
        return new Effect(lifetime, size * 2, e -> {
            color(color, Color.white, e.fout() * 0.55f);
            Drawf.light(e.x, e.y, e.fout() * size, color, 0.7f);

            e.scaled(10f, i -> {
                stroke(1.35f * i.fout());
                circle(e.x, e.y, size * 0.7f * i.finpow());
            });

            rand.setSeed(e.id);
            float sizeDiv = size / 1.5f;
            float randL = rand.random(sizeDiv);

            for (int i = 0; i < 4; i++) {
                DrawFunc.tri(e.x, e.y, size / 20 * (e.fout() * 3f + 1) / 4 * (e.fout(Interp.pow3In) + 0.5f) / 1.5f, (sizeDiv + randL) * Mathf.curve(e.fin(), 0, 0.05f) * e.fout(Interp.pow3), i * 90 + rotate);
            }
        });
    }

    public static Effect hyperBlast(Color color) {
        return get("hyperBlast", color, new Effect(30f, e -> {
            color(color, Color.white, e.fout() * 0.75f);
            Drawf.light(e.x, e.y, e.fout() * 55f, color, 0.7f);
            stroke(1.3f * e.fslope());
            circle(e.x, e.y, 45f * e.fin());
            randLenVectors(e.id + 1, 5, 8f + 50 * e.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.fout() * 7f));
        }));
    }

    public static Effect instBomb(Color color) {
        return get("instBomb", color, instBombSize(color, 4, 80f));
    }

    public static Effect instBombSize(Color color, int num, float size) {
        return new Effect(22f, size * 1.5f, e -> {
            Draw.color(color);
            Lines.stroke(e.fout() * 4f);
            Lines.circle(e.x, e.y, 4f + e.finpow() * size / 4f);
            Drawf.light(e.x, e.y, e.fout() * size, color, 0.7f);

            int i;
            for (i = 0; i < num; ++i) {
                DrawFunc.tri(e.x, e.y, size / 12f, size * e.fout(), (float) (i * 90 + 45));
            }

            Draw.color();

            for (i = 0; i < num; ++i) {
                DrawFunc.tri(e.x, e.y, size / 26f, size / 2.5f * e.fout(), (float) (i * 90 + 45));
            }
        });
    }

    public static Effect instHit(Color color) {
        return get("instHit", color, instHit(color, 5, 50));
    }

    public static Effect instHit(Color color, int num, float size) {
        return new Effect(20f, size * 1.5f, e -> {
            rand.setSeed(e.id);

            for (int i = 0; i < 2; ++i) {
                Draw.color(i == 0 ? color : color.cpy().lerp(Color.white, 0.25f));
                float m = i == 0 ? 1f : 0.5f;

                for (int j = 0; j < num; ++j) {
                    float rot = e.rotation + rand.range(size);
                    float w = 15f * e.fout() * m;
                    DrawFunc.tri(e.x, e.y, w, (size + rand.range(size * 0.6f)) * m, rot);
                    DrawFunc.tri(e.x, e.y, w, size * 0.3f * m, rot + 180f);
                }
            }

            e.scaled(12f, c -> {
                Draw.color(color.cpy().lerp(Color.white, 0.25f));
                Lines.stroke(c.fout() * 2f + 0.2f);
                Lines.circle(e.x, e.y, c.fin() * size * 1.1f);
            });

            if (NHSetting.enableDetails()) e.scaled(18f, c -> {
                Draw.color(color);
                Angles.randLenVectors(e.id, 25, 8f + e.fin() * size * 1.25f, e.rotation, 60f, (x, y) -> {
                    Fill.square(e.x + x, e.y + y, c.fout() * 3f, 45f);
                });
            });

            Drawf.light(e.x, e.y, e.fout() * size, color, 0.7f);
        });
    }

    public static Effect instShoot(Color color, Color colorInner) {
        return new Effect(24f, e -> {
            e.scaled(10f, b -> {
                Draw.color(Color.white, color, b.fin());
                Lines.stroke(b.fout() * 3f + 0.2f);
                Lines.circle(b.x, b.y, b.fin() * 50f);
            });
            Draw.color(color);

            for (int i : Mathf.signs) {
                DrawFunc.tri(e.x, e.y, 8f * e.fout(), 85f, e.rotation + 90f * i);
                DrawFunc.tri(e.x, e.y, 8f * e.fout(), 50f, 90 + 90f * i);
            }

            if (!NHSetting.enableDetails()) return;

            Draw.color(colorInner);

            for (int i : Mathf.signs) {
                DrawFunc.tri(e.x, e.y, 5f * e.fout(), 48f, e.rotation + 90f * i);
                DrawFunc.tri(e.x, e.y, 5f * e.fout(), 29f, 90 + 90f * i);
            }
        });
    }

    public static Effect polyCloud(Color color, float lifetime, float size, float range, int num) {
        return new Effect(lifetime, e -> {
            randLenVectors(e.id, num, range * e.finpow(), (x, y) -> {
                Draw.color(color, Pal.gray, e.fin() * 0.65f);
                Fill.poly(e.x + x, e.y + y, 6, size * e.fout(), e.rotation);
                Drawf.light(e.x + x, e.y + y, size * e.fout() * 2.5f, color, e.fout() * 0.65f);
                Draw.color(Color.white, Pal.gray, e.fin() * 0.65f);
                Fill.poly(e.x + x, e.y + y, 6, size * e.fout() / 2, e.rotation);
            });
        }).layer(Layer.bullet);
    }

    public static Effect raidCrossBlast(float lifetime, float size, float rotate) {
        return new Effect(lifetime, size * 2, e -> {
            color(e.color, Color.white, e.fout() * 0.55f);
            Drawf.light(e.x, e.y, e.fout() * size, e.color, 0.7f);

            rand.setSeed(e.id);
            float sizeDiv = size / 1.5f;
            float randL = rand.random(sizeDiv);

            for (int i = 0; i < 4; i++) {
                DrawFunc.tri(e.x, e.y, size / 20 * (e.fout() * 3f + 1) / 4 * (e.fout(Interp.pow3In) + 0.5f) / 1.5f, (sizeDiv + randL) * Mathf.curve(e.fin(), 0, 0.05f) * e.fout(Interp.pow3), i * 90 + rotate);
            }
        });
    }

    public static Effect sharpBlast(Color colorExternal, Color colorInternal, float lifetime, float range) {
        return new Effect(lifetime, range * 2, e -> {
            Angles.randLenVectors(e.id, (int) Mathf.clamp(range / 8, 4, 18), range / 8, range * (1 + e.fout(Interp.pow2OutInverse)) / 2f, (x, y) -> {
                float angle = Mathf.angle(x, y);
                float width = e.foutpowdown() * rand.random(range / 6, range / 3) / 2 * e.fout();

                rand.setSeed(e.id);
                float length = rand.random(range / 2, range * 1.1f) * e.fout();

                Draw.color(colorExternal);
                DrawFunc.tri(e.x + x, e.y + y, width, range / 3 * e.fout(Interp.pow2In), angle - 180);
                DrawFunc.tri(e.x + x, e.y + y, width, length, angle);

                if (!NHSetting.enableDetails()) return;

                Draw.color(colorInternal);

                width *= e.fout();

                DrawFunc.tri(e.x + x, e.y + y, width / 2, range / 3 * e.fout(Interp.pow2In) * 0.9f * e.fout(), angle - 180);
                DrawFunc.tri(e.x + x, e.y + y, width / 2, length / 1.5f * e.fout(), angle);
            });
        });
    }

    public static Effect shieldBlast_shieldGenerator(Color colorExternal, Color colorInternal, float rotation, float ranAngle, float lifetime, float range) {
        return new Effect(lifetime, range * 2, e -> {
            Angles.randLenVectors(e.id, (int) Mathf.clamp(range / 8, 2, 6), (1 + e.fout(Interp.pow2OutInverse)) / 2f, rotation, ranAngle, (x, y) -> {
                float angle = Mathf.angle(x, y);
                float width = e.foutpowdown() * rand.random(range / 6, range / 3) / 2 * e.fout();

                rand.setSeed(e.id);
                float length = rand.random(range / 2, range * 1.1f) * e.fout();

                Draw.color(colorExternal);
                DrawFunc.tri(e.x + x, e.y + y, width, length, angle);
                if (!NHSetting.enableDetails()) return;
                Draw.color(colorInternal);
                width *= e.fout();
                DrawFunc.tri(e.x + x, e.y + y, width / 2, length / 1.5f * e.fout(), angle);
            });
        });
    }

    public static Effect spreadOutSpark(float lifetime, float radius, int sparks, int sparkSpikes, float sparkLifetime, float sparkSize, float sparkLength, Interp spreadOutInterp) {
        return new Effect(lifetime, radius * 2f, e -> {
            rand.setSeed(e.id);
            float finT = e.lifetime * e.fin(spreadOutInterp);

            for (int s = 0; s < sparks; s++) {
                float sBegin = rand.random(e.lifetime - sparkLifetime);
                float
                        fin = (finT - sBegin) / sparkLifetime;

                if (fin < 0 || fin > 1) continue;

                float
                        fout = 1 - fin,
                        fslope = (0.5f - Math.abs(fin - 0.5f)) * 2f;

                rand2.setSeed(e.id + s);
                v.setToRandomDirection(rand2).scl(radius * sBegin / (e.lifetime - sparkLifetime));

                Tmp.c1.set(e.color).lerp(Color.white, fout * 0.7f);
                Draw.color(Tmp.c1);
                Lines.stroke(1.2f * Mathf.curve(fout, 0, 0.22f));
                randLenVectors(e.id + s + 1, sparkSpikes, sparkSize * fin, (x, y) -> {
                    lineAngle(e.x + x + v.x, e.y + y + v.y, Mathf.angle(x, y), fslope * sparkLength + 2);
                    Drawf.light(e.x + x + v.x, e.y + y + v.y, fin * sparkLength * fslope * 1.3f, Tmp.c1, 0.7f);
                });
            }
        });
    }

    public static Effect square(Color color, float lifetime, int num, float range, float size) {
        return new Effect(lifetime, e -> {
            Draw.color(color);
            rand.setSeed(e.id);
            randLenVectors(e.id, num, range * e.finpow(), (x, y) -> {
                float s = e.fout(Interp.pow3In) * (size + rand.range(size / 3f));
                Fill.square(e.x + x, e.y + y, s, 45);
                Drawf.light(e.x + x, e.y + y, s * 2.25f, color, 0.7f);
            });
        });
    }

    public static Effect subEffect(float lifetime, float radius, int num, float childLifetime, Interp spreadOutInterp, EffectParam drawer) {
        return new Effect(lifetime, radius * 2f, e -> {
            rand.setSeed(e.id);
            float finT = e.lifetime * e.fin(spreadOutInterp);

            for (int s = 0; s < num; s++) {
                float sBegin = rand.random(e.lifetime - childLifetime);
                float
                        fin = (finT - sBegin) / childLifetime;

                if (fin < 0 || fin > 1) continue;

                float
                        fout = 1 - fin;

                rand2.setSeed(e.id + s);
                float theta = rand2.random(0f, Mathf.PI2);
                v.set(Mathf.cos(theta), Mathf.sin(theta)).scl(radius * sBegin / (e.lifetime - childLifetime));

                Tmp.c1.set(e.color).lerp(Color.white, fout * 0.7f);
                Draw.color(Tmp.c1);
                drawer.draw(e.id + s + 9999, e.x + v.x, e.y + v.y, Mathf.radiansToDegrees * theta, fin);
            }
        });
    }

    public static Effect chargeBeginEffect(Color color, float size, float lifetime) {
        return new Effect(lifetime, e -> {
            Draw.color(color);
            Drawf.light(e.x, e.y, e.fin() * size, color, 0.7f);
            Fill.circle(e.x, e.y, size * e.fin());
        });
    }

    public static Effect chargeEffectSmall(Color color, float lifetime) {
        return new Effect(lifetime, 100f, e -> {
            Draw.color(color);
            Drawf.light(e.x, e.y, e.fin() * 55f, color, 0.7f);
            randLenVectors(e.id, 7, 3 + 50 * e.fout(), (x, y) -> Fill.circle(e.x + x, e.y + y, e.finpow() * 3f));
            Lines.stroke(e.fin() * 1.75f);
            Lines.circle(e.x, e.y, e.fout() * 40f);
            randLenVectors(e.id + 1, 16, 3 + 70 * e.fout(), (x, y) -> lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * 7 + 3));
        });
    }

    public static Effect genericCharge(Color color, float size, float range, float lifetime) {
        return new Effect(lifetime, e -> {
            color(color);
            Lines.stroke(size / 7f * e.fin());

            randLenVectors(e.id, 15, 3f + 60f * e.fout(), e.rotation, range, (x, y) -> {
                lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fslope() * size + size / 4f);
                Drawf.light(e.x + x, e.y + y, e.fout(0.25f) * size, color, 0.7f);
            });

            Fill.circle(e.x, e.y, size * 0.48f * Interp.pow3Out.apply(e.fin()));
        });
    }

    public static Effect genericChargeBegin(Color color, float size, float lifetime) {
        return new Effect(lifetime, e -> {
            color(color);
            Fill.circle(e.x, e.y, e.fin() * size);
            Drawf.light(e.x, e.y, e.fin() * size, color, 0.7f);

            color();
            Fill.circle(e.x, e.y, e.fin() * size / 2f);
        });
    }

    public static Effect laserEffect(float num) {
        return new Effect(26f, e -> {
            Draw.color(Color.white);
            float length = !(e.data instanceof Float) ? 70f : (Float) e.data;
            Angles.randLenVectors(e.id, (int) (length / num), length, e.rotation, 0f, (x, y) -> {
                Lines.lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fout() * 9f);
                Drawf.light(e.x + x, e.y + y, e.fout(0.25f) * 12f, Color.white, 0.7f);
            });
        });
    }

    public static Effect railShoot(Color color, float length, float width, float lifetime, float spacing) {
        return new Effect(lifetime, length * 2f, e -> {
            TextureRegion arrowRegion = NHContent.arrowRegion;

            Draw.color(color);

            float railF = Mathf.curve(e.fin(Interp.pow2Out), 0f, 0.25f) * Mathf.curve(e.fout(Interp.pow4Out), 0f, 0.3f) * e.fin();

            for (int i = 0; i <= length / spacing; i++) {
                Tmp.v1.trns(e.rotation, i * spacing);
                float f = Interp.pow3Out.apply(Mathf.clamp((e.fin() * length - i * spacing) / spacing)) * (0.6f + railF * 0.4f);
                Draw.rect(arrowRegion, e.x + Tmp.v1.x, e.y + Tmp.v1.y, arrowRegion.width * Draw.scl * f, arrowRegion.height * Draw.scl * f, e.rotation - 90);
            }

            Tmp.v1.trns(e.rotation, 0f, (2 - railF) * tilesize * 1.4f);

            Lines.stroke(railF * 2f);
            for (int i : Mathf.signs) {
                Lines.lineAngle(e.x + Tmp.v1.x * i, e.y + Tmp.v1.y * i, e.rotation, length * (0.75f + railF / 4f) * Mathf.curve(e.fout(Interp.pow5Out), 0f, 0.1f));
            }
        }).followParent(true);
    }

    public static Effect shootCirclePractice(float scale) {
        return shootCirclePractice(scale, shootDerived(scale), shootDerived(scale));
    }

    public static Effect shootCirclePractice(float scale, float strength) {
        return shootCirclePractice(scale, strength, shootDerived(scale));
    }

    public static Effect shootCirclePractice(float scale, float strength, float density) {
        float s = Math.max(0.1f, scale);
        float p = Math.max(0f, strength);
        float d = Math.max(0f, density);
        int count = Mathf.clamp(Math.round( s * d), 1, 64);
        float range = 6f * s * p;
        float particleSize = 1.5f * s * p;
        float lifetime = 15f * Mathf.sqrt(s);

        return new Effect(lifetime, e -> {
            color(e.color, Color.white, e.fout() * 0.75f);
            rand.setSeed(e.id);
            randLenVectors(e.id, count, 3f + range * e.fin(), e.rotation, 25f, (x, y) -> {
                Fill.circle(e.x + x, e.y + y, e.fout() * rand.random(particleSize * 0.5f, particleSize * 1.1f));
                Drawf.light(e.x + x, e.y + y, e.fout() * particleSize * 3f, e.color, 0.7f);
            });
        });
    }

    public static Effect shootCircle(float size) {
        return new Effect(45f, e -> {
            color(e.color, Color.white, e.fout() * 0.75f);
            rand.setSeed(e.id);
            randLenVectors(e.id, (int) (size / 7f), 3 + size * 1.5f * e.fin(), e.rotation, 25, (x, y) -> {
                Fill.circle(e.x + x, e.y + y, e.fout() * rand.random(1.5f, 3.2f) * size / 30f);
                Drawf.light(e.x + x, e.y + y, e.fout() * 4.5f, e.color, 0.7f);
            });
        });
    }

    public static Effect shootCircleSmall(Color color) {
        return get("shootCircleSmall", color, new Effect(30, e -> {
            color(color, Color.white, e.fout() * 0.75f);
            rand.setSeed(e.id);
            randLenVectors(e.id, 3, 3 + 23 * e.fin(), e.rotation, 22, (x, y) -> {
                Fill.circle(e.x + x, e.y + y, e.fout() * rand.random(1.5f, 3.2f));
                Drawf.light(e.x + x, e.y + y, e.fout() * 4.5f, color, 0.7f);
            });
        }));
    }

    public static Effect shootSmoke(float scale) {
        return shootSmoke(scale, shootDerived(scale), shootDerived(scale));
    }

    public static Effect shootSmoke(float scale, float strength) {
        return shootSmoke(scale, strength, shootDerived(scale));
    }

    public static Effect shootSmoke(float scale, float strength, float density) {
        float s = Math.max(0.1f, scale);
        float p = Math.max(0f, strength);
        float d = Math.max(0f, density);
        int count = Mathf.clamp(Math.round(s * d), 1, 64);
        float range = 6f * s * p;
        float particleSize = 1.5f * s * p;
        float lifetime = 20f * Mathf.sqrt(s);

        return new Effect(lifetime, e -> {
            color(Pal.lighterOrange, Color.lightGray, Color.gray, e.fin());
            randLenVectors(e.id, count, e.finpow() * range, e.rotation, 20f, (x, y) -> {
                Fill.circle(e.x + x, e.y + y, e.fout() * particleSize);
            });
        });
    }

    private static float shootDerived(float scale) {
        return Mathf.sqrt(Math.max(0.1f, scale));
    }

    public static Effect shootLine(float size, float angleRange) {
        int num = Mathf.clamp((int) size / 6, 6, 20);
        float thick = Mathf.clamp(0.75f, 2f, size / 22f);

        return new Effect(37f, e -> {
            color(e.color, Color.white, e.fout() * 0.7f);
            rand.setSeed(e.id);
            DrawFunc.randLenVectors(e.id, num, 4 + (size * 1.2f) * e.fin(), size * 0.15f * e.fin(), e.rotation, angleRange, (x, y) -> {
                Lines.stroke(thick * e.fout(0.32f));
                lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), (e.fslope() + e.fin()) * 0.5f * (size * rand.random(0.15f, 0.5f) + rand.random(2f)) + rand.random(2f));
                Drawf.light(e.x + x, e.y + y, e.fslope() * (size * 0.5f + 14f) + 3, e.color, 0.7f);
            });
        });
    }

    public static Effect shootLine(float length, float stroke, int num, float angleRange) {
        return new Effect(30f, e -> {
            color(e.color, Color.white, e.fout() * 0.7f);
            rand.setSeed(e.id);
            DrawFunc.randLenVectors(e.id, num, 4 + (length * 1.2f) * e.fin(), length * 0.15f * e.fin(), e.rotation, angleRange, (x, y) -> {
                Lines.stroke(stroke * e.fout(0.32f));
                lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), (e.fslope() + e.fin()) * 0.5f * (length * rand.random(0.15f, 0.5f) + rand.random(2f)) + rand.random(2f));
                Drawf.light(e.x + x, e.y + y, e.fslope() * (length * 0.5f + 14f) + 3, e.color, 0.7f);
            });
        });
    }

    public static Effect shootLine(Color color, float length, float stroke, int num, float angleRange) {
        return new Effect(30f, e -> {
            color(color, Color.white, e.fout() * 0.7f);
            rand.setSeed(e.id);
            DrawFunc.randLenVectors(e.id, num, 4 + (length * 1.2f) * e.fin(), length * 0.15f * e.fin(), e.rotation, angleRange, (x, y) -> {
                Lines.stroke(stroke * e.fout(0.32f));
                lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), (e.fslope() + e.fin()) * 0.5f * (length * rand.random(0.15f, 0.5f) + rand.random(2f)) + rand.random(2f));
                Drawf.light(e.x + x, e.y + y, e.fslope() * (length * 0.5f + 14f) + 3, e.color, 0.7f);
            });
        });
    }

    public static Effect shootLine(Color color, float length, float stroke, int num, float angleRange, float lifetime) {
        return new Effect(lifetime, e -> {
            color(color, Color.white, e.fout() * 0.7f);
            rand.setSeed(e.id);
            DrawFunc.randLenVectors(e.id, num, 4 + (length * 1.2f) * e.fin(), length * 0.15f * e.fin(), e.rotation, angleRange, (x, y) -> {
                Lines.stroke(stroke * e.fout(0.32f));
                lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), (e.fslope() + e.fin()) * 0.5f * (length * rand.random(0.15f, 0.5f) + rand.random(2f)) + rand.random(2f));
                Drawf.light(e.x + x, e.y + y, e.fslope() * (length * 0.5f + 14f) + 3, e.color, 0.7f);
            });
        });
    }

    public static Effect shootLineSmall(Color color) {
        return get("shootLineSmall", color, new Effect(37f, e -> {
            color(color, Color.white, e.fout() * 0.7f);
            randLenVectors(e.id, 4, 8 + 32 * e.fin(), e.rotation, 22f, (x, y) -> {
                Lines.stroke(1.25f * e.fout(0.2f));
                lineAngle(e.x + x, e.y + y, Mathf.angle(x, y), e.fout() * 6f + 3);
                Drawf.light(e.x + x, e.y + y, e.fout() * 13f + 3, color, 0.7f);
            });
        }));
    }

    public static Effect shootSquare_ancientPrismShoot(float lifetime, int num, float size, float angle, float range, float angleRange) {
        return new Effect(lifetime, e -> {
            color(e.color, Color.white, e.fout() * 0.7f);
            rand.setSeed(e.id);
            DrawFunc.randLenVectors(e.id, num, size + range * e.fin(), size * 0.15f * e.fin(), e.rotation, angleRange, (x, y) -> {
                float size0 = (e.fslope() + e.fout()) * 0.5f * (size * rand.random(0.25f, 1f));
                Fill.square(e.x + x, e.y + y, size0, angle);
                Drawf.light(e.x + x, e.y + y, size0 * 1.25f, e.color, 0.7f);
            });
        });
    }

    public static Effect squareRand(Color color, float sizeMin, float sizeMax) {
        return new Effect(20f, sizeMax * 2f, e -> {
            Draw.color(Color.white, color, e.fin() + 0.15f);
            if (e.id % 2 == 0) {
                Lines.stroke(1.5f * e.fout(Interp.pow3Out));
                Lines.square(e.x, e.y, Mathf.randomSeed(e.id, sizeMin, sizeMax) * e.fin(Interp.pow2Out) + 3, 45);
            } else {
                Fill.square(e.x, e.y, Mathf.randomSeed(e.id, sizeMin * 0.5f, sizeMin * 0.8f) * e.fout(Interp.pow2Out), 45);
            }
        });
    }

    public static Effect instTrail(Color color, float angle, boolean random) {
        return new Effect(30f, e -> {
            for (int j : angle == 0 ? oneArr : Mathf.signs) {
                for (int i = 0; i < 2; ++i) {
                    Draw.color(i == 0 ? color : color.cpy().lerp(Color.white, 0.15f));
                    float m = i == 0 ? 1f : 0.5f;
                    float rot = e.rotation + 180f;
                    float w = 10f * e.fout() * m;
                    DrawFunc.tri(e.x, e.y, w, 30f + (random ? Mathf.randomSeedRange(e.id, 15f) : 8) * m, rot + j * angle);
                    if (angle == 0) DrawFunc.tri(e.x, e.y, w, 10f * m, rot + 180f + j * angle);
                    else Fill.circle(e.x, e.y, w / 2f);
                }
            }
        });
    }

    public static Effect lineCircleOut(Color color, float lifetime, float size, float stroke) {
        return new Effect(lifetime, e -> {
            color(color);
            stroke(e.fout() * stroke);
            Lines.circle(e.x, e.y, e.fin(Interp.pow3Out) * size);
        });
    }

    public static Effect lineSquareOut(Color color, float lifetime, float size, float stroke, float rotation) {
        return new Effect(50, e -> {
            color(color);
            stroke(e.fout() * stroke);
            Lines.square(e.x, e.y, e.fin(Interp.pow3Out) * size, rotation);
        });
    }

    public static Effect polyTrail(float size, float lifetime) {
        return new Effect(lifetime, size * 2, e -> {
            Color from = energyColor(e.color);
            Color to = energyFront(e.color);
            color(from, to, e.fin());
            Fill.poly(e.x, e.y, 6, size * e.fout(), e.rotation);
            Drawf.light(e.x, e.y, e.fout() * size, from, 0.7f);
        });
    }

    public static Effect polyTrail(Color fromColor, Color toColor, float size, float lifetime) {
        return new Effect(lifetime, size * 2, e -> {
            color(fromColor, toColor, e.fin());
            Fill.poly(e.x, e.y, 6, size * e.fout(), e.rotation);
            Drawf.light(e.x, e.y, e.fout() * size, fromColor, 0.7f);
        });
    }

    public static Effect trailBrownian_raidExplosive(float lifetime) {
        return new Effect(lifetime, e -> {
            color(e.color);
            rand.setSeed(e.id);
            float fin = e.fin() / rand.random(0.5f, 1f), fout = 1f - fin, angle = rand.random(360f), len = rand.random(0.5f, 1f);
            if (fin <= 1f) {
                Tmp.v1.trns(angle, fin * 24f * len);

                alpha((0.5f - Math.abs(fin - 0.5f)) * 2f);
                Fill.circle(e.x + Tmp.v1.x, e.y + Tmp.v1.y, 0.5f + fout * 4f);
            }
        });
    }

    public static Effect trailLine_annihilation(float lifetime, float stroke, float length, float offset, float angel) {
        return new Effect(lifetime, e -> {
            color(Color.white, e.color, e.fin());
            stroke(stroke + e.fout() * stroke * 3f);
            rand.setSeed(e.id);

            for(int i = 0; i < 2; i++){
                float rot = e.rotation + rand.range(angel) + 180f;
                v.trns(rot, rand.random(e.fin() * offset));
                lineAngle(e.x + v.x, e.y + v.y, rot, e.fout() * rand.random(length / 4f, length) + 1.5f);
            }
        });
    }

    public static Effect trailLine_raidDefaultLight(float lifetime, float spread) {
        return new Effect(lifetime, e -> {
            color(e.color, Color.white, e.fin());
            stroke(0.6f + e.fout() * 1.7f);
            rand.setSeed(e.id);

            for (int i = 0; i < 2; i++) {
                float rot = e.rotation + rand.range(spread) + 180f;
                v.trns(rot, rand.random(e.fin() * 27f));
                lineAngle(e.x + v.x, e.y + v.y, rot, e.fout() * rand.random(15f, 27f) + 1.5f);
            }
        });
    }

    public static Effect trailSmoke_raidDefaultHeavy(float lifetime, float spread) {
        return new Effect(lifetime, e -> {
            color(e.color, Color.white, e.fin());
            rand.setSeed(e.id);

            for (int i = 0; i < 2; i++) {
                float rot = e.rotation + rand.range(spread) + 180f;
                v.trns(rot, rand.random(e.fin() * 27f));
                lineAngle(e.x + v.x, e.y + v.y, rot, e.fout() * rand.random(15f, 27f) + 1.5f);
            }

            randLenVectors(e.id, 2, 3f + rand.range(26f) * e.fin(), 5f, (x, y) -> {
                float randN = rand.random(120f);
                Fill.poly(e.x + x, e.y + y, 3, e.fout() * 6 * rand.random(1.2f, 1.8f), e.rotation + randN * e.fin());
            });

            Angles.randLenVectors(e.id, 6, 2f + 32f * e.finpow(), (x, y) -> Fill.circle(e.x + x / 2f, e.y + y / 2f, e.fout() * 2f));
            e.scaled(25f, i -> Angles.randLenVectors(e.id, 6, 2f + 32f * i.finpow(), (x, y) -> Fill.circle(e.x + x, e.y + y, i.fout() * 7f)));
        });
    }

    public static Effect trailSpark_raidDefaultMedium(float lifetime, float spread) {
        return new Effect(lifetime, e -> {
            color(e.color, Color.white, e.fin());
            stroke(0.6f + e.fout() * 1.7f);
            rand.setSeed(e.id);

            for (int i = 0; i < 2; i++) {
                float rot = e.rotation + rand.range(spread) + 180f;
                v.trns(rot, rand.random(e.fin() * 27f));
                lineAngle(e.x + v.x, e.y + v.y, rot, e.fout() * rand.random(15f, 27f) + 1.5f);
            }

            randLenVectors(e.id, 2, 3f + rand.range(26f) * e.fin(), 5f, (x, y) -> {
                float randN = rand.random(120f);
                Fill.poly(e.x + x, e.y + y, 3, e.fout() * 6 * rand.random(1.2f, 1.8f), e.rotation + randN * e.fin());
            });
        });
    }

    public static Effect trailTri_raidRail(float lifetime) {
        return new Effect(lifetime, e -> {
            for (int j : Mathf.signs) {
                for (int i = 0; i < 2; ++i) {
                    Draw.color(e.color);
                    float m = i == 0 ? 1f : 0.5f;
                    float rot = e.rotation + 180f;
                    float w = 8f * e.fout() * m;
                    DrawFunc.tri(e.x, e.y, w, 22f + Mathf.randomSeedRange(e.id, 8f) * m, rot + j * 60f);
                    Fill.circle(e.x, e.y, w / 2f);
                }
            }
        });
    }

    public static Effect circleOut(float lifetime, float radius, float thick) {
        return new Effect(lifetime, radius * 2f, e -> {
            Draw.color(e.color, Color.white, e.fout() * 0.7f);
            Lines.stroke(thick * e.fout());
            Lines.circle(e.x, e.y, radius * e.fin(Interp.pow3Out));
        });
    }

    public static Effect circleOut(Color color, float range) {
        return new Effect(Mathf.clamp(range / 2, 45f, 360f), range * 1.5f, e -> {
            rand.setSeed(e.id);

            Draw.color(Color.white, color, e.fin() + 0.6f);
            float circleRad = e.fin(Interp.circleOut) * range;
            Lines.stroke(Mathf.clamp(range / 24, 4, 20) * e.fout());
            Lines.circle(e.x, e.y, circleRad);
            if (NHSetting.enableDetails()) for (int i = 0; i < Mathf.clamp(range / 12, 9, 60); i++) {
                Tmp.v1.set(1, 0).setToRandomDirection(rand).scl(circleRad);
                DrawFunc.tri(e.x + Tmp.v1.x, e.y + Tmp.v1.y, rand.random(circleRad / 16, circleRad / 12) * e.fout(), rand.random(circleRad / 4, circleRad / 1.5f) * (1 + e.fin()) / 2, Tmp.v1.angle() - 180);
            }
        });
    }

    public static Effect energyCircleOut(float range) {
        return new Effect(Mathf.clamp(range / 2, 45f, 360f), range * 1.5f, e -> {
            rand.setSeed(e.id);
            Color base = energyColor(e.color);
            Draw.color(Color.white, base, e.fin() + 0.6f);
            float circleRad = e.fin(Interp.circleOut) * range;
            Lines.stroke(Mathf.clamp(range / 24, 4, 20) * e.fout());
            Lines.circle(e.x, e.y, circleRad);
            if (NHSetting.enableDetails()) for (int i = 0; i < Mathf.clamp(range / 12, 9, 60); i++) {
                Tmp.v1.set(1, 0).setToRandomDirection(rand).scl(circleRad);
                DrawFunc.tri(e.x + Tmp.v1.x, e.y + Tmp.v1.y, rand.random(circleRad / 16, circleRad / 12) * e.fout(), rand.random(circleRad / 4, circleRad / 1.5f) * (1 + e.fin()) / 2, Tmp.v1.angle() - 180);
            }
        });
    }

    public static Effect smoothColorCircle(Color out, float rad, float lifetime) {
        return smoothColorCircle(out, rad, lifetime, 1f);
    }

    public static Effect smoothColorCircle(Color out, float rad, float lifetime, float alpha) {
        return new Effect(lifetime, rad * 2, e -> {
            Draw.blend(Blending.additive);
            float radius = e.fin(Interp.pow3Out) * rad;
            Fill.light(e.x, e.y, circleVertices(radius), radius, Color.clear, Tmp.c1.set(out).a(e.fout(Interp.pow5Out) * alpha));
            Drawf.light(e.x, e.y, radius * 1.3f, out, 0.7f * e.fout(0.23f));
            Draw.blend();
        }).layer(Layer.effect + 0.15f);
    }

    public static Effect smoothOutlineColorCircle(Color out, float rad, float lifetime, float alpha) {
        return new Effect(lifetime, rad * 2, e -> {
            Draw.blend(Blending.additive);
            float radius = e.fin(Interp.pow3Out) * rad;
            Tmp.c1.set(out).a(e.fout(Interp.pow5Out) * alpha);
            Fill.light(e.x, e.y, circleVertices(radius), radius, Color.clear, Tmp.c1);
            Drawf.light(e.x, e.y, radius * 1.3f, out, 0.7f * e.fout(0.23f));
            Draw.blend();
            Draw.color(Tmp.c1);
            Lines.stroke(radius * 0.05f);
            Lines.circle(e.x, e.y, radius);
            Draw.color();
        }).layer(Layer.effect + 0.15f);
    }

    public static Effect blastWarning_pester(float lifetime) {
        return new Effect(lifetime, e -> {
            Draw.color(e.color, Color.white, e.fin());

            Lines.stroke(2 * e.fin());
            Lines.circle(e.x, e.y, e.rotation * Interp.pow4Out.apply(e.fout()));

            Lines.spikes(e.x, e.y, 1.82f * e.rotation * Interp.pow2Out.apply(e.fout()), e.fin() * e.rotation / 6f, 4, 45);
        }).followParent(true);
    }

    public static Effect craftSpark_processorCompactor(Color senior, Color junior) {
        return new Effect(30f, e -> {
            Rand rand = NHFunc.rand(e.id);
            Draw.color(senior, Color.white, e.fout() * 0.66f);
            Draw.alpha(0.55f * e.fout() + 0.5f);
            Angles.randLenVectors(e.id, 2, 4f + e.finpow() * 16f, (x, y) -> Fill.square(e.x + x, e.y + y, e.fout() * rand.random(2, 4)));

            Draw.color(junior, Color.white, e.fout() * 0.66f);
            Draw.alpha(0.55f * e.fout() + 0.5f);
            Angles.randLenVectors(e.id + 12, 4, 4f + e.finpow() * 16f, (x, y) -> Fill.square(e.x + x, e.y + y, e.fout() * rand.random(1, 3)));
        });
    }

    public static Effect healPulse_anvil(Color color, float stroke) {
        return new Effect(11, e -> {
            Draw.color(color);
            Lines.stroke(e.fout() * stroke);
            Lines.circle(e.x, e.y, 2f + e.finpow() * 7f);
        });
    }

    public static Effect healScan_healFieldAbility(float scanTime, Interp scanInterp) {
        return new Effect(scanTime, 2000, e -> {
            Rand rand = NHFunc.rand;
            rand.setSeed(e.id);
            Draw.color(e.color);

            float f = Interp.pow4Out.apply(Mathf.curve(e.fin(), 0, 0.3f));
            float stroke = Mathf.clamp(e.rotation / 80, 3, 8);

            Lines.stroke(2 * e.fout());
            Lines.circle(e.x, e.y, e.rotation * f / 8);

            Lines.stroke(stroke * e.fout() + 1 * e.fout(Interp.pow5In));
            Lines.circle(e.x, e.y, e.rotation * f);

            Lines.stroke(stroke * Mathf.curve(e.fin(), 0, 0.1f) * Mathf.curve(e.fout(), 0.05f, 0.15f));
            float angle = 360 * e.fin(scanInterp);
            Lines.lineAngle(e.x, e.y, angle, e.rotation * f - Lines.getStroke() / 2);
            Lines.stroke(stroke * Mathf.curve(e.fin(), 0, 0.1f) * e.fout(0.05f));

            Draw.z(Layer.bullet - 1);
            DrawFunc.fillCirclePercentFade(e.x, e.y, e.x, e.y, e.rotation * f, e.fin(scanInterp), 0, Mathf.curve(e.fout(), 0.2f, 0.25f) / 1.5f, 0.6f + 0.35f * Interp.pow2InInverse.apply(Mathf.curve(e.fin(), 0, 0.8f)), 1f);
            Draw.z(Layer.effect);

            Angles.randLenVectors(e.id, (int) (e.rotation / 40), e.rotation * 0.85f * f, angle, 0, (x, y) -> {
                Lines.lineAngle(e.x + x, e.y + y, angle, e.rotation * rand.random(0.05f, 0.15f) * e.fout(0.15f));
            });

            Draw.color(e.color);
            Lines.stroke(stroke * 1.25f * e.fout(0.2f));
            Fill.circle(e.x, e.y, Lines.getStroke());
            Draw.color(Color.white, e.color, e.fin());
            Fill.circle(e.x, e.y, Lines.getStroke() / 2);

            Drawf.light(e.x, e.y, e.rotation * f * 1.35f * e.fout(0.15f), e.color, 0.6f);
        });
    }

    public static Effect ignite_airRaider(float flamePercent, float radius, boolean plasma) {
        return new Effect(1f, e -> {
        }) {
            @Override
            public void create(float x, float y, float rotation, Color color, Object data) {
                if (flamePercent <= 1f) return;
                float chance = Mathf.clamp(flamePercent / 200f, 0.05f, 1f);
                if (plasma) {
                    if (data instanceof Bullet b) {
                        UltFire.createChance(x, y, radius, chance, b.team);
                    } else {
                        UltFire.create(x, y, radius);
                    }
                } else if (Mathf.chance(chance)) {
                    Tile tile = Vars.world.tileWorld(x, y);
                    if (tile != null) Fires.create(tile);
                    for (int i = 0; i < 4; i++) {
                        if (!Mathf.chance(chance * 0.45f)) continue;
                        Tile around = Vars.world.tileWorld(x + Mathf.range(radius * 0.35f), y + Mathf.range(radius * 0.35f));
                        if (around != null) Fires.create(around);
                    }
                }
            }
        };
    }

    public static Effect pointerMarkDown(Color color) {
        return new Effect(30, e -> {
            Draw.color(color);
            float drawSize = 24f * e.fout();
            Draw.rect(NHContent.pointerRegion, e.x, e.y - e.rotation * 24f * e.finpow(), drawSize, drawSize, -180);
        });
    }

    public static Effect statusCollapse_accumulateFlag(Unit unit) {
        return new Effect(60, e -> {
            Draw.color(NHColor.darkEnergyFront);
            Lines.stroke(Mathf.clamp(unit.hitSize / 40, 0.5f, 2.5f));

            float scl = e.fout(Interp.pow3Out);

            Lines.circle(unit.x, unit.y, unit.hitSize * 1.50f * scl);
            Lines.circle(unit.x, unit.y, unit.hitSize * 2f * scl);

            Lines.stroke(Mathf.clamp(unit.hitSize / 20, 1f, 5f));
            Lines.circle(unit.x, unit.y, unit.hitSize * 1.75f * scl);

            int step = (int) Mathf.clamp(unit.hitSize / 4, 8, 20);
            for (int i = 0; i < step; i++) {
                float rot = i * (360f / step);
                Tmp.v1.set(unit.hitSize * scl * 1.75f, 0).rotate(rot).add(unit);

                Drawf.tri(Tmp.v1.x, Tmp.v1.y, unit.hitSize * 0.1f, unit.hitSize * 0.50f * scl, rot);
                Drawf.tri(Tmp.v1.x, Tmp.v1.y, unit.hitSize * 0.1f, unit.hitSize * 0.50f * scl, rot + 180);
            }
        });
    }

    public static Effect statusCross_executionFlag(float size) {
        return new Effect(120f, size * 2, e -> {
            color(NHColor.darkEnergyFront, Color.white, e.fout() * 0.55f);
            for (int i = 0; i < 4; i++) {
                DrawFunc.tri(e.x, e.y, size / 20 * (e.fout() * 3f + 1) / 4 * (e.fout(Interp.pow3In) + 0.5f) / 1.5f, size * Mathf.curve(e.fin(), 0, 0.05f) * e.fout(Interp.pow3), i * 90 + 45);
            }
        });
    }

    public static Effect statusEnd_end(Color color) {
        return new Effect(20f, 20f, e -> {
            Draw.color(Color.white, color, e.fin() + 0.35f);
            Lines.stroke(1.5f * e.fout(Interp.pow3Out));
            Lines.square(e.x, e.y, Mathf.randomSeed(e.id, 2f, 8f) * e.fin(Interp.pow2Out) + 6f, 45);
        });
    }

    public static Effect statusExecution_blackWall(float scale) {
        float xDst = scale * 1.25f;
        float yDst = scale / 5f;
        float step = scale / 100f;
        return new Effect(75, e -> {
            float alpha = e.fout(Interp.reverse);
            Draw.color(NHColor.darkEnergyFront);
            rand.setSeed(e.id);
            Lines.stroke(step / 1.5f);
            for (float i = 0; i < xDst; i += step) {
                float x = NHInterp.upThenFastDown.apply(rand.random(1f)) * xDst;
                float y = rand.random(-yDst, yDst);
                float xScl = Interp.reverse.apply(x / xDst);
                float yScl = Interp.reverse.apply(Math.abs(y / yDst));

                Draw.alpha(Interp.pow10Out.apply(alpha * xScl * yScl) * 0.5f);

                Tmp.v1.set(x * Interp.reverse.apply(e.fin(Interp.pow2Out)) - rand.random(6, 10), y).rotate(e.rotation).add(e.x, e.y);
                Lines.lineAngle(Tmp.v1.x, Tmp.v1.y, e.rotation, step * 15f + rand.random(step * 0.5f) * e.fout());
            }
        });
    }

    public static Effect statusExplosion_blackWall(float scale) {
        float xDst = scale * 1.25f;

        Effect rect = new Effect(100, xDst * 1.25f, e -> {
            Draw.blend(Blending.additive);
            float radius = e.fin(Interp.pow3Out) * xDst / 1.6f;
            Fill.light(e.x, e.y, 4, radius, Tmp.c1.set(e.color).a(e.fout(Interp.pow5Out)), Color.clear);
            Draw.blend();
        }).layer(Layer.effect + 0.15f);

        Effect rectOut = new Effect(90, xDst * 1.25f, e -> {
            Draw.blend(Blending.additive);
            float radius = e.fin(Interp.pow3Out) * xDst / 1.6f;
            Fill.light(e.x, e.y, 4, radius, Color.clear, Tmp.c1.set(e.color).a(e.fout(Interp.pow5Out)));
            Draw.blend();
        }).layer(Layer.effect + 0.15f);

        return new MultiEffect(rect, rectOut);
    }

    public static Effect triLine(int count, float strokeScl, float radius) {
        return new Effect(25f, radius, e -> {
            if (!(e.data instanceof Vec2 v)) return;

            color(e.color);
            stroke((e.fout() + 0.5f) * strokeScl);

            Fx.rand.setSeed(e.id);
            for (int i = 0; i < count; i++) {
                Fx.v.trns(e.rotation, Fx.rand.random(8f, v.dst(e.x, e.y) - 8f));
                Lines.lineAngleCenter(e.x + Fx.v.x, e.y + Fx.v.y, e.rotation + e.finpow(), e.foutpowdown() * 20f * Fx.rand.random(0.5f, 1f) + 0.3f);
            }

            e.scaled(16f, b -> {
                stroke(b.fout() * (strokeScl * 1.5f));
                color(e.color);
                Lines.line(e.x, e.y, v.x, v.y);
            });
        });
    }

    public interface EffectParam {
        void draw(long id, float x, float y, float rot, float fin);
    }
}
