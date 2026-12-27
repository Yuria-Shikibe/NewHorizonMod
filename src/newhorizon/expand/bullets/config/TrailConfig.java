package newhorizon.expand.bullets.config;

import arc.graphics.Color;
import arc.math.Interp;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.graphics.Pal;

public class TrailConfig extends BulletConfig {
    public Color trailColor = Pal.missileYellowBack;
    public float trailChance = -1e-4f;
    public float trailInterval = 0f;
    public float trailMinVelocity = 0f;
    public Effect trailEffect = Fx.missileTrail;
    public float trailSpread = 0f;
    public float trailParam = 2f;
    public boolean trailRotation = false;
    public Interp trailInterp = Interp.one;
    public int trailLength = -1;
    public float trailWidth = 2f;
    public float trailSinMag = 0f;
    public float trailSinScl = 3f;

    public TrailConfig() {
    }

    public TrailConfig(int trailLength, float trailWidth) {
        this.trailLength = trailLength;
        this.trailWidth = trailWidth;
    }

    public TrailConfig(int trailLength, float trailWidth, Color trailColor) {
        this.trailLength = trailLength;
        this.trailWidth = trailWidth;
        this.trailColor = trailColor;
    }

    @Override
    public void apply(BulletType type) {
        type.trailColor = trailColor;
        type.trailChance = trailChance;
        type.trailInterval = trailInterval;
        type.trailMinVelocity = trailMinVelocity;
        type.trailEffect = trailEffect;
        type.trailSpread = trailSpread;
        type.trailParam = trailParam;
        type.trailRotation = trailRotation;
        type.trailInterp = trailInterp;
        type.trailLength = trailLength;
        type.trailWidth = trailWidth;
        type.trailSinMag = trailSinMag;
        type.trailSinScl = trailSinScl;
    }
}
