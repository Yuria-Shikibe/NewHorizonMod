package newhorizon.expand.bullets.behavior.laser;

import arc.math.Angles;
import arc.math.geom.Vec2;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.LaserBulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;

public class RailBehavior implements BulletBehavior {
    public Effect pierceEffect = Fx.hitBulletSmall, pointEffect = Fx.none, lineEffect = Fx.none;
    public Effect endEffect = Fx.none;
    public float pointEffectSpace = 20f;

    public RailBehavior() {
    }

    @Override
    public RailBehavior copy() {
        RailBehavior copy = new RailBehavior();
        copy.pierceEffect = pierceEffect;
        copy.pointEffect = pointEffect;
        copy.lineEffect = lineEffect;
        copy.endEffect = endEffect;
        copy.pointEffectSpace = pointEffectSpace;
        return copy;
    }

    @Override
    public void attach(BulletType type) {
        type.speed = 0f;
        type.pierceBuilding = true;
        type.pierce = true;
        type.reflectable = false;
        type.hitEffect = Fx.none;
        type.despawnEffect = Fx.none;
        type.collides = false;
        type.keepVelocity = false;
        type.lifetime = 1f;
        type.delayFrags = true;
        type.hittable = true;
        type.absorbable = true;
        type.removeAfterPierce = true;
        type.impact = false;
        type.shootEffect = Fx.shootSmall;
        type.smokeEffect = Fx.shootSmallSmoke;
    }

    @Override
    public boolean replaceInit() {
        return true;
    }

    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public boolean replaceTestCollision() {
        return true;
    }

    @Override
    public boolean testCollision(BulletType type, Bullet bullet, Building tile) {
        return bullet.team != tile.team;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        if (!(type instanceof LaserBulletType laser)) return;

        b.fdata = laser.length;
        Damage.collideLine(b, b.team, b.x, b.y, b.rotation(), laser.length, false, false, type.pierceCap);
        float resultLen = b.fdata;

        Vec2 nor = Tmp.v1.trns(b.rotation(), 1f).nor();
        if (pointEffect != Fx.none) {
            for (float i = 0; i <= resultLen; i += pointEffectSpace) {
                pointEffect.at(b.x + nor.x * i, b.y + nor.y * i, b.rotation(), type.trailColor);
            }
        }

        boolean any = b.collided.size > 0;

        if (!any && endEffect != Fx.none) {
            endEffect.at(b.x + nor.x * resultLen, b.y + nor.y * resultLen, b.rotation(), type.hitColor);
        }

        if (lineEffect != Fx.none) {
            lineEffect.at(b.x, b.y, b.rotation(), type.hitColor, new Vec2(b.x, b.y).mulAdd(nor, resultLen));
        }
    }

    @Override
    public boolean handlePierce(BulletType type, Bullet b, float initialHealth, float x, float y) {
        float sub = Math.max(initialHealth * type.pierceDamageFactor, 0);

        float dist = Math.max(Angles.trnsx(-b.rotation(), x - b.x, y - b.y), 0f);
        x = b.x + Angles.trnsx(b.rotation(), dist);
        y = b.y + Angles.trnsy(b.rotation(), dist);

        if (b.damage <= 0) {
            b.fdata = Math.min(b.fdata, b.dst(x, y));
            return true;
        }

        if (b.damage > 0) {
            pierceEffect.at(x, y, b.rotation());
        }

        b.damage -= Math.min(b.damage, sub);

        if (b.damage <= 0f) {
            b.fdata = Math.min(b.fdata, b.dst(x, y));
        }
        return true;
    }
}
