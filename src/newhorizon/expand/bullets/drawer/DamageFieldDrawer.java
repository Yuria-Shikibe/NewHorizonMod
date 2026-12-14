package newhorizon.expand.bullets.drawer;

import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Interp;
import arc.util.Tmp;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import newhorizon.expand.bullets.BehaviorHolder;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.behavior.common.DamageFieldBehavior;

import static arc.graphics.g2d.Lines.circleVertices;

public class DamageFieldDrawer implements BulletBehavior {
    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        if (!(type instanceof BehaviorHolder holder)) return;

        DamageFieldBehavior field = holder.findBehavior(DamageFieldBehavior.class);
        if (field == null) return;

        float radius = field.radius(b);
        float expand = radius * b.fin(Interp.circleOut);
        Color color = type.lightningColor == null ? type.hitColor : type.lightningColor;

        Draw.color(color, Color.white, 0.35f + 0.15f * b.fin());
        Lines.stroke(2.5f * b.fout());
        Lines.circle(b.x, b.y, expand);
        Lines.stroke(1.2f * b.fslope());
        Lines.circle(b.x, b.y, radius);

        Draw.color(color, Color.white, 0.15f + 0.2f * b.fin());
        Draw.alpha(0.12f * b.fout());
        Fill.circle(b.x, b.y, expand);

        Draw.color(color);
        Draw.alpha(1f);
        Draw.blend(Blending.additive);
        Fill.light(b.x, b.y, circleVertices(expand), radius, Color.clear, Tmp.c1.set(color).a(b.fout(Interp.pow5Out) * 0.55f));
        Drawf.light(b.x, b.y, radius * 1.6f, color, 0.55f * b.fout());
        Draw.blend();

        Draw.reset();
    }

    @Override
    public DamageFieldDrawer copy() {
        return new DamageFieldDrawer();
    }
}
