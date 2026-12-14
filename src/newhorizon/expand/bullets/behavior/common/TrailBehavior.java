
package newhorizon.expand.bullets.behavior.common;

import arc.struct.Seq;
import mindustry.Vars;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.BulletDataBehavior;
import newhorizon.expand.bullets.trail.*;

public class TrailBehavior extends BulletDataBehavior {
    public final Seq<TrailType> trails = new Seq<>();
    public boolean replaceVanilla = true;
    private BulletType bulletType;

    public TrailBehavior() {
    }

    public TrailBehavior(TrailType... types) {
        add(types);
    }

    public TrailBehavior add(TrailType... types) {
        for (TrailType type : types) {
            if (type != null) trails.add(type);
        }
        return this;
    }

    public VanillaTrailType vanilla() {
        VanillaTrailType type = new VanillaTrailType();
        trails.add(type);
        return type;
    }

    public EffectTrailType effect() {
        EffectTrailType type = new EffectTrailType();
        trails.add(type);
        return type;
    }


    public TracerTrailType tracer() {
        TracerTrailType type = new TracerTrailType();
        trails.add(type);
        return type;
    }

    public RailTrailType rail() {
        RailTrailType type = new RailTrailType();
        trails.add(type);
        return type;
    }

    public HelixTrailType helix() {
        HelixTrailType type = new HelixTrailType();
        trails.add(type);
        return type;
    }

    @Override
    public BulletBehavior copy() {
        TrailBehavior copy = new TrailBehavior();
        copy.replaceVanilla = replaceVanilla;
        for (TrailType type : trails) copy.trails.add(type.copy());
        return copy;
    }

    @Override
    public int order() {
        return 415;
    }

    @Override
    public void load(BulletType type) {
        bulletType = type;
    }

    @Override
    public boolean replaceTrail() {
        if (!replaceVanilla) return false;
        for (TrailType type : trails) {
            if (type.enabled(bulletType) && type.replaceVanilla) return true;
        }
        return false;
    }

    @Override
    public boolean replaceTrailEffects() {
        if (!replaceVanilla) return false;
        for (TrailType type : trails) {
            if (type.enabled(bulletType) && type.ownsTrailEffects()) return true;
        }
        return false;
    }

    @Override
    public boolean replaceRemoved() {
        return replaceVanilla;
    }

    @Override
    public void init(BulletType bulletType, Bullet b) {
        clear(b);
        if (Vars.headless || trails.isEmpty()) return;

        TrailType.State[] states = new TrailType.State[trails.size];
        for (int i = 0; i < states.length; i++) {
            TrailType type = trails.get(i);
            if (type.enabled(bulletType)) states[i] = type.create(bulletType, b);
        }
        set(b, states);
    }

    @Override
    public void updateTrail(BulletType bulletType, Bullet b) {
        Object data = get(b);
        if (!(data instanceof TrailType.State[] states)) return;
        for (TrailType.State state : states) {
            if (state != null) state.update(b);
        }
        for (TrailType.State state : states) {
            if (state != null) state.updateEffects(b);
        }
    }

    @Override
    public void drawTrail(BulletType bulletType, Bullet b) {
        Object data = get(b);
        if (!(data instanceof TrailType.State[] states)) return;
        for (TrailType.State state : states) {
            if (state != null) state.draw(b);
        }
    }

    @Override
    public void hit(BulletType bulletType, Bullet b, float x, float y) {
        Object data = get(b);
        if (!(data instanceof TrailType.State[] states)) return;
        for (TrailType.State state : states) {
            if (state != null) state.hit(b, x, y);
        }
    }

    @Override
    public void removed(BulletType bulletType, Bullet b) {
        Object data = get(b);
        if (data instanceof TrailType.State[] states) {
            for (TrailType.State state : states) {
                if (state != null) state.removed(b);
            }
        }

        if (b.frags == 0 && bulletType.fragOnDespawn && bulletType.fragBullet != null) {
            bulletType.createFrags(b, b.x, b.y);
        }

        clear(b);
    }
}
