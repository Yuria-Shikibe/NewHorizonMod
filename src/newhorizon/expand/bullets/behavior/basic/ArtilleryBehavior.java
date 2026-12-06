package newhorizon.expand.bullets.behavior.basic;

import newhorizon.expand.bullets.*;

import arc.audio.Sound;
import arc.math.Interp;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import newhorizon.expand.bullets.BehaviorHolder;
import newhorizon.expand.bullets.BulletBehavior;

public class ArtilleryBehavior implements BulletBehavior {
    public boolean defaults = true;

    public boolean collides = false, collidesAir = false, collidesTiles = false;
    public boolean scaleLife = true;

    public float hitShake = 1f;
    public float shrinkX = 0.15f, shrinkY = 0.5f;
    public Interp shrinkInterp = Interp.slope;

    public Sound hitSound = Sounds.explosionArtillery;
    public Effect hitEffect = Fx.flakExplosion;
    public Effect shootEffect = Fx.shootBig;
    public Effect trailEffect = Fx.artilleryTrail;

    public float trailMult = 1f, trailSize = 4f;

    public static ArtilleryBehavior find(BulletType type) {
        if (type instanceof BehaviorHolder holder) return holder.findBehavior(ArtilleryBehavior.class);
        return null;
    }

    @Override
    public void attach(BulletType type) {
        if (!defaults) return;

        type.collides = collides;
        type.collidesAir = collidesAir;
        type.collidesTiles = collidesTiles;
        type.scaleLife = scaleLife;

        type.hitShake = hitShake;

        if (type instanceof BasicBulletType basic) {
            basic.shrinkX = shrinkX;
            basic.shrinkY = shrinkY;
            basic.shrinkInterp = shrinkInterp;
        }

        type.hitSound = hitSound;
        type.hitEffect = hitEffect;
        type.shootEffect = shootEffect;
        type.trailEffect = trailEffect;
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (b.timer(0, (3 + b.fslope() * 2f) * trailMult)) {
            BasicBulletType basic = type instanceof BasicBulletType bullet ? bullet : null;
            type.trailEffect.at(b.x, b.y, basic != null && basic.trailRotation ? b.rotation() : b.fslope() * trailSize, basic != null ? basic.backColor : type.hitColor);
        }
    }

    @Override
    public ArtilleryBehavior copy() {
        ArtilleryBehavior copy = new ArtilleryBehavior();
        copy.defaults = defaults;
        copy.collides = collides;
        copy.collidesAir = collidesAir;
        copy.collidesTiles = collidesTiles;
        copy.scaleLife = scaleLife;
        copy.hitShake = hitShake;
        copy.shrinkX = shrinkX;
        copy.shrinkY = shrinkY;
        copy.shrinkInterp = shrinkInterp;
        copy.hitSound = hitSound;
        copy.hitEffect = hitEffect;
        copy.shootEffect = shootEffect;
        copy.trailEffect = trailEffect;
        copy.trailMult = trailMult;
        copy.trailSize = trailSize;
        return copy;
    }
}
