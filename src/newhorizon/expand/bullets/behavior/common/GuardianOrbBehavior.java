package newhorizon.expand.bullets.behavior.common;

import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Lightning;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.NHSetting;
import newhorizon.content.FxPresets;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.game.PosLightning;

public class GuardianOrbBehavior implements BulletBehavior {
    public LightningLinkerPreset preset;

    public GuardianOrbBehavior() {
    }

    public GuardianOrbBehavior(LightningLinkerPreset preset) {
        this.preset = preset;
    }

    @Override
    public GuardianOrbBehavior copy() {
        return new GuardianOrbBehavior(preset == null ? null : preset.copy());
    }

    @Override
    public int order() {
        return 300;
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (preset == null) return;

        Effect.shake(type.hitShake, type.hitShake, b);

        if (b.timer(5, preset.hitSpacing)) {
            preset.slopeEffect.at(b.x + Mathf.range(preset.size / 4f), b.y + Mathf.range(preset.size / 4f), Mathf.random(2f, 4f), b.team.color);
            preset.spreadEffect.at(b.x, b.y, b.team.color);
            PosLightning.createRange(
                    b, type.collidesAir, type.collidesGround, b, b.team, preset.linkRange, preset.maxHit, b.team.color,
                    Mathf.chanceDelta(preset.randomLightningChance), type.lightningDamage, type.lightningLength,
                    PosLightning.WIDTH, preset.boltNum, p -> preset.liHitEffect.at(p.getX(), p.getY(), b.team.color));
        }

        if (Mathf.chanceDelta(0.1f)) {
            preset.slopeEffect.at(b.x + Mathf.range(preset.size / 4f), b.y + Mathf.range(preset.size / 4f), Mathf.random(2f, 4f), b.team.color);
            preset.spreadEffect.at(b.x, b.y, b.team.color);
        }

        if (preset.randomGenerateRange > 0f && Mathf.chance(Time.delta * preset.randomGenerateChance) && b.lifetime - b.time > PosLightning.lifetime) {
            PosLightning.createRandomRange(
                    b, b.team, b, preset.randomGenerateRange, ((BasicBulletType) type).backColor, Mathf.chanceDelta(preset.randomLightningChance),
                    0, 0, preset.boltWidth, preset.boltNum, preset.randomLightningNum, hitPos -> {
                        preset.randomGenerateSound.at(hitPos, Mathf.random(0.9f, 1.1f));
                        Damage.damage(b.team, hitPos.getX(), hitPos.getY(), type.splashDamageRadius / 8f,
                                type.splashDamage * b.damageMultiplier() / 8f, type.collidesAir, type.collidesGround);
                        FxPresets.lightningHitLarge.at(hitPos.getX(), hitPos.getY(), b.team.color);
                        preset.hitModifier.get(hitPos);
                    });
        }

        if (Mathf.chanceDelta(preset.effectLightningChance) && b.lifetime - b.time > PosLightning.lifetime && NHSetting.enableDetails()) {
            for (int i = 0; i < preset.effectLingtning; i++) {
                Vec2 v = LightningLinkerPreset.randVec.rnd(preset.effectLightningLength + Mathf.random(preset.effectLightningLengthRand)).add(b)
                        .add(Tmp.v1.set(b.vel).scl(PosLightning.lifetime / 2f));
                PosLightning.createEffect(b, v, b.team.color, 1, preset.boltWidth);
                FxPresets.lightningHitSmall.at(v.x, v.y, 20f, b.team.color);
            }
        }
    }

    @Override
    public void despawned(BulletType type, Bullet b) {
        if (preset == null) return;

        PosLightning.createRandomRange(
                b, b.team, b, preset.randomGenerateRange, b.team.color, Mathf.chanceDelta(preset.randomLightningChance),
                0, 0, preset.boltWidth, preset.boltNum, preset.randomLightningNum, hitPos -> {
                    Damage.damage(b.team, hitPos.getX(), hitPos.getY(), type.splashDamageRadius,
                            type.splashDamage * b.damageMultiplier(), type.collidesAir, type.collidesGround);
                    FxPresets.lightningHitLarge.at(hitPos.getX(), hitPos.getY(), b.team.color);
                    preset.liHitEffect.at(hitPos);
                    for (int j = 0; j < type.lightning; j++) {
                        Lightning.create(b, b.team.color, type.lightningDamage < 0f ? type.damage : type.lightningDamage,
                                b.x, b.y, b.rotation() + Mathf.range(type.lightningCone / 2f) + type.lightningAngle,
                                type.lightningLength + Mathf.random(type.lightningLengthRand));
                    }
                    type.hitSound.at(hitPos, Mathf.random(0.9f, 1.1f));
                    preset.hitModifier.get(hitPos);
                });

        if (type.despawnHit) {
            type.hit(b);
        } else {
            type.createUnits(b, b.x, b.y);
        }

        if (!type.fragOnHit) {
            type.createFrags(b, b.x, b.y);
        }
    }
}
