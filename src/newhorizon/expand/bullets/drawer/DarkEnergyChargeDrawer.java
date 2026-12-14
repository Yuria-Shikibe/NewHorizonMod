package newhorizon.expand.bullets.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Interp;
import arc.math.Mathf;
import mindustry.Vars;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import newhorizon.NHSetting;
import newhorizon.content.NHColor;
import newhorizon.expand.bullets.BehaviorHolder;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.expand.bullets.behavior.common.EternityChargeBehavior;
import newhorizon.util.graphic.DrawFunc;

public class DarkEnergyChargeDrawer implements BulletBehavior {
    public Color color = NHColor.darkEnergy;
    public float chargeRadius = 20f;

    public DarkEnergyChargeDrawer() {
    }

    @Override
    public DarkEnergyChargeDrawer copy() {
        DarkEnergyChargeDrawer copy = new DarkEnergyChargeDrawer();
        copy.color = color;
        copy.chargeRadius = chargeRadius;
        return copy;
    }

    @Override
    public int order() {
        return 510;
    }

    @Override
    public void draw(BulletType type, Bullet b) {
        if (!(type instanceof BehaviorHolder holder)) return;
        EternityChargeBehavior charge = holder.findBehavior(EternityChargeBehavior.class);
        if (charge == null) return;

        Draw.color(color, Color.white, b.fout() * 0.25f);

        float extend = Mathf.curve(b.fin(Interp.pow10Out), 0.075f, 1f);
        float width = chargeRadius * 1.2f;
        Fill.circle(b.x, b.y, width * (b.fout() + 4f) / 3.5f);

        float phase = charge.phase(b);
        for (int i : Mathf.signs) {
            DrawFunc.tri(b.x, b.y, width * b.foutpowdown(), 200f + 570f * extend, phase + 90f * i - 45f);
        }
        for (int i : Mathf.signs) {
            DrawFunc.tri(b.x, b.y, width * b.foutpowdown(), 200f + 570f * extend, phase + 90f * i + 45f);
        }

        if (NHSetting.enableDetails()) {
            float cameraFin = (1f + 2f * DrawFunc.cameraDstScl(b.x, b.y, Vars.mobile ? 200f : 320f)) / 3f;
            float triWidth = b.fout() * chargeRadius * cameraFin;
            for (int i : Mathf.signs) {
                Fill.tri(
                        b.x, b.y + triWidth,
                        b.x, b.y - triWidth,
                        b.x + i * cameraFin * chargeRadius * (23f + Mathf.absin(10f, 0.75f)) * (b.fout() * 1.25f + 1f),
                        b.y
                );
            }
        }

        float rad = type.splashDamageRadius * b.fin(Interp.pow5Out) * Interp.circleOut.apply(b.fout(0.15f));
        Lines.stroke(8f * b.fin(Interp.pow2Out));
        Lines.circle(b.x, b.y, rad);

        Draw.color(Color.white);
        Fill.circle(b.x, b.y, width * (b.fout() + 4f) / 5.5f);

        Drawf.light(b.x, b.y, rad, type.hitColor, 0.5f);
        Draw.reset();
    }
}
