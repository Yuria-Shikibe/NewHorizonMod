package newhorizon.expand.ability.active;

import mindustry.content.Fx;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Unit;
import mindustry.graphics.Pal;
import newhorizon.content.FxPresets;
import newhorizon.content.NHSounds;
import newhorizon.content.NHStatusEffects;
import newhorizon.expand.bullets.behavior.common.DamageFieldBehavior;
import newhorizon.expand.bullets.drawer.DamageFieldDrawer;
import newhorizon.expand.bullets.type.NHBasicBulletType;

public class RepulsionWaveAbility extends ActiveAbility {
    public float radius = 300;
    public float damage = 10;

    public float time = 30;
    public float cooldown = 300;

    public BulletType b = new NHBasicBulletType() {{
        speed = 0f;
        lifetime = 120f;
        collides = false;
        hittable = absorbable = false;
        damage = 40f;
        buildingDamageMultiplier = 0f;
        hitEffect = despawnEffect = Fx.none;
        lightningColor = Pal.techBlue;

        behavior(new DamageFieldBehavior() {{
            radius = 30f;
            radiusGrowth = 0.25f;
            status = NHStatusEffects.emp2;
            sparkFx = FxPresets.triSpark1;
        }});
        behavior(new DamageFieldDrawer());
    }};

    @Override
    public void trigger(Unit unit) {
        NHSounds.shock.at(unit);
        unit.apply(NHStatusEffects.intercepted, 120f);
        b.create(unit, unit.x, unit.y, unit.rotation);
    }
}
