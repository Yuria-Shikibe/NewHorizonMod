package newhorizon.expand.bullets.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import newhorizon.content.FxPresets;
import newhorizon.expand.bullets.BulletBehavior;

public class LayerCircleDrawer implements BulletBehavior {
    public Color outerColor = Pal.bulletYellowBack;
    public Color innerColor = Pal.bulletYellow;
    public Color lightColor = Pal.bulletYellowBack;
    public boolean hollowCircle = false;
    public float circleRadius = 30f;
    public float innerScale = 0.62f;
    public float outerScale = 0.66f;
    public float lightScale = 1.85f;
    public float lightOpacity = 0.7f;

    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        float z = Draw.z();

        Draw.color(outerColor);
        Fill.circle(b.x, b.y, circleRadius);

        Draw.color(innerColor);
        Draw.z(FxPresets.EFFECT_MASK);
        Fill.circle(b.x, b.y, circleRadius * innerScale);
        if (!hollowCircle) {
            Draw.z(FxPresets.EFFECT_BOTTOM);
            Fill.circle(b.x, b.y, circleRadius * outerScale);
        }
        Draw.z(z);

        Drawf.light(b.x, b.y, circleRadius * lightScale, lightColor, lightOpacity);
        Draw.reset();
    }

    @Override
    public LayerCircleDrawer copy() {
        LayerCircleDrawer copy = new LayerCircleDrawer();
        copy.outerColor = outerColor;
        copy.innerColor = innerColor;
        copy.lightColor = lightColor;
        copy.hollowCircle = hollowCircle;
        copy.circleRadius = circleRadius;
        copy.innerScale = innerScale;
        copy.outerScale = outerScale;
        copy.lightScale = lightScale;
        copy.lightOpacity = lightOpacity;
        return copy;
    }
}
