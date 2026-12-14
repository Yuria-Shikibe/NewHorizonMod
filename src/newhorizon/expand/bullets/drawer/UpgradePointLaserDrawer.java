package newhorizon.expand.bullets.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.PointLaserBulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import newhorizon.NHSetting;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.expand.bullets.BehaviorHolder;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.behavior.point.UpgradePointLaserBehavior;
import newhorizon.util.func.NHFunc;
import newhorizon.util.graphic.DrawFunc;

public class UpgradePointLaserDrawer implements BulletBehavior {
    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public boolean drawsTrail() {
        return true;
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        if (!(type instanceof PointLaserBulletType laser) || !(type instanceof BehaviorHolder holder)) return;

        UpgradePointLaserBehavior behavior = holder.findBehavior(UpgradePointLaserBehavior.class);
        if (behavior == null) return;

        float darkenPartWarmup = behavior.warmup(b);
        float stroke = b.fslope() * (1f - laser.oscMag + Mathf.absin(Time.time, laser.oscScl, laser.oscMag)) * (darkenPartWarmup + 1) * 5;
        Color color = behavior.getColor(b);

        if (laser.trailLength > 0 && b.trail != null) {
            float z = Draw.z();
            Draw.z(z - 0.0001f);
            b.trail.draw(color, stroke);
            Draw.z(z);
        }

        Draw.color(color);
        DrawFunc.basicLaser(b.x, b.y, b.aimX, b.aimY, stroke);
        Draw.color(Color.white);
        DrawFunc.basicLaser(b.x, b.y, b.aimX, b.aimY, stroke * 0.64f * (2 + darkenPartWarmup) / 3f);

        Drawf.light(b.aimX, b.aimY, b.x, b.y, stroke, color, 0.76f);
        Drawf.light(b.x, b.y, stroke * 4, color, 0.76f);
        Drawf.light(b.aimX, b.aimY, stroke * 3, color, 0.76f);

        Draw.color(color);
        if (behavior.charged(b)) {
            float qW = Mathf.curve(behavior.warmup(b), 0.5f, 0.7f);

            for (int s : Mathf.signs) {
                Drawf.tri(b.x, b.y, 6, 21 * qW, 90 * s + Time.time * 1.8f);
            }

            for (int s : Mathf.signs) {
                Drawf.tri(b.x, b.y, 7.2f, 25 * qW, 90 * s + Time.time * -1.1f);
            }
        }

        if (NHSetting.enableDetails()) {
            int particles = 44;
            float particleLife = 74f;
            float particleLen = 7.5f;
            Rand rand = NHFunc.rand(b.id);

            float base = (Time.time / particleLife);
            for (int i = 0; i < particles; i++) {
                float fin = (rand.random(1f) + base) % 1f, fout = 1f - fin, fslope = FxBuilder.fslope(fin);
                float len = rand.random(particleLen * 0.7f, particleLen * 1.3f) * Mathf.curve(fin, 0.2f, 0.9f) * (darkenPartWarmup / 2.5f + 1);
                float centerDeg = rand.random(Mathf.pi);

                Tmp.v1.trns(b.rotation(), Interp.pow3In.apply(fin) * rand.random(44, 77) - rand.range(11) - 8, (((rand.random(22, 35) * (fout + 1) / 2 + 2) / (3 * fin / 7 + 1.3f) - 1) + rand.range(4)) * Mathf.cos(centerDeg));
                float angle = Mathf.slerp(Tmp.v1.angle() - 180, b.rotation(), Interp.pow2Out.apply(fin));
                Tmp.v1.scl(darkenPartWarmup / 3.7f + 1);
                Tmp.v1.add(b);

                Draw.color(Tmp.c2.set(color), Color.white, fin * 0.7f);
                Lines.stroke(Mathf.curve(fslope, 0, 0.42f) * 1.4f * b.fslope() * Mathf.curve(fin, 0, 0.6f));
                Lines.lineAngleCenter(Tmp.v1.x, Tmp.v1.y, angle, len);
            }
        }

        if (darkenPartWarmup > 0.005f) {
            color.lerp(Color.black, 0.86f);
            Draw.color(color);
            DrawFunc.basicLaser(b.x, b.y, b.aimX, b.aimY, stroke * 0.55f * darkenPartWarmup);
            Draw.z(FxPresets.EFFECT_BOTTOM);
            DrawFunc.basicLaser(b.x, b.y, b.aimX, b.aimY, stroke * 0.6f * darkenPartWarmup);
            Draw.z(Layer.bullet);
        }

        Draw.reset();
    }
}
