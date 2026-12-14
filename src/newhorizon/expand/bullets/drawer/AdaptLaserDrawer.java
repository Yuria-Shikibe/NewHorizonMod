package newhorizon.expand.bullets.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.LaserBulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import newhorizon.expand.bullets.BulletBehavior;

public class AdaptLaserDrawer implements BulletBehavior {
    public boolean drawLightning = false;
    public boolean roundEnds = false;

    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public AdaptLaserDrawer copy() {
        AdaptLaserDrawer copy = new AdaptLaserDrawer();
        copy.drawLightning = drawLightning;
        copy.roundEnds = roundEnds;
        return copy;
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        if (!(type instanceof LaserBulletType laser)) return;

        float realLength = b.fdata;
        float f = Mathf.curve(b.fin(), 0f, 0.2f);
        float baseLen = realLength * f;
        float cwidth = laser.width;
        float compound = 1f;

        if (!drawLightning) Lines.lineAngle(b.x, b.y, b.rotation(), baseLen);
        for (Color color : laser.colors) {
            Draw.color(color);
            Lines.stroke((cwidth *= laser.lengthFalloff) * b.fout());
            Lines.lineAngle(b.x, b.y, b.rotation(), baseLen, false);
            Tmp.v1.trns(b.rotation(), baseLen);

            if (roundEnds) {
                Fill.circle(Tmp.v1.x + b.x, Tmp.v1.y + b.y, Lines.getStroke() * 2.2f);
            } else {
                Drawf.tri(b.x + Tmp.v1.x, b.y + Tmp.v1.y, Lines.getStroke(), cwidth * 2f + laser.width / 2f, b.rotation());
            }

            Fill.circle(b.x, b.y, cwidth * b.fout());

            if (!roundEnds) {
                for (int i : Mathf.signs) {
                    Drawf.tri(b.x, b.y, laser.sideWidth * b.fout() * cwidth, laser.sideLength * compound, b.rotation() + laser.sideAngle * i);
                }
            }

            compound *= laser.lengthFalloff;
        }
        Draw.reset();

        Tmp.v1.trns(b.rotation(), baseLen * 1.1f);
        Drawf.light(b.x, b.y, b.x + Tmp.v1.x, b.y + Tmp.v1.y, laser.width * 1.4f * b.fout(), laser.colors[0], 0.6f);
    }
}
