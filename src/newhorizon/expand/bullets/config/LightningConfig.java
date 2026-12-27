package newhorizon.expand.bullets.config;

import arc.graphics.Color;
import mindustry.entities.bullet.BulletType;
import mindustry.graphics.Pal;

public class LightningConfig extends BulletConfig {
    public Color lightningColor = Pal.surge;
    public int lightning = 0;
    public int lightningLength = 5;
    public int lightningLengthRand = 0;
    public float lightningDamage = -1f;
    public float lightningCone = 360f;
    public float lightningAngle = 0f;
    public BulletType lightningType = null;

    public LightningConfig() {
    }

    public LightningConfig(int lightning, float lightningDamage) {
        this.lightning = lightning;
        this.lightningDamage = lightningDamage;
    }

    @Override
    public void apply(BulletType type) {
        type.lightningColor = lightningColor;
        type.lightning = lightning;
        type.lightningLength = lightningLength;
        type.lightningLengthRand = lightningLengthRand;
        type.lightningDamage = lightningDamage;
        type.lightningCone = lightningCone;
        type.lightningAngle = lightningAngle;
        type.lightningType = lightningType;
    }
}
