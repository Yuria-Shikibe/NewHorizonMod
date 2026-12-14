package newhorizon.expand.bullets.behavior.common;

import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import mindustry.entities.Effect;
import mindustry.entities.Lightning;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;

public class DelayedRadialDetonationBehavior implements BulletBehavior {
    public int count = 8;
    public float radiusScale = 1.25f;
    public float delayMin = 6f;
    public float delayMax = 24f;
    public float soundChance = 0.4f;

    public DelayedRadialDetonationBehavior() {
    }

    @Override
    public DelayedRadialDetonationBehavior copy() {
        DelayedRadialDetonationBehavior copy = new DelayedRadialDetonationBehavior();
        copy.count = count;
        copy.radiusScale = radiusScale;
        copy.delayMin = delayMin;
        copy.delayMax = delayMax;
        copy.soundChance = soundChance;
        return copy;
    }

    @Override
    public int order() {
        return 470;
    }

    @Override
    public void despawned(BulletType type, Bullet b) {
        float radius = type.splashDamageRadius;
        if (radius <= 0f) return;

        Angles.randLenVectors(b.id, count, radius / radiusScale, (x, y) -> {
            Vec2 position = new Vec2(b.x + x, b.y + y);
            Team team = b.team;
            float damageMultiplier = b.damageMultiplier();

            Time.run(Mathf.random(delayMin, delayMax) + Mathf.sqrt(x * x + y * y) / radius * 3f, () -> {
                if (Mathf.chanceDelta(soundChance)) type.hitSound.at(position.x, position.y, type.hitSoundPitch, type.hitSoundVolume);
                type.despawnSound.at(position);
                Effect.shake(type.hitShake, type.hitShake, position);

                for (int i = 0; i < type.lightning / 2; i++) {
                    Lightning.create(team, type.lightningColor, type.lightningDamage, position.x, position.y, Mathf.random(360f),
                            type.lightningLength + Mathf.random(type.lightningLengthRand));
                }

                type.hitEffect.at(position.x, position.y, 0f, type.hitColor);
                type.hitSound.at(position.x, position.y, type.hitSoundPitch, type.hitSoundVolume);

                if (type.fragBullet != null) {
                    for (int i = 0; i < type.fragBullets; i++) {
                        type.fragBullet.create(team.cores().firstOpt(), team, position.x, position.y, Mathf.random(360f),
                                Mathf.random(type.fragVelocityMin, type.fragVelocityMax),
                                Mathf.random(type.fragLifeMin, type.fragLifeMax));
                    }
                }

                if (!b.absorbed) {
                    mindustry.entities.Damage.damage(team, position.x, position.y, radius, type.splashDamage * damageMultiplier, type.collidesAir, type.collidesGround);

                    if (type.status != mindustry.content.StatusEffects.none) {
                        mindustry.entities.Damage.status(team, position.x, position.y, radius, type.status, type.statusDuration, type.collidesAir, type.collidesGround);
                    }
                }
            });
        });
    }
}
