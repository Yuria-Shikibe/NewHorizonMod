package newhorizon.expand.bullets.config;

import arc.graphics.Color;
import mindustry.entities.bullet.BulletType;
import mindustry.graphics.Pal;

public class SuppressionConfig extends BulletConfig {
    public float suppressionRange = -1f;
    public float suppressionDuration = 60f * 8f;
    public float suppressionEffectChance = 50f;
    public Color suppressColor = Pal.sapBullet;

    public SuppressionConfig() {
    }

    public SuppressionConfig(float suppressionRange) {
        this.suppressionRange = suppressionRange;
    }

    @Override
    public void apply(BulletType type) {
        type.suppressionRange = suppressionRange;
        type.suppressionDuration = suppressionDuration;
        type.suppressionEffectChance = suppressionEffectChance;
        type.suppressColor = suppressColor;
    }
}
