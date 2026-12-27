package newhorizon.expand.bullets.config;

import arc.graphics.Color;
import mindustry.entities.bullet.BulletType;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;

public class LightConfig extends BulletConfig {
    public float hitSize = 4f;
    public float layer = Layer.bullet;
    public float lightRadius = -1f;
    public float lightOpacity = 0.3f;
    public Color lightColor = Pal.powerLight;

    public LightConfig() {
    }

    public LightConfig(float hitSize) {
        this.hitSize = hitSize;
    }

    public LightConfig(Color lightColor) {
        this.lightColor = lightColor;
    }

    @Override
    public void apply(BulletType type) {
        type.hitSize = hitSize;
        type.layer = layer;
        type.lightRadius = lightRadius;
        type.lightOpacity = lightOpacity;
        type.lightColor = lightColor;
    }
}
