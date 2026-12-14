package newhorizon.expand.bullets.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.graphic.DrawFunc;

public class SpinBladeDrawer implements BulletBehavior {
    public float bladeWidth = 3f;
    public float bladeLength = 60f;
    public float sideBladeLength = 35f;
    public float spinSpeed = 2f;

    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        if (!(type instanceof BasicBulletType basic)) return;

        Color color = basic.backColor == null ? type.hitColor : basic.backColor;
        if (color == null) return;

        float fade = Mathf.curve(b.fout(), 0f, 0.05f);
        float grow = Mathf.curve(b.fin(), 0f, 0.1f);
        float seed = Mathf.randomSeed(b.id, 360f);

        Draw.color(color);

        for (int i : Mathf.signs) {
            DrawFunc.tri(b.x, b.y, bladeWidth * grow * fade, bladeLength * grow * fade, seed + (i + 1) * 90 + Time.time * spinSpeed);
            DrawFunc.tri(b.x, b.y, bladeWidth * grow * fade, sideBladeLength * grow * fade, seed + (i + 1) * 90 - Time.time * spinSpeed + 90);
        }

        Draw.reset();
    }

    @Override
    public SpinBladeDrawer copy() {
        SpinBladeDrawer copy = new SpinBladeDrawer();
        copy.bladeWidth = bladeWidth;
        copy.bladeLength = bladeLength;
        copy.sideBladeLength = sideBladeLength;
        copy.spinSpeed = spinSpeed;
        return copy;
    }
}
