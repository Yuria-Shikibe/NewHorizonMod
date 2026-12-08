package newhorizon.content.weapons.special;

import mindustry.content.Fx;
import mindustry.entities.pattern.ShootSummon;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.Sounds;
import mindustry.gen.Unit;
import mindustry.type.Weapon;
import newhorizon.content.FxPresets;
import newhorizon.content.NHStatusEffects;
import newhorizon.expand.bullets.behavior.common.HealOwnerOnHitBehavior;
import newhorizon.expand.bullets.behavior.laser.AimedLaserBehavior;
import newhorizon.expand.bullets.drawer.HollowTriLaserDrawer;
import newhorizon.expand.bullets.type.NHLaserBulletType;

public class GuardianWeapon extends Weapon {
    public GuardianWeapon() {
        super();
    }

    {
        shootCone = 30f;
        predictTarget = false;
        top = false;
        mirror = false;
        rotate = true;
        x = y = shootX = shootY = 0f;
        continuous = false;
        rotateSpeed = 100f;
        reload = 600f;

        shootStatus = NHStatusEffects.intercepted;
        shootStatusDuration = 180f;

        shoot = new ShootSummon(0, 0, 180, 0) {{
            shots = 3;
        }};

        shake = 13f;
        shootSound = Sounds.none;
        bullet = new NHLaserBulletType(300f) {{
            lifetime = 160f;
            maxRange = 600f;
            width = 18f;
            speed = 0f;
            hitColor = null;

            collides = false;
            pierce = true;
            hittable = absorbable = false;
            reflectable = false;
            keepVelocity = false;

            hitShake = 4f;
            hitEffect = FxPresets.hitSparkLarge;
            shootEffect = smokeEffect = despawnEffect = Fx.none;

            behavior(
                    new AimedLaserBehavior() {{
                        sound = Sounds.beamPlasma;
                    }},
                    new HealOwnerOnHitBehavior() {{
                        damageHealFactor = 0.05f;
                        lightningLink = true;
                    }}
            );
            behavior(new HollowTriLaserDrawer());
        }};
    }

    @Override
    protected void shoot(Unit unit, WeaponMount mount, float shootX, float shootY, float rotation) {
        super.shoot(unit, mount, shootX, shootY, rotation);
        FxPresets.crossSpinBlast.at(unit.x, unit.y, unit.rotation, unit.team.color, unit);
    }
}