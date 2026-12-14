package newhorizon.expand.bullets.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import newhorizon.expand.bullets.BehaviorHolder;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.behavior.common.GuardianOrbBehavior;

public class GuardianOrbDrawer implements BulletBehavior {
    @Override
    public GuardianOrbDrawer copy() {
        return new GuardianOrbDrawer();
    }

    @Override
    public int order() {
        return 570;
    }

    @Override
    public boolean replaceDraw() {
        return true;
    }

    @Override
    public boolean drawsTrail() {
        return true;
    }

    @Override
    public void drawBullet(BulletType type, Bullet b) {
        if (!(type instanceof BehaviorHolder holder)) return;
        GuardianOrbBehavior orb = holder.findBehavior(GuardianOrbBehavior.class);
        if (orb == null || orb.preset == null) return;

        type.drawTrail(b);

        Tmp.c1.set(b.team.color).lerp(Color.white, 0.1f + Mathf.absin(4f, 0.15f));
        Draw.color(Tmp.c1);
        Fill.circle(b.x, b.y, orb.preset.size);

        float[] param = {9f, 28f, 1f, 9f, 22f, -1.25f, 12f, 16f, -0.45f};
        for (int i = 0; i < param.length / 3; i++) {
            for (int j : Mathf.signs) {
                Drawf.tri(b.x, b.y, param[i * 3] * b.fout(), param[i * 3 + 1] * b.fout(),
                        b.rotation() + 90f * j + param[i * 3 + 2] * Time.time);
            }
        }

        Draw.color(Color.black);
        Fill.circle(b.x, b.y, orb.preset.size / 6.125f + orb.preset.size / 3f * Mathf.curve(b.fout(), 0.1f, 0.35f));
        Drawf.light(b.x, b.y, orb.preset.size * 6.85f, b.team.color, 0.7f);
        Draw.reset();
    }
}
