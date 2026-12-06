package newhorizon.content.weapons.special;


import static arc.graphics.g2d.Lines.*;

import static mindustry.Vars.*;

import arc.math.Mathf;
import arc.math.geom.Vec2;

import mindustry.content.Fx;
import mindustry.entities.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.pattern.*;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.*;
import mindustry.type.weapons.PointDefenseWeapon;

import newhorizon.content.*;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;

public class PesterPointDefenseWeapon extends PointDefenseWeapon {
    public PesterPointDefenseWeapon(float engineOffset) {
        super();
        y = -engineOffset;
    }

    {
        beamEffect = Fx.chainLightning;

        mirror = false;
        x = 0f;
        reload = 5f;
        targetInterval = 10f;
        targetSwitchInterval = 8f;
        shootSound = NHSounds.shootGauss2;

        bullet =
                new BulletType() {{
                    shootEffect = Fx.none;
                    hitEffect = FxPresets.lightningHitSmall;
                    maxRange = 320f;
                    damage = 200f;
                }};
    }

    @Override
    protected void shoot(Unit unit, WeaponMount mount, float shootX, float shootY, float rotation) {
        if (!(mount.target instanceof Bullet)) return;

        Bullet target = (Bullet) mount.target;
        if (target.damage() > bullet.damage) {
            target.damage(target.damage() - bullet.damage);
        } else {
            target.remove();
        }

        beamEffect.at(shootX, shootY, rotation, unit.team.color, new Vec2().set(target));
        bullet.shootEffect.at(shootX, shootY, rotation, unit.team.color);
        bullet.hitEffect.at(target.x, target.y, 12f, unit.team.color);
        shootSound.at(shootX, shootY, Mathf.random(0.9f, 1.1f));
        mount.recoil = 1f;
        mount.heat = 1f;
    }
}