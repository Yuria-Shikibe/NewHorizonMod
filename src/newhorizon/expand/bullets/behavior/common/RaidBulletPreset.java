package newhorizon.expand.bullets.behavior.common;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Sounds;
import newhorizon.content.NHBullets;
import newhorizon.expand.bullets.BehaviorHolder;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.drawer.TeamColorDrawer;
import newhorizon.expand.bullets.type.NHBasicBulletType;

public class RaidBulletPreset implements BulletBehavior {
    public static RaidBulletPreset find(BulletType type) {
        return type instanceof BehaviorHolder holder ? holder.findBehavior(RaidBulletPreset.class) : null;
    }

    public static RaidBulletPreset apply(NHBasicBulletType type) {
        RaidBulletPreset preset = new RaidBulletPreset();
        type.behavior(preset);
        type.behavior(new TeamColorFxBehavior() {{
            despawn = true;
            splashFromDamage = true;
            lightningTeamColor = false;
        }});
        type.behavior(new TeamColorTrailBehavior());
        type.behavior(new TeamColorDrawer());

        type.speed = 8f;
        type.lifetime = 120f;
        type.splashDamageRadius = 80f;
        type.splashDamagePierce = true;
        type.collides = false;
        type.collidesGround = true;
        type.collideFloor = true;
        type.collidesAir = true;
        type.hittable = true;
        type.reflectable = false;
        type.absorbable = true;
        type.despawnHit = true;
        type.trailLength = 14;
        type.trailChance = 0.075f;
        type.trailParam = 6f;
        type.drawSize = 120f;
        type.hitShake = type.despawnShake = 16f;
        type.shrinkX = type.shrinkY = 0f;
        type.height = 66f;
        type.width = 20f;
        type.lightOpacity = 0f;
        type.sprite = NHBullets.STRIKE;
        type.hitSound = Sounds.explosion;
        return preset;
    }

    public static NHBasicBulletType create() {
        NHBasicBulletType type = new NHBasicBulletType();
        apply(type);
        return type;
    }

    @Override
    public RaidBulletPreset copy() {
        return new RaidBulletPreset();
    }
}
