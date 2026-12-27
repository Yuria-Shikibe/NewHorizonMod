package newhorizon.content.bullets;

import arc.graphics.Color;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.bullet.BulletType;
import newhorizon.content.FxPresets;
import newhorizon.content.NHColor;
import newhorizon.expand.bullets.behavior.common.FireSprayBehavior;
import newhorizon.expand.bullets.drawer.FireSquareDrawer;
import newhorizon.expand.bullets.type.NHBasicBulletType;

public class SpecialBullets {
    public static BulletType lightningAir, ultFireball;

    public static void load() {
        lightningAir = new BulletType(0.0001f, 0f) {{
            lifetime = Fx.lightning.lifetime;
            hitEffect = Fx.hitLancer;
            despawnEffect = Fx.none;
            status = StatusEffects.shocked;
            statusDuration = 10f;
            hittable = false;
            collidesGround = false;
            lightColor = Color.white;
        }};

        ultFireball = new NHBasicBulletType(1f, 10f) {{
            behavior(
                    new FireSprayBehavior() {{
                        colorFrom = NHColor.lightSkyFront;
                        colorMid = NHColor.lightSkyBack;
                        radius = 4f;
                    }},
                    new FireSquareDrawer()
            );

            lifetime = 12f;
            trailEffect = FxPresets.ultFireBurn;
        }};
    }
}
