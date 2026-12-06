package newhorizon.expand.bullets.behavior.point;

import arc.graphics.Color;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.PointLaserBulletType;
import mindustry.gen.Bullet;
import newhorizon.content.FxPresets;
import newhorizon.content.NHColor;
import newhorizon.expand.bullets.BulletBehavior;
import newhorizon.util.game.PosLightning;

public class UpgradePointLaserBehavior extends PointLaserBehavior {
    public Color from = NHColor.lightSky, to = NHColor.darkEnrColor;
    public float chargeReload = 300f;
    public float lerpReload = 10f;
    public float maxDamageMultiplier = 5f;

    private final Color tmpColor = new Color();

    @Override
    public BulletBehavior copy() {
        UpgradePointLaserBehavior copy = new UpgradePointLaserBehavior();
        copy.from = from;
        copy.to = to;
        copy.chargeReload = chargeReload;
        copy.lerpReload = lerpReload;
        copy.maxDamageMultiplier = maxDamageMultiplier;
        return copy;
    }

    @Override
    public void update(BulletType type, Bullet b) {
        if (!(type instanceof PointLaserBulletType laser)) return;

        updateLaser(laser, b, false);

        b.fdata = Math.min(b.fdata, chargeReload + lerpReload / 2f);

        if (charged(b)) {
            if (!Vars.headless && b.timer(3, 3)) {
                PosLightning.createEffect(b, Tmp.v1.set(b.aimX, b.aimY), getColor(b), 1, 2);
                if (Mathf.chance(0.25)) FxPresets.hitSparkLarge.at(b.x, b.y, tmpColor);
            }
        }
    }

    public boolean charged(Bullet b) {
        return b.fdata > chargeReload;
    }

    public float warmup(Bullet b) {
        return Mathf.curve(b.fdata, chargeReload - lerpReload / 2f, chargeReload + lerpReload / 2f);
    }

    @Override
    public float damageMultiplier(Bullet b) {
        return 1 + warmup(b) * maxDamageMultiplier;
    }

    public Color getColor(Bullet b) {
        return tmpColor.set(from).lerp(to, warmup(b));
    }
}
