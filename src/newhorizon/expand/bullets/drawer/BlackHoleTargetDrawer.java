package newhorizon.expand.bullets.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Interp;
import arc.struct.Seq;
import mindustry.entities.Sized;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import newhorizon.expand.bullets.BehaviorHolder;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.behavior.common.BlackHoleBehavior;

public class BlackHoleTargetDrawer implements BulletBehavior {
    public boolean lightTeamColor = true;
    public Color lightColor;

    @Override
    public BlackHoleTargetDrawer copy() {
        BlackHoleTargetDrawer copy = new BlackHoleTargetDrawer();
        copy.lightTeamColor = lightTeamColor;
        copy.lightColor = lightColor;
        return copy;
    }

    @Override
    public int order() {
        return 500;
    }

    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        if (!(type instanceof BehaviorHolder holder)) return;
        BlackHoleBehavior behavior = holder.findBehavior(BlackHoleBehavior.class);
        if (behavior == null) return;

        Seq<Sized> targets = behavior.targets(b);
        if (targets == null) return;

        Draw.color(b.team.color, Color.white, b.fin() * 0.7f);
        Draw.alpha(b.fin(Interp.pow3Out) * 1.1f);
        Lines.stroke(2f * b.fout());

        for (Sized target : targets) {
            if (target instanceof Building) {
                Fill.square(target.getX(), target.getY(), target.hitSize() / 2f);
            } else {
                Lines.spikes(target.getX(), target.getY(), target.hitSize() * (0.5f + b.fout() * 2f),
                        target.hitSize() / 2f * b.fslope() + 12f * b.fin(), 4, 45f);
            }
        }

        Color color = lightTeamColor ? b.team.color : lightColor != null ? lightColor : type.hitColor;
        Drawf.light(b.x, b.y, type.splashDamageRadius, color, 0.3f + b.fin() * 0.8f);
        Draw.reset();
    }
}
