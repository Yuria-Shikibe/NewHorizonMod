package newhorizon.expand.bullets.drawer;

import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import newhorizon.expand.bullets.BehaviorHolder;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.behavior.common.FireSprayBehavior;

public class FireSquareDrawer implements BulletBehavior {
    @Override
    public FireSquareDrawer copy() {
        return new FireSquareDrawer();
    }

    @Override
    public int order() {
        return 530;
    }

    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        if (!(type instanceof BehaviorHolder holder)) return;

        FireSprayBehavior fire = holder.findBehavior(FireSprayBehavior.class);
        if (fire == null) return;

        Draw.color(fire.colorFrom, fire.colorMid, fire.colorTo, b.fin());
        Fill.square(b.x, b.y, fire.radius * b.fout(), 45f);
        Draw.reset();
    }
}
