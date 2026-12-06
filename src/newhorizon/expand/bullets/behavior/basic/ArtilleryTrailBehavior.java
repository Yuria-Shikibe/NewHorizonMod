package newhorizon.expand.bullets.behavior.basic;

import newhorizon.expand.bullets.*;

import arc.graphics.Color;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;

public class ArtilleryTrailBehavior implements BulletBehavior {
    public float trailMult = 1f, trailSize = 4f;

    public ArtilleryTrailBehavior() {
    }

    public ArtilleryTrailBehavior(float trailMult, float trailSize) {
        this.trailMult = trailMult;
        this.trailSize = trailSize;
    }

    @Override
    public BulletBehavior copy() {
        return new ArtilleryTrailBehavior(trailMult, trailSize);
    }

    @Override
    public int order() {
        return 310;
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (!b.timer(0, (3f + b.fslope() * 2f) * trailMult)) return;

        Color color = type instanceof BasicBulletType basic ? basic.backColor : type.trailColor;
        type.trailEffect.at(b.x, b.y, type.trailRotation ? b.rotation() : b.fslope() * trailSize, color);
    }
}
