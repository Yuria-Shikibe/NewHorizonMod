package newhorizon.content.weapons.special;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.pattern.ShootPattern;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.Bullet;
import mindustry.gen.Unit;
import mindustry.graphics.Layer;
import mindustry.type.Weapon;
import newhorizon.content.*;
import newhorizon.content.bullets.UnitBullets;
import newhorizon.expand.bullets.behavior.common.CollapserAuraBehavior;
import newhorizon.expand.bullets.drawer.CollapseRingDrawer;
import newhorizon.expand.bullets.type.NHBasicBulletType;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.DrawFunc;

import static mindustry.Vars.tilesize;

public class CollapserLaserWeapon extends Weapon {
    public CollapserLaserWeapon() {
        super();
    }

    float rangeWeapon = 400f;

    @Override
    public void draw(Unit unit, WeaponMount mount) {
        float z = Draw.z();

        Tmp.v1.trns(unit.rotation, y);
        float f = 1 - mount.reload / reload;
        float rad = 12f;

        float f1 = Mathf.curve(f, 0.4f, 1f);
        Draw.z(Layer.bullet);
        Draw.color(heatColor);
        for (int i : Mathf.signs) {
            for (int j : Mathf.signs) {
                DrawFunc.tri(
                        unit.x + Tmp.v1.x,
                        unit.y + Tmp.v1.y,
                        f1 * rad / 3f + Mathf.num(j > 0) * 2f * (f1 + 1) / 2,
                        (rad * 3f + Mathf.num(j > 0) * 20f) * f1,
                        j * Time.time + 90 * i);
            }
        }

        TextureRegion arrowRegion = NHContent.arrowRegion;

        Tmp.v6.set(mount.aimX, mount.aimY).sub(unit);
        Tmp.v2
                .set(mount.aimX, mount.aimY)
                .sub(unit)
                .nor()
                .scl(Math.min(Tmp.v6.len(), rangeWeapon))
                .add(unit);

        for (int l = 0; l < 4; l++) {
            float angle = 45 + 90 * l;
            for (int i = 0; i < 4; i++) {
                Tmp.v3.trns(angle, (i - 4) * tilesize + tilesize).add(Tmp.v2);
                float fS = (100 - (Time.time + 25 * i) % 100) / 100 * f1 / 4;
                Draw.rect(
                        arrowRegion,
                        Tmp.v3.x,
                        Tmp.v3.y,
                        arrowRegion.width * fS,
                        arrowRegion.height * fS,
                        angle + 90);
            }
        }

        Lines.stroke((1.5f + Mathf.absin(Time.time + 4, 8f, 1.5f)) * f1, heatColor);
        Lines.square(Tmp.v2.x, Tmp.v2.y, 4 + Mathf.absin(8f, 4f), 45);

        Lines.stroke(rad / 2.5f * mount.heat, heatColor);
        Lines.circle(unit.x + Tmp.v1.x, unit.y + Tmp.v1.y, rad * 2 * (1 - mount.heat));

        Draw.color(heatColor);
        Fill.circle(unit.x + Tmp.v1.x, unit.y + Tmp.v1.y, f * rad);
        Lines.stroke(f * 1.5f);
        DrawFunc.circlePercentFlip(
                unit.x + Tmp.v1.x, unit.y + Tmp.v1.y, f * rad + 5, Time.time, 20f);
        Draw.color(Color.white);
        Fill.circle(unit.x + Tmp.v1.x, unit.y + Tmp.v1.y, f * rad * 0.7f);

        Draw.z(z);
    }

    @Override
    protected void shoot(Unit unit, WeaponMount mount, float shootX, float shootY, float rotation) {
        shootSound.at(shootX, shootY, Mathf.random(soundPitchMin, soundPitchMax));

        BulletType ammo = bullet;
        float lifeScl =
                ammo.scaleLife
                        ? Mathf.clamp(
                                Mathf.dst(shootX, shootY, mount.aimX, mount.aimY) / ammo.range)
                        : 1f;

        Tmp.v6.set(mount.aimX, mount.aimY).sub(unit);
        Tmp.v1
                .set(mount.aimX, mount.aimY)
                .sub(unit)
                .nor()
                .scl(Math.min(Tmp.v6.len(), rangeWeapon))
                .add(unit);

        Bullet b = bullet.create(unit, unit.team, Tmp.v1.x, Tmp.v1.y, 0);
        if (b == null) return;
        b.vel.setZero();
        b.set(Tmp.v1);
        unit.apply(shootStatus, shootStatusDuration);

        if (Vars.headless) return;
        Vec2 vec2 = new Vec2().trns(unit.rotation, y).add(unit);
        PosLightning.createEffect(vec2, b, NHColor.thurmixRed, 3, 2.5f);
        for (int i = 0; i < 5; i++) {
            Time.run(
                    i * 6f,
                    () -> {
                        FxPresets.chainLightningFade.at(
                                vec2.x, vec2.y, Mathf.random(8, 14), NHColor.thurmixRed, b);
                    });
        }

        ammo.shootEffect.at(shootX, shootY, rotation);
        ammo.smokeEffect.at(shootX, shootY, rotation);
    }

    {
        y = 25.425f;
        x = 0;
        shootY = 0;
        shoot = new ShootPattern();
        reload = 900f;
        rotateSpeed = 100f;
        rotate = true;
        top = false;
        mirror = alternate = predictTarget = false;
        heatColor = NHColor.thurmixRed;
        shootSound = NHSounds.shootArc9000;
        bullet =
                new NHBasicBulletType() {{
                    effect(480f);

                    hittable = false;
                    collides = false;
                    collidesTiles = collidesAir = collidesGround = true;
                    speed = 100f;
                    despawnHit = true;
                    keepVelocity = false;

                    splashDamageRadius = 800f;
                    splashDamage = 800f;

                    lightningDamage = 200f;
                    lightning = 36;
                    lightningLength = 60;
                    lightningLengthRand = 60;

                    rangeOverride = 400f;
                    hitShake = despawnShake = 40f;
                    drawSize = 800f;
                    hitColor = lightColor = trailColor = lightningColor = NHColor.thurmixRed;

                    fragBullets = 22;
                    fragBullet = UnitBullets.collapser_shot;
                    hitSound = NHSounds.blastArc9000;
                    hitSoundVolume = 4f;

                    fragLifeMax = 1.1f;
                    fragLifeMin = 0.7f;
                    fragVelocityMax = 0.6f;
                    fragVelocityMin = 0.2f;

                    status = NHStatusEffects.weak;
                    statusDuration = 3000f;

                    shootEffect = FxBuilder.lightningHitLarge(hitColor);
                    hitEffect = FxBuilder.hitSpark(hitColor, 240f, 220, 900, 8, 27);
                    despawnEffect = FxPresets.collapserBulletExplode;

                    behavior(new CollapserAuraBehavior());
                    behavior(new CollapseRingDrawer());
                }};
    }
}
