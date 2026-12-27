package newhorizon.expand.bullets.config;

import arc.graphics.Color;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;

public class EffectConfig extends BulletConfig {
    public Effect hitEffect = Fx.hitBulletSmall;
    public Effect despawnEffect = Fx.hitBulletSmall;
    public Effect shootEffect = Fx.shootSmall;
    public Effect smokeEffect = Fx.shootSmallSmoke;
    public Effect chargeEffect = Fx.none;
    public Color hitColor = Color.white;

    public EffectConfig() {
    }

    public EffectConfig(Effect hitEffect, Effect shootEffect) {
        this.hitEffect = hitEffect;
        this.shootEffect = shootEffect;
    }

    @Override
    public void apply(BulletType type) {
        type.hitEffect = hitEffect;
        type.despawnEffect = despawnEffect;
        type.shootEffect = shootEffect;
        type.smokeEffect = smokeEffect;
        type.chargeEffect = chargeEffect;
        type.hitColor = hitColor;
    }
}
