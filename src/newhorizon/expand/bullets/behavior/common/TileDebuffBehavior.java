package newhorizon.expand.bullets.behavior.common;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;

public class TileDebuffBehavior implements BulletBehavior {
    public float slowdown;
    public float slowdownDuration;
    public float healSuppression;
    public float healSuppressionDuration;

    public TileDebuffBehavior() {
    }

    public TileDebuffBehavior(float slowdown, float slowdownDuration) {
        this.slowdown = slowdown;
        this.slowdownDuration = slowdownDuration;
    }

    public TileDebuffBehavior healSuppression(float duration) {
        this.healSuppression = duration;
        this.healSuppressionDuration = duration;
        return this;
    }

    @Override
    public TileDebuffBehavior copy() {
        TileDebuffBehavior copy = new TileDebuffBehavior(slowdown, slowdownDuration);
        copy.healSuppression = healSuppression;
        copy.healSuppressionDuration = healSuppressionDuration;
        return copy;
    }

    @Override
    public int order() {
        return 220;
    }

    @Override
    public void hitTile(BulletType type, Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
        if (slowdown > 0f) build.applySlowdown(slowdown, slowdownDuration);
        if (healSuppression > 0f) build.applyHealSuppression(Math.max(healSuppression, healSuppressionDuration));
    }
}
