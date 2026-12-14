package newhorizon.expand.bullets.behavior.common;

import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.Lightning;
import mindustry.entities.Sized;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.*;
import newhorizon.expand.bullets.BulletData;
import newhorizon.expand.bullets.BulletDataBehavior;

public class BlackHoleBehavior extends BulletDataBehavior {
    private static final int SLOT = BulletData.objectSlot(BlackHoleBehavior.class);

    public BulletType hitterBullet;
    public Effect shuttleEffect = Fx.none;
    public int ambientShuttleCount = 0;
    public float ambientShuttleRadius = 33f;
    public float targetShuttleChance = 0.32f;
    public float targetShuttleJitter = 0f;
    public float maxTargetShuttleSize = 85f;
    public Effect initEffect = Fx.none;
    public float initEffectScale = 1.25f;
    public boolean hitterOnlyUnits = false;
    public float hitterHealthThreshold = -1f;
    public float hitterDamage = -1f;
    public float pruneInterval = 0f;

    public BlackHoleBehavior() {
    }

    @Override
    public BlackHoleBehavior copy() {
        BlackHoleBehavior copy = new BlackHoleBehavior();
        copy.hitterBullet = hitterBullet;
        copy.shuttleEffect = shuttleEffect;
        copy.ambientShuttleCount = ambientShuttleCount;
        copy.ambientShuttleRadius = ambientShuttleRadius;
        copy.targetShuttleChance = targetShuttleChance;
        copy.targetShuttleJitter = targetShuttleJitter;
        copy.maxTargetShuttleSize = maxTargetShuttleSize;
        copy.initEffect = initEffect;
        copy.initEffectScale = initEffectScale;
        copy.hitterOnlyUnits = hitterOnlyUnits;
        copy.hitterHealthThreshold = hitterHealthThreshold;
        copy.hitterDamage = hitterDamage;
        copy.pruneInterval = pruneInterval;
        return copy;
    }

    @Override
    public int order() {
        return 300;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        float radius = type.splashDamageRadius;
        Seq<Sized> targets = new Seq<>();

        Vars.indexer.eachBlock(null, b.x, b.y, radius, build -> build.team != b.team, targets::add);
        Groups.unit.intersect(b.x - radius / 2f, b.y - radius / 2f, radius, radius, unit -> {
            if (unit.team != b.team) targets.add(unit);
        });

        BulletData.set(b, SLOT, targets);

        if (initEffect != null && initEffect != Fx.none) {
            initEffect.at(b.x, b.y, radius * initEffectScale, b.team.color);
        }
    }

    @Override
    public void update(BulletType type, Bullet b) {
        Seq<Sized> targets = targets(b);
        if (targets == null) return;
        if (pruneInterval > 0f && !b.timer(0, pruneInterval)) return;
        targets.remove(target -> !((Healthc) target).isValid());
    }

    @SuppressWarnings("unchecked")
    public Seq<Sized> targets(Bullet b) {
        Object data = BulletData.get(b, SLOT);
        return data instanceof Seq<?> seq ? (Seq<Sized>) seq : null;
    }

    @Override
    public void despawned(BulletType type, Bullet b) {
        Team team = b.team;
        Entityc owner = b.owner();
        Seq<Sized> targets = targets(b);

        if (ambientShuttleCount > 0 && shuttleEffect != null && shuttleEffect != Fx.none) {
            Vec2 origin = new Vec2().set(b);
            for (int i = 0; i < ambientShuttleCount; i++) {
                Time.run(i * 0.35f + Mathf.random(2f), () -> {
                    Tmp.v1.rnd(ambientShuttleRadius / 3f).scl(Mathf.random());
                    shuttleEffect.at(origin.x + Tmp.v1.x, origin.y + Tmp.v1.y, Tmp.v1.angle(), team.color,
                            Mathf.random(ambientShuttleRadius * 3f, ambientShuttleRadius * 12f));
                });
            }
        }

        if (targets == null) return;

        for (Sized target : targets) {
            float size = Math.min(target.hitSize(), maxTargetShuttleSize);
            Time.run(Mathf.random(44f), () -> {
                if (Mathf.chance(targetShuttleChance) || targets.size < 8) {
                    float jitter = target.hitSize() * targetShuttleJitter;
                    shuttleEffect.at(target.getX() + Mathf.range(jitter), target.getY() + Mathf.range(jitter), 45f, team.color,
                            Mathf.random(size * 3f, size * 12f));
                }
                hitTarget(type, b, owner, team, target);
            });
        }
    }

    protected void hitTarget(BulletType type, Bullet b, Entityc owner, Team team, Sized target) {
        for (int i = 0; i < type.lightning; i++) {
            Lightning.create(team, team.color, type.lightningDamage, target.getX(), target.getY(), Mathf.random(360f),
                    type.lightningLength + Mathf.random(type.lightningLengthRand));
        }

        if (hitterBullet == null) return;
        if (hitterOnlyUnits && !(target instanceof Unit)) return;
        if (hitterHealthThreshold >= 0f && (!(target instanceof Unit unit) || unit.health <= hitterHealthThreshold)) return;

        hitterBullet.create(owner, team, target.getX(), target.getY(), 0f, hitterDamage, 1f, 1f, null);
    }
}
