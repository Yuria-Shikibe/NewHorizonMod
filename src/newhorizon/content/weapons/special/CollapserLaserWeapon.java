package newhorizon.content.weapons.special;

import static arc.graphics.g2d.Lines.*;

import static mindustry.Vars.*;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;

import mindustry.Vars;
import mindustry.content.StatusEffects;
import mindustry.entities.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.pattern.*;
import mindustry.entities.units.WeaponMount;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.type.Weapon;

import newhorizon.NHSetting;
import newhorizon.content.*;
import newhorizon.content.bullets.UnitBullets;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;
import newhorizon.util.func.NHFunc;
import newhorizon.util.game.PosLightning;
import newhorizon.util.graphic.DrawFunc;

public class CollapserLaserWeapon extends Weapon {
    public CollapserLaserWeapon() {
        super();
    }

    float rangeWeapon = 520f;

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
                new EffectBulletType(480f) {
                    final Seq<Teamc> targetScratch = new Seq<>();

                    @Override
                    protected float calculateRange() {
                        return rangeWeapon;
                    }

                    @Override
                    public void despawned(Bullet b) {
                        super.despawned(b);

                        Vec2 vec = new Vec2().set(b);

                        float damageMulti = b.damageMultiplier();
                        Team team = b.team;
                        for (int i = 0; i < splashDamageRadius / (tilesize * 3.5f); i++) {
                            int finalI = i;
                            Time.run(
                                    i
                                            * despawnEffect.lifetime
                                            / (splashDamageRadius / (tilesize * 2)),
                                    () -> {
                                        Damage.damage(
                                                team,
                                                vec.x,
                                                vec.y,
                                                tilesize * (finalI + 6),
                                                splashDamage * damageMulti,
                                                true);
                                    });
                        }

                        Units.nearby(
                                team,
                                vec.x,
                                vec.y,
                                splashDamageRadius * 2,
                                u -> {
                                    u.heal((1 - u.healthf()) / 3 * u.maxHealth());
                                    u.apply(StatusEffects.overclock, 360f);
                                });

                        Units.nearbyEnemies(
                                team,
                                vec.x,
                                vec.y,
                                splashDamageRadius * 2,
                                u -> {
                                    u.apply(NHStatusEffects.scannerDown, 600f);
                                });

                        if (!NHSetting.enableDetails()) return;
                        float rad = 120;
                        float spacing = 2.5f;

                        for (int k = 0;
                                k
                                        < (despawnEffect.lifetime
                                                        - FxPresets.chainLightningFadeReversed
                                                                .lifetime)
                                                / spacing;
                                k++) {
                            Time.run(
                                    k * spacing,
                                    () -> {
                                        for (int j : Mathf.signs) {
                                            Vec2 v =
                                                    Tmp.v6
                                                            .rnd(rad * 2 + Mathf.random(rad * 4))
                                                            .add(vec);
                                            (j > 0
                                                            ? FxPresets.chainLightningFade
                                                            : FxPresets.chainLightningFadeReversed)
                                                    .at(v.x, v.y, 12f, hitColor, vec);
                                        }
                                    });
                                }
                    }

                    @Override
                    public void update(Bullet b) {
                        float rad = 120;

                        Effect.shake(8 * b.fin(), 6, b);

                        if (b.timer(1, 12)) {
                            targetScratch.clear();

                            Units.nearbyEnemies(
                                    b.team,
                                    b.x,
                                    b.y,
                                    rad * 2.5f * (1 + b.fin()) / 2,
                                    targetScratch::add);

                            Units.nearbyBuildings(
                                    b.x,
                                    b.y,
                                    rad * 2.5f * (1 + b.fin()) / 2,
                                    e -> {
                                        if (e.team != b.team) targetScratch.add(e);
                                    });

                            targetScratch.shuffle();
                            targetScratch.truncate(15);

                            for (Teamc e : targetScratch) {
                                PosLightning.create(
                                        b,
                                        b.team,
                                        b,
                                        e,
                                        lightningColor,
                                        false,
                                        lightningDamage,
                                        5 + Mathf.random(5),
                                        PosLightning.WIDTH,
                                        1,
                                        p -> {
                                            FxPresets.lightningHitSmall.at(
                                                    p.getX(), p.getY(), 0, lightningColor);
                                        });
                            }
                        }

                        if (NHSetting.enableDetails()
                                && b.lifetime() - b.time()
                                        > FxPresets.chainLightningFadeReversed.lifetime)
                            for (int i = 0; i < 2; i++) {
                                if (Mathf.chanceDelta(0.2 * Mathf.curve(b.fin(), 0, 0.8f))) {
                                    for (int j : Mathf.signs) {
                                        Sounds.shootArc.at(b.x, b.y, 1f, 0.3f);
                                        Vec2 v =
                                                Tmp.v6
                                                        .rnd(
                                                                rad / 2
                                                                        + Mathf.random(rad * 2)
                                                                                * (1
                                                                                        + Mathf
                                                                                                .curve(
                                                                                                        b
                                                                                                                .fin(),
                                                                                                        0,
                                                                                                        0.9f))
                                                                                / 1.5f)
                                                        .add(b);
                                        (j > 0
                                                        ? FxPresets.chainLightningFade
                                                        : FxPresets.chainLightningFadeReversed)
                                                .at(v.x, v.y, 12f, hitColor, b);
                                    }
                                }
                            }

                        if (b.fin() > 0.05f && Mathf.chanceDelta(b.fin() * 0.3f + 0.02f)) {
                            NHSounds.shootBlaster1.at(b.x, b.y, 1f, 0.3f);
                            Tmp.v1.rnd(rad / 4 * b.fin());
                            FxPresets.shuttleLerp.at(
                                    b.x + Tmp.v1.x,
                                    b.y + Tmp.v1.y,
                                    Tmp.v1.angle(),
                                    hitColor,
                                    Mathf.random(rad, rad * 3f)
                                            * (Mathf.curve(b.fin(Interp.pow2In), 0, 0.7f) + 2)
                                            / 3);
                        }
                    }

                    @Override
                    public void draw(Bullet b) {
                        float fin = Mathf.curve(b.fin(), 0, 0.02f);
                        float f = fin * Mathf.curve(b.fout(), 0f, 0.1f);
                        float rad = 120;

                        float z = Draw.z();

                        float circleF = (b.fout(Interp.pow2In) + 1) / 2;

                        Draw.color(hitColor);
                        Lines.stroke(rad / 20 * b.fin());
                        Lines.circle(b.x, b.y, rad * b.fout(Interp.pow3In));
                        Lines.circle(
                                b.x,
                                b.y,
                                b.fin(Interp.circleOut)
                                        * rad
                                        * 3f
                                        * Mathf.curve(b.fout(), 0, 0.05f));

                        Rand rand = NHFunc.rand;
                        rand.setSeed(b.id);
                        for (int i = 0; i < (int) (rad / 3); i++) {
                            Tmp.v1.trns(
                                    rand.random(360f)
                                            + rand.range(1f) * rad / 5 * b.fin(Interp.pow2Out),
                                    rad / 2.05f * circleF
                                            + rand.random(
                                                    rad * (1 + b.fin(Interp.circleOut)) / 1.8f));
                            float angle = Tmp.v1.angle();
                            DrawFunc.tri(
                                    b.x + Tmp.v1.x,
                                    b.y + Tmp.v1.y,
                                    (b.fin() + 1) / 2 * 28 + rand.random(0, 8),
                                    rad / 16 * (b.fin(Interp.exp5In) + 0.25f),
                                    angle);
                            DrawFunc.tri(
                                    b.x + Tmp.v1.x,
                                    b.y + Tmp.v1.y,
                                    (b.fin() + 1) / 2 * 12 + rand.random(0, 2),
                                    rad / 12 * (b.fin(Interp.exp5In) + 0.5f) / 1.2f,
                                    angle - 180);
                        }

                        Angles.randLenVectors(
                                b.id + 1,
                                (int) (rad / 3),
                                rad / 4 * circleF,
                                rad * (1 + b.fin(Interp.pow3Out)) / 3,
                                (x, y) -> {
                                    float angle = Mathf.angle(x, y);
                                    DrawFunc.tri(
                                            b.x + x,
                                            b.y + y,
                                            rad / 8 * (1 + b.fout()) / 2.2f,
                                            (b.fout() * 3 + 1) / 3 * 25
                                                    + rand.random(4, 12)
                                                            * (b.fout(Interp.circleOut) + 1)
                                                            / 2,
                                            angle);
                                    DrawFunc.tri(
                                            b.x + x,
                                            b.y + y,
                                            rad / 8 * (1 + b.fout()) / 2.2f,
                                            (b.fout() * 3 + 1) / 3 * 9
                                                    + rand.random(0, 2) * (b.fin() + 1) / 2,
                                            angle - 180);
                                });

                        Drawf.light(b.x, b.y, rad * f * (b.fin() + 1) * 2, Draw.getColor(), 0.7f);

                        Draw.z(Layer.effect + 0.001f);
                        Draw.color(hitColor);
                        Fill.circle(b.x, b.y, rad * fin * circleF / 2f);
                        Draw.color(NHColor.thurmixRedDark);
                        Fill.circle(b.x, b.y, rad * fin * circleF * 0.75f / 2f);
                        Draw.z(Layer.bullet - 0.1f);
                        Draw.color(NHColor.thurmixRedDark);
                        Fill.circle(b.x, b.y, rad * fin * circleF * 0.8f / 2f);
                        Draw.z(z);
                    }

                    {
                        hittable = false;
                        collides = false;
                        collidesTiles = collidesAir = collidesGround = true;
                        speed = 100;

                        despawnHit = true;
                        keepVelocity = false;

                        splashDamageRadius = 800f;
                        splashDamage = 800f;

                        lightningDamage = 200f;
                        lightning = 36;
                        lightningLength = 60;
                        lightningLengthRand = 60;

                        rangeWeapon = 400f;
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
                    }
                };
    }
}
