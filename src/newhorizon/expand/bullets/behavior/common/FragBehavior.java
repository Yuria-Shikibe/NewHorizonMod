package newhorizon.expand.bullets.behavior.common;

import arc.math.Mathf;
import arc.math.geom.Position;
import arc.struct.Seq;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.Units;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BulletBehavior;

public abstract class FragBehavior implements BulletBehavior {
    public enum TargetMode {
        PARENT,
        AIM,
        RANDOM,
        RANGE
    }

    public BulletType fragBullet;
    public int fragCount = 1;
    public float fragSpread = 0f;
    public float fragAngle = 0f;
    public float fragOffset = 0f;
    public boolean inheritDamage = true;
    public float damageMultiplier = 1f;
    public float fragDamage = -1f;
    public TargetMode targetMode = TargetMode.PARENT;
    public float randomRange = 0f;
    public float targetRange = 0f;
    public int maxTargets = 8;
    protected final Seq<Position> resolvedTargets = new Seq<>();

    @Override
    public abstract FragBehavior copy();

    protected Seq<Position> resolveTarget(Bullet owner) {
        resolvedTargets.clear();

        switch (targetMode) {
            case AIM -> resolvedTargets.add(Tmp.v1.set(owner.aimX, owner.aimY));
            case RANDOM -> resolvedTargets.add(Tmp.v1.rnd(randomRange).add(owner));
            case RANGE -> {
                Units.nearbyEnemies(owner.team, owner.x - targetRange, owner.y - targetRange, targetRange * 2f, targetRange * 2f, unit -> {
                    if (unit.hittable() && unit.checkTarget(owner.type.collidesAir, owner.type.collidesGround)) {
                        resolvedTargets.add(unit);
                    }
                });

                if (owner.type.collidesGround) {
                    Vars.indexer.eachBlock(null, owner.x, owner.y, targetRange, build -> build.team != owner.team, resolvedTargets::add);
                }

                resolvedTargets.truncate(maxTargets);
            }
            default -> resolvedTargets.add(owner);
        }

        return resolvedTargets;
    }

    protected void spawnFrags(Bullet owner, float angle) {
        for (Position target : resolveTarget(owner)) {
            spawnFrags(owner, target, angle);
        }
    }

    protected void spawnFrags(Bullet owner, Position target, float angle) {
        if (target == null) return;

        for (int i = 0; i < fragCount; i++) {
            float rotation = angle + fragAngle + Mathf.range(fragSpread);
            Tmp.v2.trns(rotation, fragOffset).add(target.getX(), target.getY());

            spawnFrag(owner, Tmp.v2, rotation, i);
        }
    }

    protected void spawnFrag(Bullet owner, Position target, float angle, int index) {
        if (fragBullet == null) return;

        Bullet frag = fragBullet.create(owner, target.getX(), target.getY(), angle);
        if (frag != null) frag.damage = fragDamage >= 0f
                ? fragDamage
                : (inheritDamage ? owner.damage * damageMultiplier : fragBullet.damage);
    }

    protected <T extends FragBehavior> T copyFragConfig(T copy) {
        copy.fragBullet = fragBullet;
        copy.fragCount = fragCount;
        copy.fragSpread = fragSpread;
        copy.fragAngle = fragAngle;
        copy.fragOffset = fragOffset;
        copy.inheritDamage = inheritDamage;
        copy.damageMultiplier = damageMultiplier;
        copy.fragDamage = fragDamage;
        copy.targetMode = targetMode;
        copy.randomRange = randomRange;
        copy.targetRange = targetRange;
        copy.maxTargets = maxTargets;
        return copy;
    }
}
