package newhorizon.expand.bullets.behavior.common;

import arc.audio.Sound;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import newhorizon.expand.bullets.BulletBehavior;

public class InitFxBehavior implements BulletBehavior {
    public Effect effect = Fx.none;
    public Sound sound = Sounds.none;
    public boolean teamColor = false;

    public InitFxBehavior() {
    }

    public InitFxBehavior(Effect effect, Sound sound) {
        this.effect = effect;
        this.sound = sound;
    }

    @Override
    public InitFxBehavior copy() {
        InitFxBehavior copy = new InitFxBehavior(effect, sound);
        copy.teamColor = teamColor;
        return copy;
    }

    @Override
    public int order() {
        return 150;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        if (effect != null && effect != Fx.none) effect.at(b.x, b.y, 0f, teamColor ? b.team.color : type.hitColor);
        if (sound != null && sound != Sounds.none) sound.at(b);
    }
}
