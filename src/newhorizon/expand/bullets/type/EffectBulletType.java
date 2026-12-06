package newhorizon.expand.bullets.type;

import newhorizon.expand.bullets.*;

import newhorizon.expand.bullets.drawer.*;

import mindustry.content.Fx;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;

public class EffectBulletType extends BulletType {
    public BulletDrawer drawer;

    public EffectBulletType(float lifetime) {
        super();
        this.lifetime = lifetime;
        hittable = false;
        despawnEffect = hitEffect = shootEffect = smokeEffect = trailEffect = Fx.none;
        absorbable = collides = collidesAir = collidesGround = collidesTeam = collidesTiles = collideFloor = collideTerrain = false;
        hitSize = 0;
        speed = 0.0001f;
        drawSize = 120f;
    }

    @Override
    public void load() {
        super.load();
        if (drawer != null) drawer.load(this);
    }

    @Override
    public EffectBulletType copy() {
        EffectBulletType copy = (EffectBulletType) super.copy();
        copy.drawer = drawer == null ? null : drawer.copy();
        return copy;
    }

    @Override
    public void draw(Bullet b) {
        if (drawer != null) drawer.draw(this, b);
    }

    @Override
    public void drawLight(Bullet b) {
    }
}
