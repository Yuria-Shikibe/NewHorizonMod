package newhorizon.expand.bullets.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Pal;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.func.NHInterp;
import newhorizon.util.graphic.DrawFunc;

public class SurroundDrawer implements BulletBehavior {
    public Color color = Pal.bulletYellowBack;
    public float radius = 30f;
    public int count = 14;
    public float innerSize = 7f;
    public float outerSize = 11f;

    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        Draw.color(color);
        DrawFunc.surround(b.id, b.x, b.y, radius, count, innerSize, outerSize,
                (b.fin(NHInterp.parabola4Reversed) + 1f) / 2f * b.fout(0.1f));
        Draw.reset();
    }

    @Override
    public SurroundDrawer copy() {
        SurroundDrawer copy = new SurroundDrawer();
        copy.color = color;
        copy.radius = radius;
        copy.count = count;
        copy.innerSize = innerSize;
        copy.outerSize = outerSize;
        return copy;
    }
}
