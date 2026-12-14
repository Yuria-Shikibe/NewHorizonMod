package newhorizon.expand.bullets.behavior.common;

import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import mindustry.content.Fx;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;

public class TeamColorTrailBehavior implements BulletBehavior {
    @Override
    public TeamColorTrailBehavior copy() {
        return new TeamColorTrailBehavior();
    }

    @Override
    public int order() {
        return 410;
    }

    @Override
    public boolean replaceTrail() {
        return true;
    }

    @Override
    public boolean replaceTrailEffects() {
        return true;
    }

    @Override
    public boolean replaceRemoved() {
        return true;
    }

    @Override
    public void updateTrail(BulletType type, Bullet b) {
        type.updateTrail(b);

        if (type.trailChance > 0f && Mathf.chanceDelta(type.trailChance)) {
            type.trailEffect.at(b.x, b.y, type.trailRotation ? b.rotation() : type.trailParam, b.team.color);
        }

        if (type.trailInterval > 0f && b.timer(0, type.trailInterval)) {
            type.trailEffect.at(b.x, b.y, type.trailRotation ? b.rotation() : type.trailParam, b.team.color);
        }
    }

    @Override
    public void drawTrail(BulletType type, Bullet b) {
        if (type.trailLength > 0 && b.trail != null) {
            float z = Draw.z();
            Draw.z(z - 0.0001f);
            b.trail.draw(b.team.color, type.trailWidth);
            Draw.z(z);
        }
    }

    @Override
    public void removed(BulletType type, Bullet b) {
        if (type.trailLength > 0 && b.trail != null && b.trail.size() > 0) {
            Fx.trailFade.at(b.x, b.y, type.trailWidth, b.team.color, b.trail.copy());
        }
    }
}
