package newhorizon.expand.bullets.config;

import mindustry.entities.bullet.BulletType;

public class CollideConfig extends BulletConfig {
    public boolean collides = true;
    public boolean collidesAir = true;
    public boolean collidesGround = true;
    public boolean collidesTiles = true;
    public boolean collidesTeam = false;
    public boolean collideFloor = false;
    public boolean collideTerrain = false;
    public boolean hitUnder = false;
    public boolean underwater = false;
    public boolean hittable = true;
    public boolean absorbable = true;
    public boolean reflectable = true;
    public boolean laserAbsorb = true;
    public boolean laserBullet = false;
    public boolean despawnHit = false;

    public CollideConfig() {
    }

    public CollideConfig(boolean collides, boolean collidesAir, boolean collidesGround, boolean collidesTiles) {
        this.collides = collides;
        this.collidesAir = collidesAir;
        this.collidesGround = collidesGround;
        this.collidesTiles = collidesTiles;
    }

    @Override
    public void apply(BulletType type) {
        type.collides = collides;
        type.collidesAir = collidesAir;
        type.collidesGround = collidesGround;
        type.collidesTiles = collidesTiles;
        type.collidesTeam = collidesTeam;
        type.collideFloor = collideFloor;
        type.collideTerrain = collideTerrain;
        type.hitUnder = hitUnder;
        type.underwater = underwater;
        type.hittable = hittable;
        type.absorbable = absorbable;
        type.reflectable = reflectable;
        type.laserAbsorb = laserAbsorb;
        type.laserBullet = laserBullet;
        type.despawnHit = despawnHit;
    }
}
