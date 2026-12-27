package newhorizon.expand.bullets.config;

import mindustry.entities.bullet.BulletType;
import newhorizon.expand.bullets.BulletBehavior;

public abstract class BulletConfig implements BulletBehavior {
    @Override
    public final void attach(BulletType type) {
        apply(type);
    }

    public abstract void apply(BulletType type);

    @Override
    public BulletConfig copy() {
        return this;
    }
}
