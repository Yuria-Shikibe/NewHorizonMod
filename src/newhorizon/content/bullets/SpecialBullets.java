package newhorizon.content.bullets;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.gen.*;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.entities.UltFire;
import newhorizon.content.NHColor;
import newhorizon.content.FxPresets;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.*;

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

        ultFireball = new FireBulletType(1f, 10) {
            {
                colorFrom = NHColor.lightSkyFront;
                colorMid = NHColor.lightSkyBack;

                lifetime = 12f;
                radius = 4f;

                trailEffect = FxPresets.ultFireBurn;
            }

            @Override
            public void draw(Bullet b) {
                Draw.color(colorFrom, colorMid, colorTo, b.fin());
                Fill.square(b.x, b.y, radius * b.fout(), 45);
                Draw.reset();
            }

            @Override
            public void update(Bullet b) {
                if (Mathf.chanceDelta(fireTrailChance)) {
                    UltFire.create(b.tileOn());
                }

                if (Mathf.chanceDelta(fireEffectChance)) {
                    trailEffect.at(b.x, b.y);
                }

                if (Mathf.chanceDelta(fireEffectChance2)) {
                    trailEffect2.at(b.x, b.y);
                }
            }
        };
    }
}
