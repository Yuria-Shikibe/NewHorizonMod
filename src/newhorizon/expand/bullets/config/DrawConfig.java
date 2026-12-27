package newhorizon.expand.bullets.config;

import arc.graphics.Color;
import arc.math.Interp;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.graphics.Pal;

public class DrawConfig extends BulletConfig {
    public Color backColor = Pal.bulletYellowBack;
    public Color frontColor = Pal.bulletYellow;
    public Color mixColorFrom = new Color(1f, 1f, 1f, 0f);
    public Color mixColorTo = new Color(1f, 1f, 1f, 0f);
    public Color hitColor = null;
    public Color lightColor = null;
    public Color lightningColor = null;
    public Color trailColor = null;
    public Color suppressColor = null;
    public Color healColor = null;
    public float width = 5f;
    public float height = 7f;
    public float drawSize = 40f;
    public float shrinkX = 0f;
    public float shrinkY = 0.5f;
    public Interp shrinkInterp = Interp.linear;
    public float spin = 0f;
    public float rotationOffset = 0f;
    public String sprite = "bullet";
    public String backSprite = null;

    public DrawConfig() {
    }

    public DrawConfig(Color hitColor) {
        this.hitColor = hitColor;
    }

    public DrawConfig(float width, float height) {
        this.width = width;
        this.height = height;
    }

    public DrawConfig(float width, float height, String sprite) {
        this.width = width;
        this.height = height;
        this.sprite = sprite;
    }

    @Override
    public void apply(BulletType type) {
        if (hitColor != null) type.hitColor = hitColor;
        if (lightColor != null) type.lightColor = lightColor;
        if (lightningColor != null) type.lightningColor = lightningColor;
        if (trailColor != null) type.trailColor = trailColor;
        if (suppressColor != null) type.suppressColor = suppressColor;
        if (healColor != null) type.healColor = healColor;

        if (!(type instanceof BasicBulletType basic)) return;

        basic.backColor = backColor;
        basic.frontColor = frontColor;
        basic.mixColorFrom = mixColorFrom;
        basic.mixColorTo = mixColorTo;
        basic.width = width;
        basic.height = height;
        basic.drawSize = drawSize;
        basic.shrinkX = shrinkX;
        basic.shrinkY = shrinkY;
        basic.shrinkInterp = shrinkInterp;
        basic.spin = spin;
        basic.rotationOffset = rotationOffset;
        basic.sprite = sprite;
        basic.backSprite = backSprite;
    }
}
