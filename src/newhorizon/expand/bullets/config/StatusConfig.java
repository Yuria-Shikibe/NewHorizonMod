package newhorizon.expand.bullets.config;

import mindustry.content.StatusEffects;
import mindustry.entities.bullet.BulletType;
import mindustry.type.StatusEffect;

public class StatusConfig extends BulletConfig {
    public StatusEffect status = StatusEffects.none;
    public float statusDuration = 60f * 8f;
    public float statusChance = 1f;

    public StatusConfig() {
    }

    public StatusConfig(StatusEffect status, float statusDuration) {
        this.status = status;
        this.statusDuration = statusDuration;
    }

    @Override
    public void apply(BulletType type) {
        type.status = status;
        type.statusDuration = statusDuration;
        type.statusChance = statusChance;
    }
}
