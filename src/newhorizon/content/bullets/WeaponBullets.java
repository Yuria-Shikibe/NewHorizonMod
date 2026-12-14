package newhorizon.content.bullets;

import arc.graphics.Color;
import mindustry.content.Fx;
import mindustry.entities.bullet.BulletType;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.content.NHColor;
import newhorizon.expand.bullets.config.*;
import newhorizon.expand.bullets.type.NHBasicBulletType;

public class WeaponBullets {
    public static BulletType
            laugra_side_turret_bullet;

    public static void load() {
        laugra_side_turret_bullet = new NHBasicBulletType(
                new DamageConfig(60f),
                new MotionConfig(12f, 24f) {{
                    drag = 0.015f;
                }},
                new EffectConfig(FxPresets.hitSpark, FxBuilder.shootCircleSmall(NHColor.ancient)) {{
                    despawnEffect = FxPresets.square45_4_45;
                    smokeEffect = Fx.shootSmallSmoke;
                }},
                new TrailConfig(7, 1.3f),
                new DrawConfig(9f, 28f) {{
                    backColor = NHColor.ancient;
                    frontColor = Color.white;
                    hitColor = lightColor = lightningColor = trailColor = NHColor.ancient;
                }}
        );
    }
}
