package newhorizon.expand.bullets.behavior.common;

import arc.graphics.Color;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;

public class TrailFadeBehavior implements BulletBehavior {
    public Effect effect = Fx.trailFade;
    public boolean teamColor = false;
    public boolean replaceVanilla = true;

    public TrailFadeBehavior() {
    }

    public TrailFadeBehavior(Effect effect) {
        this.effect = effect;
    }

    @Override
    public TrailFadeBehavior copy() {
        TrailFadeBehavior copy = new TrailFadeBehavior(effect);
        copy.teamColor = teamColor;
        copy.replaceVanilla = replaceVanilla;
        return copy;
    }

    @Override
    public int order() {
        return 480;
    }

    @Override
    public boolean replaceRemoved() {
        return replaceVanilla;
    }

    @Override
    public void removed(BulletType type, Bullet b) {
        if (type.trailLength > 0 && b.trail != null && b.trail.size() > 0) {
            Color color = teamColor ? b.team.color : type.trailColor;
            effect.at(b.x, b.y, type.trailWidth, color, b.trail.copy());
        }

        if (replaceVanilla && b.frags == 0 && type.fragOnDespawn && type.fragBullet != null) {
            type.createFrags(b, b.x, b.y);
        }
    }
}
