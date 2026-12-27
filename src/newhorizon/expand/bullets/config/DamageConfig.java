package newhorizon.expand.bullets.config;

import mindustry.entities.bullet.BulletType;

public class DamageConfig extends BulletConfig {
    public float damage = 1f;
    public float shieldDamageMultiplier = 1f;
    public float buildingDamageMultiplier = 1f;
    public float armorMultiplier = 1f;
    public float blockArmorMultiplier = 1f;
    public boolean pierceArmor = false;
    public float knockback = 0f;
    public boolean impact = false;
    public float hitShake = 0f;
    public float despawnShake = 0f;
    public DamageConfig() {
    }

    public DamageConfig(float damage) {
        this.damage = damage;
    }

    @Override
    public void apply(BulletType type) {
        type.damage = damage;
        type.shieldDamageMultiplier = shieldDamageMultiplier;
        type.buildingDamageMultiplier = buildingDamageMultiplier;
        type.armorMultiplier = armorMultiplier;
        type.blockArmorMultiplier = blockArmorMultiplier;
        type.pierceArmor = pierceArmor;
        type.knockback = knockback;
        type.impact = impact;
        type.hitShake = hitShake;
        type.despawnShake = despawnShake;
    }
}
