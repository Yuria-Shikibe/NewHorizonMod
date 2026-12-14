package newhorizon.expand.bullets.drawer;

import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.entities.Damage;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.ContinuousLaserBulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import newhorizon.expand.bullets.BulletBehavior;

public class ContinuousLaserDrawer implements BulletBehavior {
    @Override
    public ContinuousLaserDrawer copy() {
        return new ContinuousLaserDrawer();
    }

    @Override
    public int order() {
        return 550;
    }

    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        if (!(type instanceof ContinuousLaserBulletType laser)) return;

        float realLength = Damage.findLaserLength(b, laser.length);
        float fout = Mathf.clamp(b.time > b.lifetime - laser.fadeTime
                ? 1f - (b.time - (laser.lifetime - laser.fadeTime)) / laser.fadeTime
                : 1f);
        float baseLen = realLength * fout;
        float rot = b.rotation();

        for (int i = 0; i < laser.colors.length; i++) {
            Draw.color(Tmp.c1.set(b.team.color).lerp(laser.colors[i], (float) i / (laser.colors.length + 1f))
                    .mul(1f + Mathf.absin(Time.time, 1f, 0.1f)));

            float colorFin = i / (float) (laser.colors.length - 1);
            float baseStroke = Mathf.lerp(laser.strokeFrom, laser.strokeTo, colorFin);
            float stroke = (laser.width + Mathf.absin(Time.time, laser.oscScl, laser.oscMag)) * fout * baseStroke;
            float ellipseLenScl = Mathf.lerp(1f - i / (float) laser.colors.length, 1f, laser.pointyScaling);

            Lines.stroke(stroke);
            Lines.lineAngle(b.x, b.y, rot, baseLen - laser.frontLength, false);

            Drawf.flameFront(b.x, b.y, laser.divisions, rot + 180f, laser.backLength, stroke / 2f);

            Tmp.v1.trnsExact(rot, baseLen - laser.frontLength);
            Drawf.flameFront(b.x + Tmp.v1.x, b.y + Tmp.v1.y, laser.divisions, rot, laser.frontLength * ellipseLenScl, stroke / 2f);
        }

        Tmp.v1.trns(b.rotation(), baseLen * 1.1f);
        Drawf.light(b.x, b.y, b.x + Tmp.v1.x, b.y + Tmp.v1.y, laser.lightStroke, b.team.color, 0.7f);
        Draw.reset();
    }
}
