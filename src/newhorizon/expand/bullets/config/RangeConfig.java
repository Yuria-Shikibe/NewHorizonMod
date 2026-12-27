package newhorizon.expand.bullets.config;

import mindustry.entities.bullet.BulletType;

public class RangeConfig extends BulletConfig {
    public float range = 0f;
    public float maxRange = -1f;
    public float rangeOverride = -1f;
    public float rangeChange = 0f;
    public float minRangeChange = 0f;
    public float extraRangeMargin = 0f;

    public RangeConfig() {
    }

    public RangeConfig(float range) {
        this.range = range;
    }

    @Override
    public void apply(BulletType type) {
        type.range = range;
        type.maxRange = maxRange;
        type.rangeOverride = rangeOverride;
        type.rangeChange = rangeChange;
        type.minRangeChange = minRangeChange;
        type.extraRangeMargin = extraRangeMargin;
    }
}
