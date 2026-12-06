package newhorizon.expand.bullets.trail;

import arc.util.Tmp;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Trail;

public class RailTrailType extends TrailType {
    public float railSpacing = 8f;

    @Override
    public TrailType copy() {
        RailTrailType copy = copyBase(new RailTrailType());
        copy.railSpacing = railSpacing;
        return copy;
    }

    @Override
    public State create(BulletType bulletType, Bullet b) {
        return new RailState(this, bulletType, b);
    }

    private static class RailState extends ArrayState {
        private final RailTrailType railType;

        RailState(RailTrailType type, BulletType bulletType, Bullet b) {
            super(type, bulletType, b);
            this.railType = type;
        }

        @Override
        public void update(Bullet b) {
            float interp = bulletType.trailInterp.apply(b.fin());
            float ox = offsetX(b), oy = offsetY(b);
            for (int i = 0; i < trails.length; i++) {
                Tmp.v1.trns(90f, ((trails.length - 1) * railType.railSpacing) / 2f - railType.railSpacing * i).rotate(b.rotation()).add(b.x + ox, b.y + oy);
                trails[i].update(Tmp.v1.x, Tmp.v1.y, interp);
            }
        }
    }
}
