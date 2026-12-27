package newhorizon.expand.bullets.config;

import arc.audio.Sound;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Sounds;

public class SoundConfig extends BulletConfig {
    public Sound shootSound = Sounds.none;
    public Sound hitSound = Sounds.none;
    public Sound despawnSound = Sounds.none;
    public float hitSoundPitch = 1f;
    public float hitSoundPitchRange = 0.1f;
    public float hitSoundVolume = 1f;

    public SoundConfig() {
    }

    public SoundConfig(Sound shootSound, Sound hitSound) {
        this.shootSound = shootSound;
        this.hitSound = hitSound;
    }

    @Override
    public void apply(BulletType type) {
        type.shootSound = shootSound;
        type.hitSound = hitSound;
        type.despawnSound = despawnSound;
        type.hitSoundPitch = hitSoundPitch;
        type.hitSoundPitchRange = hitSoundPitchRange;
        type.hitSoundVolume = hitSoundVolume;
    }
}
