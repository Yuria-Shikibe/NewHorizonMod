package newhorizon.expand.bullets.trail;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Angles;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.util.graphic.SmoothTrail;

public abstract class TrailType {
    public Color color;
    public float width = -1f;
    public float length = -1f;
    public int count = 1;
    public boolean teamColor;
    public boolean replaceVanilla = true;
    public float offsetX, offsetY;
    public Effect effect;
    public float chance = -1e-4f;
    public float interval = 0f;
    public float param = 2f;
    public boolean rotation = false;

    public boolean enabled(BulletType bulletType) {
        return true;
    }

    public boolean ownsTrailEffects() {
        return effect != null;
    }

    public Color resolveColor(BulletType bulletType, Bullet b) {
        if (teamColor) return b.team.color;
        return color != null ? color : bulletType.trailColor;
    }

    public float resolveWidth(BulletType bulletType) {
        return width >= 0f ? width : (bulletType.trailWidth > 0f ? bulletType.trailWidth : 2f);
    }

    public int resolveLength(BulletType bulletType) {
        float resolved = length >= 0f ? length : (bulletType.trailLength > 0f ? bulletType.trailLength : 16f);
        return Math.max(1, (int) resolved);
    }

    public abstract TrailType copy();

    public abstract State create(BulletType bulletType, Bullet b);

    protected <T extends TrailType> T copyBase(T copy) {
        copy.color = color;
        copy.width = width;
        copy.length = length;
        copy.count = count;
        copy.teamColor = teamColor;
        copy.replaceVanilla = replaceVanilla;
        copy.offsetX = offsetX;
        copy.offsetY = offsetY;
        copy.effect = effect;
        copy.chance = chance;
        copy.interval = interval;
        copy.param = param;
        copy.rotation = rotation;
        return copy;
    }

    public abstract static class State {
        protected final TrailType type;
        protected final BulletType bulletType;
        protected final Color color;
        protected final float width;
        protected final int length;
        protected final int count;
        private float effectIntervalCounter;

        protected State(TrailType type, BulletType bulletType, Bullet b) {
            this.type = type;
            this.bulletType = bulletType;
            this.count = Math.max(1, type.count);
            this.width = type.resolveWidth(bulletType);
            this.color = type.resolveColor(bulletType, b);
            this.length = type.resolveLength(bulletType);
        }

        public abstract void update(Bullet b);

        public abstract void draw(Bullet b);

        public void updateEffects(Bullet b) {
            if (type.effect == null) return;

            float ox = offsetX(b), oy = offsetY(b);
            float ex = b.x + ox, ey = b.y + oy;
            float angle = type.rotation ? b.rotation() : type.param;

            if (Mathf.chanceDelta(type.chance)) {
                type.effect.at(ex, ey, angle, color);
            }

            if (type.interval > 0f) {
                effectIntervalCounter += Time.delta;
                if (effectIntervalCounter >= type.interval) {
                    effectIntervalCounter -= type.interval;
                    type.effect.at(ex, ey, angle, color);
                }
            }
        }

        protected float offsetX(Bullet b) {
            return Angles.trnsx(b.rotation(), type.offsetX, type.offsetY);
        }

        protected float offsetY(Bullet b) {
            return Angles.trnsy(b.rotation(), type.offsetX, type.offsetY);
        }

        public void hit(Bullet b, float x, float y) {
        }

        public void removed(Bullet b) {
        }
    }

    abstract static class ArrayState extends State {
        protected final SmoothTrail[] trails;

        ArrayState(TrailType type, BulletType bulletType, Bullet b) {
            super(type, bulletType, b);
            trails = new SmoothTrail[count];
            for (int i = 0; i < count; i++) {
                trails[i] = new SmoothTrail(length);
            }
        }

        @Override
        public void draw(Bullet b) {
            float z = Draw.z();
            Draw.z(z - 0.0001f);
            for (SmoothTrail trail : trails) {
                trail.draw(color, width);
            }
            Draw.z(z);
        }

        @Override
        public void removed(Bullet b) {
            float ox = offsetX(b), oy = offsetY(b);
            for (SmoothTrail trail : trails) {
                if (trail.size() > 0) Fx.trailFade.at(b.x + ox, b.y + oy, width, color, trail.copy());
            }
        }
    }
}
