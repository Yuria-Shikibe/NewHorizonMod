package newhorizon.expand.bullets.behavior.common;

import arc.func.Cons2;
import arc.math.Mathf;
import arc.math.geom.Position;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.Damage;
import mindustry.entities.Units;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Unit;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.func.NHFunc;
import newhorizon.util.game.PosLightning;

public class ChainBehavior implements BulletBehavior {
    protected static final Seq<Position> points = new Seq<>();
    protected static final Vec2 tmpVec = new Vec2();

    public int maxHit = 12;
    public float chainRange = 200f;
    public float length = 200f;
    public float thick = 2f;
    public int boltNum = 2;
    public boolean quietShoot = false;
    public Cons2<Position, Position> effectController;

    @Override
    public ChainBehavior copy() {
        ChainBehavior copy = new ChainBehavior();
        copy.maxHit = maxHit;
        copy.chainRange = chainRange;
        copy.length = length;
        copy.thick = thick;
        copy.boltNum = boltNum;
        copy.quietShoot = quietShoot;
        copy.effectController = effectController;
        return copy;
    }

    @Override
    public int order() {
        return 70;
    }

    @Override
    public void attach(BulletType type) {
        type.drawSize = Math.max(type.drawSize, (length + chainRange) * 2f);
    }

    @Override
    public float calculateRange(BulletType type) {
        return type.rangeOverride > 0f ? type.rangeOverride : chainRange + length;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        try {
            Position target = Damage.linecast(b, b.x, b.y, b.rotation(), length);
            if (target == null) target = tmpVec.trns(b.rotation(), length).add(b);

            Position confirm = target;

            points.clear();
            Units.nearbyEnemies(b.team, Tmp.r1.setSize(chainRange).setCenter(confirm.getX(), confirm.getY()), unit -> {
                if (unit.checkTarget(type.collidesAir, type.collidesGround) && unit.targetable(b.team)) points.add(unit);
            });

            if (type.collidesGround) {
                Vars.indexer.eachBlock(null, confirm.getX(), confirm.getY(), chainRange, build -> build.team != b.team, points::add);
            }

            if (!quietShoot || !points.isEmpty()) {
                NHFunc.shuffle(points, NHFunc.rand((long) Mathf.round(confirm.getX(), 16) + 8 << Mathf.round(confirm.getY(), 16)));
                points.truncate(maxHit);
                points.insert(0, b);
                points.insert(1, target);

                for (int i = 1; i < points.size; i++) {
                    Position from = points.get(i - 1), to = points.get(i);
                    Position sureTarget = PosLightning.findInterceptedPoint(from, to, b.team);

                    if (effectController == null) {
                        PosLightning.createEffect(from, sureTarget, type.hitColor, boltNum, thick);
                    } else {
                        effectController.get(from, sureTarget);
                    }

                    type.lightningType.create(b, sureTarget.getX(), sureTarget.getY(), 0f).damage(type.damage);
                    type.hitEffect.at(sureTarget.getX(), sureTarget.getY(), type.hitColor);

                    if (sureTarget instanceof Unit unit) unit.apply(type.status, type.statusDuration);

                    if (sureTarget != to) break;
                }
            }
        } finally {
            points.clear();
        }

        b.remove();
    }
}
