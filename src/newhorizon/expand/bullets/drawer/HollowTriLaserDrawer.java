package newhorizon.expand.bullets.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.LaserBulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import newhorizon.expand.bullets.behavior.laser.AimedLaserBehavior;
import newhorizon.util.func.NHFunc;
import newhorizon.util.graphic.DrawFunc;

public class HollowTriLaserDrawer extends TriLaserDrawer {
    @Override
    public void drawBullet(BulletType type, Bullet b) {
        if (!(type instanceof LaserBulletType laser)) return;

        super.draw(type, b);

        AimedLaserBehavior behavior = find(type);
        float width = laser.width;
        float fout = b.fout(0.25f) * Mathf.curve(b.fin(), 0f, 0.125f);

        Tmp.c1.set(b.team.color).lerp(Color.white, Mathf.absin(4f, 0.1f));

        Draw.z(110f);
        Draw.color(Tmp.c1);
        Fill.circle(b.x, b.y, width / 1.225f * fout);

        if (b.owner instanceof Unit unit && !unit.dead) {
            Draw.z(100f);
            Lines.stroke((width / 3f + Mathf.absin(Time.time, 4f, 0.8f)) * fout);
            Lines.line(b.x, b.y, unit.x, unit.y, false);
        }

        for (int i : Mathf.signs) {
            DrawFunc.tri(b.x, b.y, 6f * fout, 10f + 50f * fout, Time.time * 1.5f + 90 * i);
            DrawFunc.tri(b.x, b.y, 6f * fout, 20f + 60f * fout, Time.time * -1f + 90 * i);
        }

        Draw.z(110.001f);
        Draw.color(b.team.color, Color.white, 0.25f);
        Fill.circle(b.x, b.y, width / 1.85f * fout);
        Draw.color(Color.black);
        Fill.circle(b.x, b.y, width / 2.155f * fout);
        Draw.z(100f);
        Draw.reset();

        float rotation = behavior == null ? b.rotation() : behavior.rotation(b);
        float maxRange = laser.maxRange * fout;
        float realLength = NHFunc.findLaserLength(b, rotation, maxRange);

        Tmp.v1.trns(rotation, realLength);
        Tmp.v2.trns(rotation, 0f, width / 2f * fout);

        Tmp.v3.setZero();
        if (realLength < maxRange) {
            Tmp.v3.set(Tmp.v2).scl((maxRange - realLength) / maxRange);
        }

        Draw.color(Tmp.c1);
        Tmp.v2.scl(0.9f);
        Tmp.v3.scl(0.9f);
        Fill.quad(
                b.x - Tmp.v2.x, b.y - Tmp.v2.y,
                b.x + Tmp.v2.x, b.y + Tmp.v2.y,
                b.x + Tmp.v1.x + Tmp.v3.x, b.y + Tmp.v1.y + Tmp.v3.y,
                b.x + Tmp.v1.x - Tmp.v3.x, b.y + Tmp.v1.y - Tmp.v3.y);
        if (realLength < maxRange) {
            Fill.circle(b.x + Tmp.v1.x, b.y + Tmp.v1.y, Tmp.v3.len());
        }

        Tmp.v2.scl(1.2f);
        Tmp.v3.scl(1.2f);
        Draw.alpha(0.5f);
        Fill.quad(
                b.x - Tmp.v2.x, b.y - Tmp.v2.y,
                b.x + Tmp.v2.x, b.y + Tmp.v2.y,
                b.x + Tmp.v1.x + Tmp.v3.x, b.y + Tmp.v1.y + Tmp.v3.y,
                b.x + Tmp.v1.x - Tmp.v3.x, b.y + Tmp.v1.y - Tmp.v3.y);
        if (realLength < maxRange) {
            Fill.circle(b.x + Tmp.v1.x, b.y + Tmp.v1.y, Tmp.v3.len());
        }

        Draw.alpha(1f);
        Draw.color(Color.black);
        Draw.z(Draw.z() + 0.01f);
        Tmp.v2.scl(0.5f);
        Fill.quad(
                b.x - Tmp.v2.x, b.y - Tmp.v2.y,
                b.x + Tmp.v2.x, b.y + Tmp.v2.y,
                b.x + (Tmp.v1.x + Tmp.v3.x) / 3f, b.y + (Tmp.v1.y + Tmp.v3.y) / 3f,
                b.x + (Tmp.v1.x - Tmp.v3.x) / 3f, b.y + (Tmp.v1.y - Tmp.v3.y) / 3f);
        Drawf.light(b.x, b.y, b.x + Tmp.v1.x, b.y + Tmp.v1.y, width * 1.5f, b.team.color, 0.7f);
        Draw.reset();
        Draw.z(Draw.z() - 0.01f);
    }

    @Override
    public HollowTriLaserDrawer copy() {
        HollowTriLaserDrawer copy = new HollowTriLaserDrawer();
        copySettings(copy);
        return copy;
    }
}
