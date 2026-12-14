package newhorizon.expand.bullets.behavior.common;

import arc.math.Angles;
import arc.util.Time;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Player;
import mindustry.gen.Unit;
import newhorizon.expand.bullets.BulletBehavior;

public class PlayerAimHomingBehavior implements BulletBehavior {
    private float storedHomingPower;
    private boolean disabled;

    public PlayerAimHomingBehavior() {
    }

    @Override
    public PlayerAimHomingBehavior copy() {
        return new PlayerAimHomingBehavior();
    }

    @Override
    public int order() {
        return 90;
    }

    @Override
    public void preUpdate(BulletType type, Bullet b) {
        disabled = false;
        if (b.time < type.homingDelay) return;
        if (!(b.owner instanceof Unit unit) || !unit.isPlayer()) return;

        Player player = unit.getPlayer();
        if (player == null) return;

        storedHomingPower = type.homingPower;
        type.homingPower = 0f;
        disabled = true;

        b.vel.setAngle(Angles.moveToward(b.rotation(), b.angleTo(player.mouseX, player.mouseY), storedHomingPower * Time.delta * 50f));
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (disabled) {
            type.homingPower = storedHomingPower;
            disabled = false;
        }
    }
}
