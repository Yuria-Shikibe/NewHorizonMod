package newhorizon.expand.bullets.behavior.common;

import arc.math.Mathf;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Unit;
import newhorizon.NHSetting;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.game.PosLightning;

public class HealOwnerOnHitBehavior implements BulletBehavior {
    public float healAmount = 0f;
    public float damageHealFactor = 0f;
    public float maxOwnerHealth = 0.99f;
    public boolean lightningLink = false;
    public int linkBolts = 2;
    public float linkWidthMin = 1.5f;
    public float linkWidthMax = 3f;
    public Effect healEffect = Fx.none;

    @Override
    public BulletBehavior copy() {
        HealOwnerOnHitBehavior copy = new HealOwnerOnHitBehavior();
        copy.healAmount = healAmount;
        copy.damageHealFactor = damageHealFactor;
        copy.maxOwnerHealth = maxOwnerHealth;
        copy.lightningLink = lightningLink;
        copy.linkBolts = linkBolts;
        copy.linkWidthMin = linkWidthMin;
        copy.linkWidthMax = linkWidthMax;
        copy.healEffect = healEffect;
        return copy;
    }

    @Override
    public int order() {
        return 100;
    }

    @Override
    public void hit(BulletType type, Bullet b, float x, float y) {
        if (!(b.owner instanceof Unit unit)) return;
        if (unit.dead || !unit.isAdded() || unit.healthf() > maxOwnerHealth) return;

        float amount = healAmount + b.damage * damageHealFactor;
        if (amount <= 0f) return;

        unit.heal(amount);

        if (Vars.headless || !NHSetting.enableDetails()) return;

        if (lightningLink) {
            PosLightning.createEffect(b, unit, b.team.color, linkBolts, Mathf.random(linkWidthMin, linkWidthMax));
        } else if (healEffect != null && healEffect != Fx.none) {
            healEffect.at(unit.x, unit.y, unit.rotation, b.team.color);
        }
    }
}
