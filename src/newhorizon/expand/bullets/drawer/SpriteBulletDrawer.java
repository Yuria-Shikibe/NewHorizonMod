package newhorizon.expand.bullets.drawer;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.func.NHPixmap;

public class SpriteBulletDrawer implements BulletBehavior {
    public String sprite;
    public String suffix = NHPixmap.PCD_SUFFIX;
    public boolean shadow = true;
    public float shadowOffset = 1.75f;
    public float shadowScale = 1.25f;

    private TextureRegion region;

    public SpriteBulletDrawer(String sprite) {
        this.sprite = sprite;
    }

    @Override
    public void load(BulletType type) {
        if (Vars.headless) return;
        String name = sprite.endsWith(suffix) ? sprite : sprite + suffix;
        region = Core.atlas.find(name);
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        if (region == null) return;

        float height = type instanceof BasicBulletType basic ? basic.height : 8f;
        float z = Draw.z();

        if (shadow) {
            Draw.z(Layer.flyingUnitLow - 0.2f);
            Tmp.v1.trns(b.rotation(), height / shadowOffset).add(b);
            Drawf.shadow(Tmp.v1.x, Tmp.v1.y, height / shadowScale);
            Draw.rect(region, Tmp.v1.x, Tmp.v1.y, b.rotation() - 90f);
        } else {
            Draw.rect(region, b.x, b.y, b.rotation() - 90f);
        }

        Draw.z(z);
    }

    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public SpriteBulletDrawer copy() {
        SpriteBulletDrawer copy = new SpriteBulletDrawer(sprite);
        copy.suffix = suffix;
        copy.shadow = shadow;
        copy.shadowOffset = shadowOffset;
        copy.shadowScale = shadowScale;
        return copy;
    }
}
