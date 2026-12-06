package newhorizon.expand.bullets.behavior.common;

import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Units;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.type.StatusEffect;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.game.PosLightning;

public class DamageFieldBehavior implements BulletBehavior {
    private static final int DAMAGE_TIMER = 3;

    public float radius = 12f;
    public float radiusGrowth = 0.25f;
    public float damageInterval = 10f;
    public float damageRadiusScale = 1.2f;
    public float statusDuration = 30f;
    public StatusEffect status = StatusEffects.none;
    public Effect sparkFx = Fx.none;
    public int sparkCount = 2;
    public float sparkChanceStart = 0.5f;
    public float sparkChanceEnd = 0.2f;
    public float lightningWidth = 2.5f;

    @Override
    public DamageFieldBehavior copy() {
        DamageFieldBehavior copy = new DamageFieldBehavior();
        copy.radius = radius;
        copy.radiusGrowth = radiusGrowth;
        copy.damageInterval = damageInterval;
        copy.damageRadiusScale = damageRadiusScale;
        copy.statusDuration = statusDuration;
        copy.status = status;
        copy.sparkFx = sparkFx;
        copy.sparkCount = sparkCount;
        copy.sparkChanceStart = sparkChanceStart;
        copy.sparkChanceEnd = sparkChanceEnd;
        copy.lightningWidth = lightningWidth;
        return copy;
    }

    @Override
    public void update(BulletType type, Bullet b) {
        float currentRadius = radius(b);

        if (b.timer(DAMAGE_TIMER, damageInterval)) {
            Damage.damage(b.team, b.x, b.y, currentRadius * damageRadiusScale, b.damage * b.damageMultiplier());
            Units.nearby(null, b.x, b.y, currentRadius, unit -> {
                if (unit.team != b.team) unit.apply(status, statusDuration);
            });
        }

        float progress = b.lifetime <= 0f ? 1f : Mathf.clamp(b.time / b.lifetime);
        float chance = Mathf.lerp(sparkChanceStart, sparkChanceEnd, progress);

        for (int i = 0; i < sparkCount; i++) {
            if (!Mathf.chanceDelta(chance)) continue;

            float a0 = Mathf.random(360f) + b.rotation();
            float r0 = Mathf.random(-currentRadius / 5f, currentRadius / 2f) + currentRadius;
            float a1 = Mathf.random(360f) + b.rotation();
            float r1 = Mathf.random(-currentRadius / 5f, currentRadius / 2f) + currentRadius;

            Tmp.v1.set(b.x + r0 * Mathf.sinDeg(a0), b.y + r0 * Mathf.cosDeg(a0));
            Tmp.v2.set(b.x + r1 * Mathf.sinDeg(a1), b.y + r1 * Mathf.cosDeg(a1));

            PosLightning.createEffect(Tmp.v1, Tmp.v2, type.lightningColor, 1, lightningWidth);
            sparkFx.at(Tmp.v1);
            sparkFx.at(Tmp.v2);
        }
    }

    public float radius(Bullet b) {
        return radius + radiusGrowth * Mathf.clamp(b.time, 0f, b.lifetime);
    }
}
