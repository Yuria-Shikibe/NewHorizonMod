package newhorizon.expand.bullets.trail;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Trail;

public class VanillaTrailType extends TrailType {
    @Override
    public TrailType copy() {
        return copyBase(new VanillaTrailType());
    }

    @Override
    public State create(BulletType bulletType, Bullet b) {
        return new VanillaState(this, bulletType, b);
    }

    private static class VanillaState extends ArrayState {
        VanillaState(TrailType type, BulletType bulletType, Bullet b) {
            super(type, bulletType, b);
        }

        @Override
        public void update(Bullet b) {
            float interp = bulletType.trailInterp.apply(b.fin());
            float ox = offsetX(b), oy = offsetY(b);
            for (Trail trail : trails) {
                trail.update(b.x + ox, b.y + oy, interp);
            }
        }
    }
}
