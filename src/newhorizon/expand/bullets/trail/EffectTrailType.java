package newhorizon.expand.bullets.trail;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;

public class EffectTrailType extends TrailType {
    public EffectTrailType() {
        replaceVanilla = false;
    }

    @Override
    public TrailType copy() {
        return copyBase(new EffectTrailType());
    }

    @Override
    public State create(BulletType bulletType, Bullet b) {
        return new EffectState(this, bulletType, b);
    }

    private static class EffectState extends State {
        EffectState(TrailType type, BulletType bulletType, Bullet b) {
            super(type, bulletType, b);
        }

        @Override
        public void update(Bullet b) {
        }

        @Override
        public void draw(Bullet b) {
        }
    }
}
