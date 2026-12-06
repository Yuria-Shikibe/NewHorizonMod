package newhorizon.expand.bullets.behavior.common;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;

public class IntervalFragBehavior extends FragBehavior {
    public float interval = 10f;
    public int timerIndex = 5;

    @Override
    public IntervalFragBehavior copy() {
        IntervalFragBehavior copy = new IntervalFragBehavior();
        copyFragConfig(copy);
        copy.interval = interval;
        copy.timerIndex = timerIndex;
        return copy;
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (b.timer.get(timerIndex, interval)) {
            spawn(type, b);
        }
    }

    protected void spawn(BulletType type, Bullet b) {
        spawnFrags(b, b.rotation());
    }
}
