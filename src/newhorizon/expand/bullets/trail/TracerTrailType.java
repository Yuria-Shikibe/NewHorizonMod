package newhorizon.expand.bullets.trail;

import arc.math.Mathf;
import arc.util.Time;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Trail;

public class TracerTrailType extends TrailType {
    public float randRange = 8f;
    public float updateSpacing = 1f;

    @Override
    public TrailType copy() {
        TracerTrailType copy = copyBase(new TracerTrailType());
        copy.randRange = randRange;
        copy.updateSpacing = updateSpacing;
        return copy;
    }

    @Override
    public State create(BulletType bulletType, Bullet b) {
        return new TracerState(this, bulletType, b);
    }

    private static class TracerState extends ArrayState {
        private final TracerTrailType tracerType;
        private float counter;

        TracerState(TracerTrailType type, BulletType bulletType, Bullet b) {
            super(type, bulletType, b);
            this.tracerType = type;
        }

        @Override
        public void update(Bullet b) {
            counter += Time.delta;
            if (counter < tracerType.updateSpacing) return;
            counter -= tracerType.updateSpacing;

            float interp = bulletType.trailInterp.apply(b.fin());
            float ox = offsetX(b), oy = offsetY(b);
            for (Trail trail : trails) {
                trail.update(
                        b.x + ox + Mathf.range(tracerType.randRange),
                        b.y + oy + Mathf.range(tracerType.randRange),
                        interp
                );
            }
        }
    }
}
