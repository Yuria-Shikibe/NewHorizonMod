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
        laugra_side_turret_bullet = new NHBasicBulletType() {{
            width = 9f;
            height = 28f;
            trailWidth = 1.3f;
            trailLength = 7;

            speed = 12f;
            lifetime = 24f;
            drag = 0.015f;

            trailColor = hitColor = backColor = lightColor = lightningColor = NHColor.ancient;
            frontColor = Color.white;

            damage = 60f;

            smokeEffect = Fx.shootSmallSmoke;
            shootEffect = FxBuilder.shootCircleSmall(backColor);
            despawnEffect = FxPresets.square45_4_45;
            hitEffect = FxPresets.hitSpark;
        }};
    }
}
