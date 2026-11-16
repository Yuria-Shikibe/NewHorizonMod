package newhorizon.expand.bullets;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Interp;
import arc.math.Mathf;
import arc.struct.FloatSeq;
import arc.util.Time;
import mindustry.Vars;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.gen.Bullet;
import newhorizon.content.NHFx;
import newhorizon.util.graphic.NHTrail;
import newhorizon.util.graphic.NHTrailPolyRenderer;
import newhorizon.util.graphic.TrailStyle;

public class AccelBulletType extends BasicBulletType {
    public float velocityBegin = 0.1f;
    public float velocityIncrease = 0;
    public float accelerateBegin = 0.1f;
    public float accelerateEnd = 0.6f;

    public Interp accelInterp = Interp.linear;

    public boolean advancedTrail = true;
    protected TrailStyle advancedTrailStyle;

    public AccelBulletType() {
        super();
    }

    public AccelBulletType(float speed, float damage, String bulletSprite) {
        super(speed, damage, bulletSprite);
    }

    public AccelBulletType(float speed, float damage) {
        this(speed, damage, "bullet");
    }

    public AccelBulletType(float damage, String bulletSprite) {
        super(1, damage, bulletSprite);
    }

    public void disableAccel() {
        accelerateBegin = 10;
    }

    public TrailStyle advancedTrailStyle() {
        if (advancedTrailStyle == null) {
            TrailStyle style = new TrailStyle();
            style.maxPoints = Mathf.clamp(trailLength * 5, 32, 96);
            float maxSpeed = Math.max(1f, speed + Math.max(0f, velocityIncrease));
            style.minStep = Mathf.clamp(maxSpeed * 0.25f, 1.5f, 10f);
            style.fadeLife = Mathf.clamp(trailLength * 0.5f, 8f, 16f);
            style.dissolve = 0.65f;
            style.tailSpread = 2.6f;
            style.widthScale = 5f;
            style.alphaPow = 0.8f;
            style.flowSpeed = 0.8f;
            style.turbulence = 0.9f;
            style.strandStrength = 0.6f;
            style.noiseWorldScale = 0.22f;
            style.strandWorldScale = 0.45f;
            style.edgeWorldScale = 0.14f;
            style.coreColor = Color.white;
            advancedTrailStyle = style;
        }
        return advancedTrailStyle;
    }

    @Override
    public void init() {
        super.init();

        if (advancedTrail && trailLength > 0) {
            TrailStyle style = advancedTrailStyle();
            drawSize = Math.max(drawSize, style.maxPoints * style.minStep * 2f + trailWidth * 4f);
        }
    }

    @Override
    protected float calculateRange() {
        if (velocityBegin < 0) velocityBegin = speed;

        boolean computeRange = rangeOverride < 0;
        float cal = 0;

        FloatSeq speeds = new FloatSeq();
        for (float i = 0; i <= 1; i += 0.05f) {
            float s = velocityBegin + accelInterp.apply(Mathf.curve(i, accelerateBegin, accelerateEnd)) * velocityIncrease;
            speeds.add(s);
            if (computeRange) cal += s * lifetime * 0.05f;
        }
        speed = speeds.sum() / speeds.size;

        if (computeRange) cal += 1;

        return cal;
    }

    @Override
    public void update(Bullet b) {
        if (accelerateBegin < 1)
            b.vel.setLength((velocityBegin + accelInterp.apply(Mathf.curve(b.fin(), accelerateBegin, accelerateEnd)) * velocityIncrease));
        super.update(b);
    }

    @Override
    public void updateTrail(Bullet b) {
        if (!advancedTrail) {
            super.updateTrail(b);
            return;
        }

        if (Vars.headless || trailLength <= 0) return;

        NHTrail trail;
        if (b.data instanceof NHTrail existing) {
            trail = existing;
        } else {
            trail = new NHTrail();
            trail.seed(b.id);
            trail.style = advancedTrailStyle();
            trail.color = trailColor;
            trail.maxPoints = trail.style.maxPoints;
            trail.minStep = trail.style.minStep;
            b.data = trail;
        }

        float width = trailWidth * trailInterp.apply(b.fin());
        if (trailSinMag != 0f) width *= 1f + Mathf.absin(Time.time, trailSinScl, trailSinMag);
        trail.update(b.x, b.y, width, Time.delta);
    }

    @Override
    public void drawTrail(Bullet b) {
        if (!advancedTrail) {
            super.drawTrail(b);
            return;
        }

        if (b.data instanceof NHTrail trail && trail.size() >= 1) {
            trail.setHead(b.x, b.y, trailWidth * trailInterp.apply(b.fin()));

            float z = Draw.z();
            Draw.z(z - 0.001f);
            NHTrailPolyRenderer.draw(trail);
            Draw.z(z);
        }
    }

    @Override
    public void removed(Bullet b) {
        if (advancedTrail && b.data instanceof NHTrail trail && trail.size() >= 1) {
            Color color = trail.color == null ? trailColor : trail.color;
            NHFx.trailFadeAdvanced.at(b.x, b.y, b.rotation(), color, trail);
            b.data = null;
        }

        super.removed(b);
    }
}
