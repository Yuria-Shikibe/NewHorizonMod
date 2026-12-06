package newhorizon.expand.bullets.trail;

import arc.math.Angles;
import arc.util.Time;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Trail;

public class HelixTrailType extends TrailType {
    public float helixRadius = 15f;
    public float helixSpeed = 4f;

    @Override
    public TrailType copy() {
        HelixTrailType copy = copyBase(new HelixTrailType());
        copy.helixRadius = helixRadius;
        copy.helixSpeed = helixSpeed;
        return copy;
    }

    @Override
    public State create(BulletType bulletType, Bullet b) {
        return new HelixState(this, bulletType, b);
    }

    private static class HelixState extends ArrayState {
        private final HelixTrailType helixType;

        HelixState(HelixTrailType type, BulletType bulletType, Bullet b) {
            super(type, bulletType, b);
            this.helixType = type;
        }

        @Override
        public void update(Bullet b) {
            float interp = bulletType.trailInterp.apply(b.fin());
            float ox = offsetX(b), oy = offsetY(b);
            for (int i = 0; i < trails.length; i++) {
                float angle = Time.time * helixType.helixSpeed + i * (360f / trails.length);
                trails[i].update(
                        b.x + ox + Angles.trnsx(angle, helixType.helixRadius),
                        b.y + oy + Angles.trnsy(angle, helixType.helixRadius),
                        interp
                );
            }
        }
    }
}
