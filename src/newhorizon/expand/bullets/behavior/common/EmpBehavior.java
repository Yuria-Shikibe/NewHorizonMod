package newhorizon.expand.bullets.behavior.common;

import arc.math.Mathf;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Units;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;

public class EmpBehavior implements BulletBehavior {
    public float radius = 100f;
    public float timeIncrease = 2.5f, timeDuration = 60f * 10f;
    public float powerDamageScl = 2f, powerSclDecrease = 0.2f;
    public Effect hitPowerEffect = Fx.hitEmpSpark, chainEffect = Fx.chainEmp, applyEffect = Fx.heal;
    public boolean hitUnits = true;
    public float unitDamageScl = 0.7f;

    public EmpBehavior() {
    }

    @Override
    public EmpBehavior copy() {
        EmpBehavior copy = new EmpBehavior();
        copy.radius = radius;
        copy.timeIncrease = timeIncrease;
        copy.timeDuration = timeDuration;
        copy.powerDamageScl = powerDamageScl;
        copy.powerSclDecrease = powerSclDecrease;
        copy.hitPowerEffect = hitPowerEffect;
        copy.chainEffect = chainEffect;
        copy.applyEffect = applyEffect;
        copy.hitUnits = hitUnits;
        copy.unitDamageScl = unitDamageScl;
        return copy;
    }

    @Override
    public int order() {
        return 200;
    }

    @Override
    public void hit(BulletType type, Bullet b, float x, float y) {
        hit(type, b, x, y, true);
    }

    @Override
    public void hit(BulletType type, Bullet b, float x, float y, boolean createFrags) {
        if (b.absorbed) return;

        Vars.indexer.allBuildings(x, y, radius, other -> {
            if (other.team == b.team) {
                if (other.block.hasPower && other.block.canOverdrive && other.timeScale() < timeIncrease) {
                    other.applyBoost(timeIncrease, timeDuration);
                    chainEffect.at(x, y, 0, type.hitColor, other);
                    applyEffect.at(other, other.block.size * 7f);
                }

                if (other.block.hasPower && other.damaged()) {
                    other.heal(type.healPercent / 100f * other.maxHealth() + type.healAmount);
                    Fx.healBlockFull.at(other.x, other.y, other.block.size, type.hitColor, other.block);
                    applyEffect.at(other, other.block.size * 7f);
                }
            } else if (other.power != null) {
                var absorber = Damage.findAbsorber(b.team, x, y, other.x, other.y);
                if (absorber != null) {
                    other = absorber;
                }

                if (other.power != null && other.power.graph.getLastPowerProduced() > 0f) {
                    other.applySlowdown(powerSclDecrease, timeDuration);
                    other.damage(type.damage * powerDamageScl);
                    hitPowerEffect.at(other.x, other.y, b.angleTo(other), type.hitColor);
                    chainEffect.at(x, y, 0, type.hitColor, other);
                }
            }
        });

        if (hitUnits) {
            Units.nearbyEnemies(b.team, x, y, radius, other -> {
                if (other.team != b.team && other.hittable()) {
                    var absorber = Damage.findAbsorber(b.team, x, y, other.x, other.y);
                    if (absorber != null) return;

                    hitPowerEffect.at(other.x, other.y, b.angleTo(other), type.hitColor);
                    chainEffect.at(x, y, 0, type.hitColor, other);
                    other.damage(type.damage * unitDamageScl);
                    if (Mathf.chance(type.statusChance)) {
                        other.apply(type.status, type.statusDuration);
                    }
                }
            });
        }
    }
}
