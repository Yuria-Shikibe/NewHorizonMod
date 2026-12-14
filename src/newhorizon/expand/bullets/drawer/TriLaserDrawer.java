package newhorizon.expand.bullets.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.LaserBulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import newhorizon.expand.bullets.BehaviorHolder;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.behavior.laser.AimedLaserBehavior;
import newhorizon.util.func.NHFunc;
import newhorizon.util.graphic.DrawFunc;

public class TriLaserDrawer implements BulletBehavior {
    public float lerpWhiteSine = 0.3f;
    public float sideTriRootLength = 20f;
    public float sideTriLength = 50f;
    public float sideTriWidth = 6f;
    public float sideLengthDifference = 10f;

    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        if (!(type instanceof LaserBulletType laser)) return;

        AimedLaserBehavior behavior = find(type);
        float fallScl = behavior == null ? 0.125f : behavior.fallScl;
        float rotation = behavior == null ? b.rotation() : behavior.rotation(b);
        float fout = b.fout(fallScl) * Mathf.curve(b.fin(), 0f, fallScl);
        float maxRange = laser.maxRange * fout;
        float realLength = NHFunc.findLaserLength(b, rotation, maxRange);
        float width = laser.width;

        Tmp.v1.trns(rotation, realLength);
        Tmp.v2.trns(rotation, 0f, width / 2f * fout);

        Tmp.v3.setZero();
        if (realLength < maxRange) {
            Tmp.v3.set(Tmp.v2).scl((maxRange - realLength) / maxRange);
        }

        Color color = behavior == null
                ? (laser.hitColor == null ? b.team.color : laser.hitColor)
                : behavior.color(laser, b);

        if (lerpWhiteSine != 0f) {
            Tmp.c1.set(color).lerp(Color.white, Mathf.absin(4f, lerpWhiteSine));
        } else {
            Tmp.c1.set(color);
        }

        Draw.z(Layer.bullet + 0.01f);
        Draw.color(Tmp.c1);
        Fill.circle(b.x, b.y, width / 1.225f * fout);

        for (int i : Mathf.signs) {
            DrawFunc.tri(b.x, b.y, sideTriWidth * fout, sideTriRootLength - sideLengthDifference + (sideTriLength - sideLengthDifference) * fout, Time.time * 1.5f + 90 * i);
            DrawFunc.tri(b.x, b.y, sideTriWidth * fout, sideTriRootLength + sideTriLength * fout, Time.time * -1f + 90 * i);
        }

        Draw.color(Tmp.c1, Color.white, 0.55f);
        Fill.circle(b.x, b.y, width / 1.85f * fout);
        Draw.color(Color.white);
        Fill.circle(b.x, b.y, width / 2.125f * fout);

        Draw.z(Layer.bullet);
        Draw.reset();

        Tmp.v2.scl(1.1f);
        Tmp.v3.scl(1.1f);
        Draw.alpha(0.5f);
        Fill.quad(b.x - Tmp.v2.x, b.y - Tmp.v2.y, b.x + Tmp.v2.x, b.y + Tmp.v2.y, b.x + Tmp.v1.x + Tmp.v3.x, b.y + Tmp.v1.y + Tmp.v3.y, b.x + Tmp.v1.x - Tmp.v3.x, b.y + Tmp.v1.y - Tmp.v3.y);
        if (realLength < maxRange) Fill.circle(b.x + Tmp.v1.x, b.y + Tmp.v1.y, Tmp.v3.len());

        Draw.color(Tmp.c1);
        Tmp.v2.scl(0.85f);
        Tmp.v3.scl(0.85f);
        Fill.quad(b.x - Tmp.v2.x, b.y - Tmp.v2.y, b.x + Tmp.v2.x, b.y + Tmp.v2.y, b.x + Tmp.v1.x + Tmp.v3.x, b.y + Tmp.v1.y + Tmp.v3.y, b.x + Tmp.v1.x - Tmp.v3.x, b.y + Tmp.v1.y - Tmp.v3.y);
        if (realLength < maxRange) Fill.circle(b.x + Tmp.v1.x, b.y + Tmp.v1.y, Tmp.v3.len());

        Draw.alpha(1f);
        Draw.color(Tmp.c2.set(Tmp.c1).lerp(Color.white, 0.3f));
        Tmp.v2.scl(0.5f);
        Fill.quad(b.x - Tmp.v2.x, b.y - Tmp.v2.y, b.x + Tmp.v2.x, b.y + Tmp.v2.y, b.x + (Tmp.v1.x + Tmp.v3.x) / 3f, b.y + (Tmp.v1.y + Tmp.v3.y) / 3f, b.x + (Tmp.v1.x - Tmp.v3.x) / 3f, b.y + (Tmp.v1.y - Tmp.v3.y) / 3f);

        Drawf.light(b.x, b.y, b.x + Tmp.v1.x, b.y + Tmp.v1.y, width * 1.5f, color, 0.7f);
        Draw.reset();
    }

    protected AimedLaserBehavior find(BulletType type) {
        return type instanceof BehaviorHolder holder ? holder.findBehavior(AimedLaserBehavior.class) : null;
    }

    protected void copySettings(TriLaserDrawer copy) {
        copy.lerpWhiteSine = lerpWhiteSine;
        copy.sideTriRootLength = sideTriRootLength;
        copy.sideTriLength = sideTriLength;
        copy.sideTriWidth = sideTriWidth;
        copy.sideLengthDifference = sideLengthDifference;
    }

    @Override
    public TriLaserDrawer copy() {
        TriLaserDrawer copy = new TriLaserDrawer();
        copySettings(copy);
        return copy;
    }
}
