package newhorizon.expand.bullets.drawer;

import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.behavior.common.LightningLinkerPreset;

public class LightningLinkerDrawer implements BulletBehavior {
    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public void draw(BulletType type, Bullet b) {
        LightningLinkerPreset preset = LightningLinkerPreset.find(type);
        if (preset == null || !(type instanceof BasicBulletType basic)) return;

        type.drawTrail(b);

        if (preset.drawCircle) {
            Draw.color(basic.backColor);
            Fill.circle(b.x, b.y, preset.size);
            Draw.color(basic.frontColor);
            Fill.circle(b.x, b.y, preset.size / 7f + preset.size / 3f * Mathf.curve(b.fout(), 0.1f, 0.35f));
        }

        Drawf.light(b.x, b.y, preset.size * 1.85f, basic.backColor, 0.7f);
        Draw.reset();
    }

    @Override
    public LightningLinkerDrawer copy() {
        return new LightningLinkerDrawer();
    }
}

