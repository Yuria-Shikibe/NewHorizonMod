package newhorizon.expand.bullets.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.graphic.DrawFunc;

public class ArrowBulletDrawer implements BulletBehavior {
    public boolean teamColor = true;
    public float width = 5f;
    public float length = 35f;
    public float offsetA = -6f;
    public float offsetB = 12f;

    public ArrowBulletDrawer() {
    }

    @Override
    public ArrowBulletDrawer copy() {
        ArrowBulletDrawer copy = new ArrowBulletDrawer();
        copy.teamColor = teamColor;
        copy.width = width;
        copy.length = length;
        copy.offsetA = offsetA;
        copy.offsetB = offsetB;
        return copy;
    }

    @Override
    public int order() {
        return 560;
    }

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
        type.drawTrail(b);

        Color base = teamColor ? b.team.color : type.hitColor;
        Tmp.c1.set(base).lerp(Color.white, Mathf.absin(4f, 0.3f));

        Draw.color(base, Color.white, 0.35f);
        DrawFunc.arrow(b.x, b.y, width, length, offsetA, b.rotation());
        Draw.color(Tmp.c1);
        DrawFunc.arrow(b.x, b.y, width, length, offsetB, b.rotation());
        Draw.reset();
    }
}
