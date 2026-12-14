package newhorizon.expand.bullets.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import newhorizon.expand.bullets.BulletBehavior;

public class TeamColorDrawer implements BulletBehavior {
    public float lightOpacity = 0.3f;

    @Override
    public TeamColorDrawer copy() {
        TeamColorDrawer copy = new TeamColorDrawer();
        copy.lightOpacity = lightOpacity;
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
        if (!(type instanceof BasicBulletType basic)) return;

        type.drawParts(b);

        float shrink = basic.shrinkInterp.apply(b.fout());
        float height = basic.height * ((1f - basic.shrinkY) + basic.shrinkY * shrink);
        float width = basic.width * ((1f - basic.shrinkX) + basic.shrinkX * shrink);
        float offset = -90f + (basic.spin != 0f ? Mathf.randomSeed(b.id, 360f) + b.time * basic.spin : 0f) + basic.rotationOffset;

        Color mix = Tmp.c1.set(basic.mixColorFrom).lerp(basic.mixColorTo, b.fin());
        Draw.mixcol(mix, mix.a);

        if (basic.backRegion != null && basic.backRegion.found()) {
            Draw.color(b.team.color);
            Draw.rect(basic.backRegion, b.x, b.y, width, height, b.rotation() + offset);
        }

        Draw.color(Color.white);
        Draw.rect(basic.frontRegion, b.x, b.y, width, height, b.rotation() + offset);
        Draw.reset();

        if (lightOpacity > 0f && type.lightRadius > 0f) {
            Drawf.light(b, type.lightRadius, b.team.color, lightOpacity);
        }
    }
}
