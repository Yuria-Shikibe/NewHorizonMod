package newhorizon.expand.bullets.behavior.point;

import newhorizon.expand.bullets.*;

import arc.func.Cons;
import arc.math.geom.Position;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Healthc;
import mindustry.gen.Hitboxc;
import mindustry.gen.Sounds;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.game.PosLightning;

public class PosLightningBehavior implements BulletBehavior {
    public int boltNum = 2;
    public float hitEffectRotation = 12f;
    public boolean suppressHit = true;
    public boolean pointTarget = false;
    public Cons<Position> hitModifier = p -> {
    };

    public PosLightningBehavior() {
    }

    public PosLightningBehavior(int boltNum) {
        this.boltNum = boltNum;
    }

    @Override
    public BulletBehavior copy() {
        PosLightningBehavior copy = new PosLightningBehavior(boltNum);
        copy.hitEffectRotation = hitEffectRotation;
        copy.suppressHit = suppressHit;
        copy.pointTarget = pointTarget;
        copy.hitModifier = hitModifier;
        return copy;
    }

    @Override
    public int order() {
        return 300;
    }

    @Override
    public void load(BulletType type) {
        type.speed = 0f;
        type.scaleLife = true;
        type.hitShake = 2f;
        type.hitSound = Sounds.shootArc;
        type.absorbable = false;
        type.keepVelocity = false;
        type.instantDisappear = true;
        type.collides = false;
        type.collidesAir = type.collidesGround = true;
        type.lightOpacity = 0f;
        type.lightRadius = 0f;
    }

    @Override
    public boolean preHit(BulletType type, Bullet b, float x, float y) {
        return suppressHit;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        if (pointTarget) {
            Position source = b.owner instanceof Position owner ? owner : b;
            PosLightning.createEffect(source, b, type.lightningColor, boltNum, PosLightning.WIDTH);
            Damage.collidePoint(b, b.team, type.hitEffect, b.x, b.y);
            hitModifier.get(b);
            return;
        }

        float length = b.lifetime * type.maxRange / type.lifetime;

        Healthc target = Damage.linecast(b, b.x, b.y, b.rotation(), length + 4f);

        if (target instanceof Hitboxc hit) {
            b.collision(hit, hit.x(), hit.y());
        } else if (target instanceof Building tile) {
            if (tile.collide(b)) {
                tile.collision(b);
                type.hit(b, tile.x, tile.y);
            }
        }

        PosLightning.createLength(b, b.team, b, length, b.rotation(), type.lightningColor, true, 0, 0, PosLightning.WIDTH, boltNum, p -> {
            type.hitEffect.at(p.getX(), p.getY(), hitEffectRotation, type.hitColor);
            Effect.shake(type.hitShake, type.hitShake, p);
        });
    }

    @Override
    public void despawned(BulletType type, Bullet b) {
        type.despawnEffect.at(b.x, b.y, b.rotation(), type.lightningColor);
    }
}
