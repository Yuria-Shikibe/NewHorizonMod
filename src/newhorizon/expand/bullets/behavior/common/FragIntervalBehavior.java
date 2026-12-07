package newhorizon.expand.bullets.behavior.common;

import arc.math.Mathf;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;

public class FragIntervalBehavior extends FragBehavior {
    public float interval = 10f;
    public int timerIndex = 5;
    public float chance = 0f;

    public FragIntervalBehavior() {
        targetMode = TargetMode.EVENT;
    }

    @Override
    public FragIntervalBehavior copy() {
        FragIntervalBehavior copy = new FragIntervalBehavior();
        copyFragConfig(copy);
        copy.interval = interval;
        copy.timerIndex = timerIndex;
        copy.chance = chance;
        return copy;
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (interval > 0f && b.timer.get(timerIndex, interval)) spawn(b);
        if (chance > 0f && Mathf.chanceDelta(chance)) spawn(b);
    }

    protected void spawn(Bullet b) {
        spawnFrags(b, b.x, b.y, b.rotation());
    }
}
