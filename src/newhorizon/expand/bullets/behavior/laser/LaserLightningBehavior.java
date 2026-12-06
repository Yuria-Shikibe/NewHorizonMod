package newhorizon.expand.bullets.behavior.laser;

import newhorizon.expand.bullets.*;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.game.PosLightning;

public class LaserLightningBehavior implements BulletBehavior {
    public boolean drawLightning = false;
    public int boltNum = 2;
    public float liWidth = PosLightning.WIDTH - 1f;

    public LaserLightningBehavior() {
    }

    public LaserLightningBehavior(boolean drawLightning) {
        this.drawLightning = drawLightning;
    }

    @Override
    public BulletBehavior copy() {
        LaserLightningBehavior copy = new LaserLightningBehavior(drawLightning);
        copy.boltNum = boltNum;
        copy.liWidth = liWidth;
        return copy;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        if (drawLightning) {
            PosLightning.createEffect(b, b.fdata * 0.95f, b.rotation(), type.hitColor, boltNum, liWidth);
        }
    }
}
