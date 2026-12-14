package newhorizon.expand.bullets.behavior.common;

import arc.audio.Sound;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Lightning;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import mindustry.gen.Unit;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.game.PosLightning;

public class TeamColorFxBehavior implements BulletBehavior {
    public boolean replaceVanillaHit = true;
    public boolean markHit = false;
    public boolean healOwner = false;
    public float healAmount = 0f;
    public float healDamageFactor = 0f;
    public float maxOwnerHealth = 0.99f;
    public Effect healEffect = mindustry.content.Fx.none;
    public float posLightningChance = 0f;
    public boolean lightningTeamColor = true;
    public boolean splashFromDamage = false;

    public boolean despawn = false;
    public Effect despawnEffect;
    public Sound despawnSound;
    public boolean playDespawnSound = false;

    public TeamColorFxBehavior() {
    }

    @Override
    public TeamColorFxBehavior copy() {
        TeamColorFxBehavior copy = new TeamColorFxBehavior();
        copy.replaceVanillaHit = replaceVanillaHit;
        copy.markHit = markHit;
        copy.healOwner = healOwner;
        copy.healAmount = healAmount;
        copy.healDamageFactor = healDamageFactor;
        copy.maxOwnerHealth = maxOwnerHealth;
        copy.healEffect = healEffect;
        copy.posLightningChance = posLightningChance;
        copy.lightningTeamColor = lightningTeamColor;
        copy.splashFromDamage = splashFromDamage;
        copy.despawn = despawn;
        copy.despawnEffect = despawnEffect;
        copy.despawnSound = despawnSound;
        copy.playDespawnSound = playDespawnSound;
        return copy;
    }

    @Override
    public int order() {
        return 270;
    }

    @Override
    public boolean replaceDespawn() {
        return despawn;
    }

    @Override
    public boolean preHit(BulletType type, Bullet b, float x, float y) {
        return replaceVanillaHit;
    }

    @Override
    public void hit(BulletType type, Bullet b, float x, float y) {
        if (markHit) b.hit = true;

        type.hitEffect.at(x, y, b.rotation(), b.team.color);
        type.hitSound.at(x, y, type.hitSoundPitch, type.hitSoundVolume);
        Effect.shake(type.hitShake, type.hitShake, b);

        if (type.fragOnHit) type.createFrags(b, x, y);
        type.createPuddles(b, x, y);
        type.createIncend(b, x, y);
        type.createUnits(b, x, y);

        if (type.suppressionRange > 0f) {
            Damage.applySuppression(b.team, b.x, b.y, type.suppressionRange, type.suppressionDuration, 0f, type.suppressionEffectChance, new Vec2(b.x, b.y));
        }

        if (splashFromDamage) {
            if (type.splashDamageRadius > 0f && !b.absorbed) {
                Damage.damage(b.team, x, y, type.splashDamageRadius, b.damage * b.damageMultiplier(),
                        type.splashDamagePierce, type.collidesAir, type.collidesGround, type.scaledSplashDamage, b);
            }
        } else {
            type.createSplashDamage(b, x, y);
        }

        Color lightningColor = lightningTeamColor ? b.team.color : type.lightningColor;
        for (int i = 0; i < type.lightning; i++) {
            Lightning.create(b, lightningColor, type.lightningDamage < 0f ? type.damage : type.lightningDamage,
                    b.x, b.y, b.rotation() + Mathf.range(type.lightningCone / 2f) + type.lightningAngle,
                    type.lightningLength + Mathf.random(type.lightningLengthRand));
        }

        if (posLightningChance > 0f && !Vars.headless && Mathf.chanceDelta(posLightningChance)) {
            PosLightning.createEffect(b, Tmp.v1.set(x, y), b.team.color, 1, 2.2f);
        }

        if (!healOwner || !(b.owner instanceof Unit unit)) return;
        if (unit.dead || !unit.isAdded() || unit.healthf() > maxOwnerHealth) return;

        float amount = healAmount + b.damage * healDamageFactor;
        if (amount <= 0f) return;

        if (healEffect != null && healEffect != mindustry.content.Fx.none) {
            healEffect.at(b.x, b.y, Mathf.random(12f, 20f), b.team.color, unit);
        }
        unit.heal(amount);
    }

    @Override
    public void despawned(BulletType type, Bullet b) {
        if (!despawn) return;

        if (type.despawnHit) {
            type.hit(b);
        } else {
            type.createUnits(b, b.x, b.y);
        }

        if (!type.fragOnHit) {
            type.createFrags(b, b.x, b.y);
        }

        Effect effect = despawnEffect != null ? despawnEffect : type.despawnEffect;
        if (effect != null && effect != mindustry.content.Fx.none) {
            effect.at(b.x, b.y, b.rotation(), b.team.color);
        }

        if (playDespawnSound) {
            Sound sound = despawnSound != null ? despawnSound : type.despawnSound;
            if (sound != null && sound != Sounds.none) sound.at(b);
        }

        Effect.shake(type.despawnShake, type.despawnShake, b);
    }
}
