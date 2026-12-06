package newhorizon.expand.bullets.behavior.laser;

import arc.audio.Sound;
import arc.graphics.Color;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.UnitSorts;
import mindustry.entities.Units;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Player;
import mindustry.gen.Sounds;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.func.NHFunc;

public class AimedLaserBehavior implements BulletBehavior {
    public float strafeAngle = 0f;
    public float computeTick = 5f;
    public float fallScl = 0.125f;
    public boolean dataRot = true;
    public Sound sound = Sounds.none;

    @Override
    public BulletBehavior copy() {
        AimedLaserBehavior copy = new AimedLaserBehavior();
        copy.strafeAngle = strafeAngle;
        copy.computeTick = computeTick;
        copy.fallScl = fallScl;
        copy.dataRot = dataRot;
        copy.sound = sound;
        return copy;
    }

    @Override
    public boolean replaceInit() {
        return true;
    }

    @Override
    public boolean replaceUpdate() {
        return true;
    }

    @Override
    public void init(BulletType type, Bullet b) {
        if (sound != null && sound != Sounds.none) sound.at(b);

        if (dataRot && b.owner instanceof Unit unit) {
            b.fdata = b.angleTo(unit.aimX, unit.aimY());
        }
    }

    @Override
    public void update(BulletType type, Bullet b) {
        type.updateTrail(b);
        type.updateTrailEffects(b);

        float maxRange = type.maxRange * b.fout(fallScl) * Mathf.curve(b.fin(), 0f, fallScl);
        if (b.timer.get(1, computeTick)) {
            NHFunc.collideLine(b, b.team, Fx.none, b.x, b.y, rotation(b), maxRange, true, true);
        }

        if (dataRot && b.owner instanceof Unit unit) {
            if (Vars.net.active()) {
                if (unit.isPlayer()) {
                    Player player = (Player) unit.controller();
                    b.fdata = Angles.moveToward(b.fdata, b.angleTo(player.mouseX, player.mouseY), 1f);
                } else {
                    Teamc target = Units.bestTarget(b.team, b.x, b.y, type.range, un -> un.type.canAttack, Building::isValid, UnitSorts.strongest);
                    if (target != null) b.fdata = Angles.moveToward(b.fdata, b.angleTo(target), 1f);
                }
            } else {
                b.fdata = Angles.moveToward(b.fdata, b.angleTo(unit.aimX, unit.aimY()), 1f);
            }
        }

        if (type.hitShake > 0f) {
            Effect.shake(type.hitShake, type.hitShake, b);
        }
    }

    @Override
    public boolean preHit(BulletType type, Bullet b, float x, float y) {
        return true;
    }

    @Override
    public void hit(BulletType type, Bullet b, float x, float y) {
        type.hitEffect.at(x, y, b.rotation() + getRotation(b), color(type, b));
    }

    @Override
    public float estimateDPS(BulletType type, float base) {
        return type.damage / computeTick * 60f;
    }

    public float rotation(Bullet b) {
        return dataRot ? b.fdata : b.rotation() + getRotation(b);
    }

    public float getRotation(Bullet b) {
        return -strafeAngle / 2f + strafeAngle * b.fin(Interp.pow3);
    }

    public Color color(BulletType type, Bullet b) {
        return type.hitColor == null ? b.team.color : type.hitColor;
    }
}
