package newhorizon.expand.bullets.config;

import arc.graphics.Color;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Sounds;
import mindustry.graphics.Pal;

public class HealConfig extends BulletConfig {
    public float healPercent = 0f;
    public float healAmount = 0f;
    public Color healColor = Pal.heal;
    public Effect healEffect = Fx.healBlockFull;
    public arc.audio.Sound healSound = Sounds.blockHeal;
    public float healSoundVolume = 0.9f;
    public float lifesteal = 0f;

    public HealConfig() {
    }

    public HealConfig(float healAmount) {
        this.healAmount = healAmount;
    }

    public HealConfig(float healPercent, float healAmount) {
        this.healPercent = healPercent;
        this.healAmount = healAmount;
    }

    @Override
    public void apply(BulletType type) {
        type.healPercent = healPercent;
        type.healAmount = healAmount;
        type.healColor = healColor;
        type.healEffect = healEffect;
        type.healSound = healSound;
        type.healSoundVolume = healSoundVolume;
        type.lifesteal = lifesteal;
    }
}
