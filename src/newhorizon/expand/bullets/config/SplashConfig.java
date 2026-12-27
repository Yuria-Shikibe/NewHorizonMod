package newhorizon.expand.bullets.config;

import mindustry.entities.bullet.BulletType;

public class SplashConfig extends BulletConfig {
    public float splashDamage = 0f;
    public float splashDamageRadius = -1f;
    public boolean scaledSplashDamage = false;
    public boolean splashDamagePierce = false;

    public SplashConfig() {
    }

    public SplashConfig(float splashDamage, float splashDamageRadius) {
        this.splashDamage = splashDamage;
        this.splashDamageRadius = splashDamageRadius;
    }

    @Override
    public void apply(BulletType type) {
        type.splashDamage = splashDamage;
        type.splashDamageRadius = splashDamageRadius;
        type.scaledSplashDamage = scaledSplashDamage;
        type.splashDamagePierce = splashDamagePierce;
    }
}
