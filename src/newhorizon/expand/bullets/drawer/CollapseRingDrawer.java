package newhorizon.expand.bullets.drawer;

import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.util.Tmp;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import newhorizon.content.NHColor;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.func.NHFunc;
import newhorizon.util.graphic.DrawFunc;

public class CollapseRingDrawer implements BulletBehavior {
    public float radius = 120f;

    @Override
    public CollapseRingDrawer copy() {
        CollapseRingDrawer copy = new CollapseRingDrawer();
        copy.radius = radius;
        return copy;
    }

    @Override
    public int order() {
        return 500;
    }

    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        float fin = Mathf.curve(b.fin(), 0f, 0.02f);
        float f = fin * Mathf.curve(b.fout(), 0f, 0.1f);
        float rad = radius;

        float z = Draw.z();
        float circleF = (b.fout(Interp.pow2In) + 1f) / 2f;

        Draw.color(type.hitColor);
        Lines.stroke(rad / 20f * b.fin());
        Lines.circle(b.x, b.y, rad * b.fout(Interp.pow3In));
        Lines.circle(b.x, b.y, b.fin(Interp.circleOut) * rad * 3f * Mathf.curve(b.fout(), 0f, 0.05f));

        Rand rand = NHFunc.rand;
        rand.setSeed(b.id);
        for (int i = 0; i < (int) (rad / 3f); i++) {
            Tmp.v1.trns(rand.random(360f) + rand.range(1f) * rad / 5f * b.fin(Interp.pow2Out),
                    rad / 2.05f * circleF + rand.random(rad * (1f + b.fin(Interp.circleOut)) / 1.8f));
            float angle = Tmp.v1.angle();
            DrawFunc.tri(b.x + Tmp.v1.x, b.y + Tmp.v1.y, (b.fin() + 1f) / 2f * 28f + rand.random(0f, 8f),
                    rad / 16f * (b.fin(Interp.exp5In) + 0.25f), angle);
            DrawFunc.tri(b.x + Tmp.v1.x, b.y + Tmp.v1.y, (b.fin() + 1f) / 2f * 12f + rand.random(0f, 2f),
                    rad / 12f * (b.fin(Interp.exp5In) + 0.5f) / 1.2f, angle - 180f);
        }

        Angles.randLenVectors(b.id + 1, (int) (rad / 3f), rad / 4f * circleF, rad * (1f + b.fin(Interp.pow3Out)) / 3f, (x, y) -> {
            float angle = Mathf.angle(x, y);
            DrawFunc.tri(b.x + x, b.y + y, rad / 8f * (1f + b.fout()) / 2.2f,
                    (b.fout() * 3f + 1f) / 3f * 25f + rand.random(4f, 12f) * (b.fout(Interp.circleOut) + 1f) / 2f, angle);
            DrawFunc.tri(b.x + x, b.y + y, rad / 8f * (1f + b.fout()) / 2.2f,
                    (b.fout() * 3f + 1f) / 3f * 9f + rand.random(0f, 2f) * (b.fin() + 1f) / 2f, angle - 180f);
        });

        Drawf.light(b.x, b.y, rad * f * (b.fin() + 1f) * 2f, Draw.getColor(), 0.7f);

        Draw.z(Layer.effect + 0.001f);
        Draw.color(type.hitColor);
        Fill.circle(b.x, b.y, rad * fin * circleF / 2f);
        Draw.color(NHColor.thurmixRedDark);
        Fill.circle(b.x, b.y, rad * fin * circleF * 0.75f / 2f);
        Draw.z(Layer.bullet - 0.1f);
        Draw.color(NHColor.thurmixRedDark);
        Fill.circle(b.x, b.y, rad * fin * circleF * 0.8f / 2f);
        Draw.z(z);
        Draw.reset();
    }
}
