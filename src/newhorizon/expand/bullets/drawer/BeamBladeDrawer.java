package newhorizon.expand.bullets.drawer;

import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;

public class BeamBladeDrawer implements BulletBehavior {
    public float stroke = 6f;

    public BeamBladeDrawer() {
    }

    public BeamBladeDrawer(float stroke) {
        this.stroke = stroke;
    }

    @Override
    public BeamBladeDrawer copy() {
        return new BeamBladeDrawer(stroke);
    }

    @Override
    public int order() {
        return 520;
    }

    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        float f = Mathf.curve(b.fin(), 0f, 0.015f) * Mathf.curve(b.fout(), 0f, 0.025f);
        float sine = 1f + Mathf.absin(0.7f, 0.075f);
        float rot = b.rotation();

        Draw.color(type.hitColor);
        Tmp.v1.trns(rot, 0f, stroke).scl(f * sine);
        Tmp.v2.trns(rot, 0f, stroke + stroke).scl(f * sine);
        Tmp.v3.trns(rot, type.maxRange).scl(f);

        for (int i : Mathf.signs) {
            Fill.tri(
                    b.x + Tmp.v1.x * i, b.y + Tmp.v1.y * i,
                    b.x + Tmp.v2.x * i, b.y + Tmp.v2.y * i,
                    b.x + Tmp.v3.x, b.y + Tmp.v3.y
            );
        }

        Draw.reset();
    }
}
