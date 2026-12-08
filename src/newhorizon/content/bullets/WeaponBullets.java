package newhorizon.content.bullets;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Lightning;
import mindustry.entities.Units;
import mindustry.entities.bullet.FlakBulletType;
import mindustry.entities.bullet.*;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.effect.ParticleEffect;
import mindustry.gen.Bullet;
import mindustry.gen.Hitboxc;
import mindustry.gen.Sounds;
import mindustry.gen.Teamc;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import newhorizon.NHSetting;
import newhorizon.NewHorizon;
import newhorizon.content.*;
import newhorizon.expand.bullets.config.*;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.util.func.NHFunc;
import newhorizon.util.func.NHInterp;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.DrawFunc;
import newhorizon.util.graphic.EffectWrapper;
import newhorizon.util.graphic.OptionalMultiEffect;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.lineAngle;
import static arc.math.Angles.randLenVectors;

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
