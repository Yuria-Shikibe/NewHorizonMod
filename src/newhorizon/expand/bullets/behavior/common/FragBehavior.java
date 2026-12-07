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
        EVENT,
        PARENT,
        AIM,
        RANDOM,
        RANGE
    }

    public BulletType fragBullet;
    public int fragBullets = 1;
    public float fragSpread = 0f;
    public float fragRandomSpread = 0f;
    public float fragAngle = 0f;
    public float fragOffsetMin = 0f, fragOffsetMax = 0f;
    public float fragVelocityMin = 1f, fragVelocityMax = 1f;
    public float fragLifeMin = 1f, fragLifeMax = 1f;
    public boolean fragOnAbsorb = true;
    public boolean inheritDamage = false;
    public float damageMultiplier = 1f;
    public float fragDamage = -1f;
    public TargetMode targetMode = TargetMode.EVENT;
    public float randomRange = 0f;
    public float targetRange = 0f;
    public int maxTargets = 8;
    protected final Seq<Position> resolvedTargets = new Seq<>();

    @Override
    public abstract FragBehavior copy();

    protected Seq<Position> resolveTarget(Bullet owner, float x, float y) {
        resolvedTargets.clear();

        switch (targetMode) {
            case EVENT -> resolvedTargets.add(Tmp.v1.set(x, y));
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

    protected boolean spawnFrags(Bullet owner, float x, float y, float angle) {
        if (fragBullet == null || (owner.absorbed && !fragOnAbsorb)) return false;

        Seq<Position> targets = resolveTarget(owner, x, y);
        if (targets.isEmpty()) return false;

        for (Position target : targets) {
            spawnFrags(owner, target, angle);
        }
        return true;
    }

    protected void spawnFrags(Bullet owner, Position target, float angle) {
        for (int i = 0; i < fragBullets; i++) {
            float rotation = angle + fragAngle + Mathf.range(fragRandomSpread / 2f)
                    + fragSpread * i - (fragBullets - 1) * fragSpread / 2f;
            float offset = Mathf.random(fragOffsetMin, fragOffsetMax);
            Tmp.v2.trns(rotation, offset).add(target.getX(), target.getY());

            spawnFrag(owner, Tmp.v2, rotation);
        }
    }

    protected void spawnFrag(Bullet owner, Position target, float angle) {
        Bullet frag = fragBullet.create(owner, target.getX(), target.getY(), angle,
                Mathf.random(fragVelocityMin, fragVelocityMax),
                Mathf.random(fragLifeMin, fragLifeMax));
        if (frag != null) frag.damage = fragDamage >= 0f
                ? fragDamage
                : (inheritDamage ? owner.damage * damageMultiplier : fragBullet.damage);
    }

    protected <T extends FragBehavior> T copyFragConfig(T copy) {
        copy.fragBullet = fragBullet;
        copy.fragBullets = fragBullets;
        copy.fragSpread = fragSpread;
        copy.fragRandomSpread = fragRandomSpread;
        copy.fragAngle = fragAngle;
        copy.fragOffsetMin = fragOffsetMin;
        copy.fragOffsetMax = fragOffsetMax;
        copy.fragVelocityMin = fragVelocityMin;
        copy.fragVelocityMax = fragVelocityMax;
        copy.fragLifeMin = fragLifeMin;
        copy.fragLifeMax = fragLifeMax;
        copy.fragOnAbsorb = fragOnAbsorb;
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
