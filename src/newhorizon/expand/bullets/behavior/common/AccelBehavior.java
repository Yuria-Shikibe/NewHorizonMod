package newhorizon.expand.bullets.behavior.common;

import newhorizon.expand.bullets.*;

import arc.math.Interp;
import arc.math.Mathf;
import arc.struct.FloatSeq;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BehaviorHolder;
import newhorizon.expand.bullets.BulletBehavior;

public class AccelBehavior implements BulletBehavior {
    public float velocityBegin = 0.1f;
    public float velocityIncrease = 0f;
    public float accelerateBegin = 0.1f;
    public float accelerateEnd = 0.6f;
    public Interp accelInterp = Interp.linear;

    public AccelBehavior() {
    }

    public AccelBehavior(float velocityBegin, float velocityIncrease) {
        this(velocityBegin, velocityIncrease, 0.1f, 0.6f);
    }

    public AccelBehavior(float velocityBegin, float velocityIncrease, float accelerateBegin, float accelerateEnd) {
        this.velocityBegin = velocityBegin;
        this.velocityIncrease = velocityIncrease;
        this.accelerateBegin = accelerateBegin;
        this.accelerateEnd = accelerateEnd;
    }

    public AccelBehavior(float velocityBegin, float velocityIncrease, float accelerateBegin, float accelerateEnd, Interp accelInterp) {
        this(velocityBegin, velocityIncrease, accelerateBegin, accelerateEnd);
        this.accelInterp = accelInterp;
    }

    public static AccelBehavior find(BulletType type) {
        if (type instanceof BehaviorHolder holder) return holder.findBehavior(AccelBehavior.class);
        return null;
    }

    public AccelBehavior disableAccel() {
        accelerateBegin = 10f;
        return this;
    }

    @Override
    public BulletBehavior copy() {
        return new AccelBehavior(velocityBegin, velocityIncrease, accelerateBegin, accelerateEnd, accelInterp);
    }

    @Override
    public int order() {
        return 100;
    }

    @Override
    public void preUpdate(BulletType type, Bullet b) {
        if (accelerateBegin < 1f) {
            b.vel.setLength(velocityBegin + accelInterp.apply(Mathf.curve(b.fin(), accelerateBegin, accelerateEnd)) * velocityIncrease);
        }
    }

    @Override
    public float calculateRange(BulletType type) {
        if (velocityBegin < 0f) velocityBegin = type.speed;

        boolean computeRange = type.rangeOverride < 0f;
        float result = 0f;

        FloatSeq speeds = new FloatSeq();
        for (float i = 0f; i <= 1f; i += 0.05f) {
            float speed = velocityBegin + accelInterp.apply(Mathf.curve(i, accelerateBegin, accelerateEnd)) * velocityIncrease;
            speeds.add(speed);
            if (computeRange) result += speed * type.lifetime * 0.05f;
        }
        type.speed = speeds.sum() / speeds.size;

        if (computeRange) result += 1f;

        return result;
    }
}
