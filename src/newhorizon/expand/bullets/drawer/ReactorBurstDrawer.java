package newhorizon.expand.bullets.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Interp;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import newhorizon.expand.bullets.BulletBehavior;

public class ReactorBurstDrawer implements BulletBehavior {
    public Color color = Color.white;
    public float size;
    public float triWidth;
    public float triLength;
    public float lightningRange;

    @Override
    public ReactorBurstDrawer copy() {
        ReactorBurstDrawer copy = new ReactorBurstDrawer();
        copy.color = color;
        copy.size = size;
        copy.triWidth = triWidth;
        copy.triLength = triLength;
        copy.lightningRange = lightningRange;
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
        float f = Mathf.curve(b.fout(), 0f, 0.15f);
        float f2 = Mathf.curve(b.fin(), 0f, 0.1f);

        Draw.color(color);
        Fill.circle(b.x, b.y, size * mindustry.Vars.tilesize / 3f * f);

        for (int i : Mathf.signs) {
            Drawf.tri(b.x, b.y, triWidth * f2 * f, triLength * 1.3f * f2 * f, (i + 1) * 90f + Time.time * 2f);
            Drawf.tri(b.x, b.y, triWidth * f2 * f, triLength * 1.3f * f2 * f, (i + 1) * 90f - Time.time * 2f + 90f);
        }

        Draw.color(Color.black);
        Draw.z(Layer.effect + 0.01f);
        Fill.circle(b.x, b.y, size * mindustry.Vars.tilesize / 5f * f);
        Draw.z(Layer.bullet);

        Drawf.light(b, lightningRange * 4f * b.fout(Interp.pow2Out), color, 0.75f);
        Draw.reset();
    }
}
