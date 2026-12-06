package newhorizon.expand.bullets.type;

import arc.func.Cons2;
import arc.math.Mathf;
import arc.math.geom.Position;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Damage;
import mindustry.entities.Units;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Unit;
import newhorizon.util.func.NHFunc;
import newhorizon.util.game.PosLightning;

// TODO: redesign chain visuals and damage delivery; current implementation is legacy.
public class ChainBulletType extends BulletType {
    protected static final Seq<Position> points = new Seq<>();
    protected static final Vec2 tmpVec = new Vec2();

    public int maxHit = 12;
    public float chainRange = 200f;
    public float length = 200f;
    public float thick = 2f;
    public int boltNum = 2;
    public boolean quietShoot = false;
    public Cons2<Position, Position> effectController;

    public ChainBulletType(float damage) {
        super(0.01f, damage);
        despawnEffect = Fx.none;
        instantDisappear = true;
    }

    @Override
    public void init() {
        super.init();
        drawSize = Math.max(drawSize, (length + chainRange) * 2f);
    }

    @Override
    protected float calculateRange() {
        return rangeOverride > 0 ? rangeOverride : chainRange + length;
    }

    @Override
    public void init(Bullet b) {
        super.init(b);

        try {
            Position target = Damage.linecast(b, b.x, b.y, b.rotation(), length);
            if (target == null) target = tmpVec.trns(b.rotation(), length).add(b);

            Position confirm = target;

            points.clear();
            Units.nearbyEnemies(b.team, Tmp.r1.setSize(chainRange).setCenter(confirm.getX(), confirm.getY()), u -> {
                if (u.checkTarget(collidesAir, collidesGround) && u.targetable(b.team)) points.add(u);
            });

            if (collidesGround) {
                Vars.indexer.eachBlock(null, confirm.getX(), confirm.getY(), chainRange, t -> t.team != b.team, points::add);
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
                        PosLightning.createEffect(from, sureTarget, hitColor, boltNum, thick);
                    } else {
                        effectController.get(from, sureTarget);
                    }

                    lightningType.create(b, sureTarget.getX(), sureTarget.getY(), 0).damage(damage);
                    hitEffect.at(sureTarget.getX(), sureTarget.getY(), hitColor);

                    if (sureTarget instanceof Unit unit) unit.apply(status, statusDuration);

                    if (sureTarget != to) break;
                }
            }
        } finally {
            points.clear();
        }

        b.remove();
    }
}
