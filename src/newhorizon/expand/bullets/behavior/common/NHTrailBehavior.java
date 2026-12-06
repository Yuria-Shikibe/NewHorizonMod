package newhorizon.expand.bullets.behavior.common;

import newhorizon.expand.bullets.*;

import arc.Core;
import arc.func.Cons;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Interp;
import arc.math.Mathf;
import arc.util.Time;
import mindustry.Vars;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Layer;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.BulletDataBehavior;
import newhorizon.util.graphic.NHTrail;
import newhorizon.util.graphic.NHTrailPolyRenderer;
import newhorizon.util.graphic.TrailStyle;

public class NHTrailBehavior extends BulletDataBehavior {
    private static final Effect trailFade = new Effect(60f, 64f, e -> {
        if (!(e.data instanceof NHTrail trail)) return;
        e.lifetime = trail.style == null ? 18f : Math.max(trail.style.fadeLife, trail.style.smoke ? trail.style.smokeLife * 1.3f : 0f);
        float baseDissolve = trail.style == null ? 0.75f : trail.style.dissolve;
        NHTrailPolyRenderer.draw(trail, e.fout(Interp.pow2Out) * 0.45f, Mathf.lerp(baseDissolve, 1f, e.fin()));
    }).layer(Layer.bullet - 0.05f);

    public TrailStyle style;
    public Cons<TrailStyle> styleConfig;
    public float maxSpeedBonus;

    public NHTrailBehavior() {
    }

    public NHTrailBehavior(float maxSpeedBonus) {
        this.maxSpeedBonus = maxSpeedBonus;
    }

    public NHTrailBehavior configure(Cons<TrailStyle> config) {
        styleConfig = config;
        return this;
    }

    @Override
    public BulletBehavior copy() {
        NHTrailBehavior copy = new NHTrailBehavior(maxSpeedBonus);
        copy.style = style;
        copy.styleConfig = styleConfig;
        return copy;
    }

    @Override
    public int order() {
        return 410;
    }

    @Override
    public boolean replaceTrail() {
        return true;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        clear(b);

        TrailStyle trailStyle = style(type);
        type.drawSize = Math.max(type.drawSize, trailStyle.maxPoints * trailStyle.minStep * 2f + type.trailWidth * 4f);
    }

    @Override
    public void updateTrail(BulletType type, Bullet b) {
        if (Vars.headless || type.trailLength <= 0) return;

        NHTrail trail = get(b);
        if (trail == null) {
            trail = new NHTrail();
            trail.seed(b.id);
            trail.style = style(type);
            trail.color = type.trailColor;
            trail.maxPoints = trail.style.maxPoints;
            trail.minStep = trail.style.minStep;
            set(b, trail);
        }

        float width = type.trailWidth * type.trailInterp.apply(b.fin());
        if (type.trailSinMag != 0f) {
            width *= 1f + Mathf.absin(Time.time, type.trailSinScl, type.trailSinMag);
        }
        trail.update(b.x, b.y, width, Time.delta);
    }

    @Override
    public void drawTrail(BulletType type, Bullet b) {
        NHTrail trail = get(b);
        if (trail == null || trail.size() < 1) return;

        trail.setHead(b.x, b.y, type.trailWidth * type.trailInterp.apply(b.fin()));

        float z = Draw.z();
        Draw.z(z - 0.001f);
        NHTrailPolyRenderer.draw(trail);
        Draw.z(z);
    }

    @Override
    public void removed(BulletType type, Bullet b) {
        NHTrail trail = get(b);
        if (trail != null && trail.size() > 0) {
            Color color = trail.color == null ? type.trailColor : trail.color;
            trailFade.at(b.x, b.y, b.rotation(), color, trail);
        }
        clear(b);
    }

    private TrailStyle style(BulletType type) {
        if (style == null) {
            TrailStyle result = new TrailStyle();
            result.maxPoints = Mathf.clamp(type.trailLength * 5, 32, 96);
            float maxSpeed = Math.max(1f, type.speed + Math.max(0f, maxSpeedBonus));
            result.minStep = Mathf.clamp(maxSpeed * 0.25f, 1.5f, 10f);
            result.fadeLife = Mathf.clamp(type.trailLength * 0.5f, 8f, 16f);
            result.dissolve = 0.65f;
            result.tailSpread = 2.6f;
            result.widthScale = 5f;
            result.alphaPow = 0.8f;
            result.flowSpeed = 0.8f;
            result.turbulence = 0.9f;
            result.strandStrength = 0.6f;
            result.noiseWorldScale = 0.22f;
            result.strandWorldScale = 0.45f;
            result.edgeWorldScale = 0.14f;
            result.coreColor = Color.white;
            if (styleConfig != null) {
                styleConfig.get(result);
            }
            style = result;
        }
        return style;
    }
}
