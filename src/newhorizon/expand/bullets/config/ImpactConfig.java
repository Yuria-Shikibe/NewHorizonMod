package newhorizon.expand.bullets.config;

import mindustry.entities.bullet.BulletType;

public class ImpactConfig extends BulletConfig {
    public float knockback = 0f;
    public boolean impact = false;
    public float hitShake = 0f;
    public float despawnShake = 0f;

    public ImpactConfig() {
    }

    public ImpactConfig(float knockback) {
        this.knockback = knockback;
    }

    public ImpactConfig(float hitShake, float despawnShake) {
        this.hitShake = hitShake;
        this.despawnShake = despawnShake;
    }

    @Override
    public void apply(BulletType type) {
        type.knockback = knockback;
        type.impact = impact;
        type.hitShake = hitShake;
        type.despawnShake = despawnShake;
    }
}
