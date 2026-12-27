package newhorizon.expand.bullets.config;

import mindustry.entities.bullet.BulletType;

public class LifetimeConfig extends BulletConfig {
    public float lifetime = 40f;
    public float lifeScaleRandMin = 1f;
    public float lifeScaleRandMax = 1f;
    public boolean scaleLife = false;
    public float optimalLifeFract = 0f;

    public LifetimeConfig() {
    }

    public LifetimeConfig(float lifetime) {
        this.lifetime = lifetime;
    }

    @Override
    public void apply(BulletType type) {
        type.lifetime = lifetime;
        type.lifeScaleRandMin = lifeScaleRandMin;
        type.lifeScaleRandMax = lifeScaleRandMax;
        type.scaleLife = scaleLife;
        type.optimalLifeFract = optimalLifeFract;
    }
}
