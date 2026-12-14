package newhorizon.expand.bullets.behavior.common;

import arc.graphics.Color;
import arc.math.Mathf;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.NHSetting;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.func.NHFunc;

public class AmbientLightningBehavior implements BulletBehavior {
    public int timerId = 1;
    public float interval = 6f;
    public int count = 2;
    public float angleRange = 360f;
    public float lengthMin = 7f;
    public float lengthMax = 12f;
    public float chance = 0.5f;
    public boolean detailsOnly = true;
    public Color color;

    public AmbientLightningBehavior() {
    }

    public AmbientLightningBehavior(float lengthMin, float lengthMax) {
        this.lengthMin = lengthMin;
        this.lengthMax = lengthMax;
    }

    @Override
    public BulletBehavior copy() {
        AmbientLightningBehavior copy = new AmbientLightningBehavior(lengthMin, lengthMax);
        copy.timerId = timerId;
        copy.interval = interval;
        copy.count = count;
        copy.angleRange = angleRange;
        copy.chance = chance;
        copy.detailsOnly = detailsOnly;
        copy.color = color;
        return copy;
    }

    @Override
    public int order() {
        return 200;
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (detailsOnly && !NHSetting.enableDetails()) return;
        if (!b.timer(timerId, interval)) return;

        Color resolved = color != null ? color : type instanceof BasicBulletType basic ? basic.backColor : type.hitColor;
        for (int i = 0; i < count; i++) {
            NHFunc.randFadeLightningEffect(b.x, b.y, Mathf.random(angleRange), Mathf.random(lengthMin, lengthMax), resolved, Mathf.chance(chance));
        }
    }
}
