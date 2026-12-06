package newhorizon.content.weapons.special;

import static arc.graphics.g2d.Lines.*;

import static mindustry.Vars.*;

import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.util.Time;
import arc.util.Tmp;

import mindustry.audio.SoundLoop;
import mindustry.content.Fx;
import mindustry.entities.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.pattern.*;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.*;
import mindustry.graphics.Layer;
import mindustry.type.Weapon;

import newhorizon.NewHorizon;
import newhorizon.content.*;
import newhorizon.content.bullets.UnitBullets;
import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;
import newhorizon.expand.bullets.drawer.*;
import newhorizon.expand.bullets.trail.*;
import newhorizon.expand.bullets.type.*;

public class MainCannonWeapon extends Weapon {
    public MainCannonWeapon() {
        super(NewHorizon.name("main-cannon"));
    }

    {
        rotate = true;
        mirror = false;
        alternate = false;
        cooldownTime = 240f;
        recoil = 7f;

        inaccuracy = 4f;
        velocityRnd = 0.075f;

        shoot =
                new ShootPattern() {{
                    shots = 3;
                    firstShotDelay = 280f;
                    shotDelay = 20f;
                }};

        rotateSpeed = 1f;
        shootSound = NHSounds.shootFlak6;
        shootCone = 5f;
        shootY = 6f;
        reload = 300f;
        shake = 7f;
        ejectEffect = Fx.blastsmoke;
        bullet = UnitBullets.declining_projectile;

        // parts.add(new RegionPart(NewHorizon.name("main-cannon-barrel")){{
        //	top = true;
        //	outline = true;
        //	moveY = -4;
        //	heatLayerOffset = 0;
        //	heatLightOpacity = 0.4f;
        //	progress = PartProgress.recoil;
        //	heatColor = NHColor.ancientHeat;
        // }});
    }

    @Override
    public void draw(Unit unit, WeaponMount mount) {
        super.draw(unit, mount);

        if (!unit.isLocal()) return;

        float z = Draw.z(),
                rotation = unit.rotation - 90f,
                weaponRotation = rotation + (rotate ? mount.rotation : 0),
                fin = Mathf.clamp(1 - (mount.reload - 10f) / reload),
                wx =
                        unit.x
                                + Angles.trnsx(rotation, x, y)
                                + Angles.trnsx(weaponRotation, 0, recoil),
                wy =
                        unit.y
                                + Angles.trnsy(rotation, x, y)
                                + Angles.trnsy(weaponRotation, 0, recoil);

        if (fin == 1f) return;

        TextureRegion arrowRegion = NHContent.arrowRegion;

        Draw.z(Layer.bullet);
        Draw.color(bullet.hitColor);

        float railF =
                Mathf.curve(Interp.pow2Out.apply(fin), 0f, 0.25f)
                        * Mathf.curve(Interp.pow4Out.apply(1 - fin), 0f, 0.1f)
                        * fin;

        float length = Math.min(bullet.range, Mathf.dst(wx, wy, unit.aimX, unit.aimY));
        float spacing = 25f;
        for (int i = 0; i <= length / spacing; i++) {
            Tmp.v1.trns(
                    weaponRotation + 90f,
                    i * spacing * Mathf.curve(Interp.pow4Out.apply(1 - fin), 0f, 0.1f) + shootY);
            float f =
                    Interp.pow3Out.apply(Mathf.clamp((fin * length - i * spacing) / spacing))
                            * (0.6f + railF * 0.4f)
                            * 0.8f;
            Draw.rect(
                    arrowRegion,
                    wx + Tmp.v1.x,
                    wy + Tmp.v1.y,
                    arrowRegion.width * Draw.scl * f,
                    arrowRegion.height * Draw.scl * f,
                    weaponRotation);
        }

        Tmp.v1.trns(weaponRotation + 90f, 0f, (2 - railF) * 5f);
        Tmp.v2.trns(weaponRotation + 90f, shootY);
        Lines.stroke(railF * 2f);
        for (int i : Mathf.signs) {
            Lines.lineAngle(
                    wx + Tmp.v1.x * i + Tmp.v2.x,
                    wy + Tmp.v1.y * i + Tmp.v2.y,
                    weaponRotation + 90f,
                    length
                            * (0.75f + railF / 4f)
                            * Mathf.curve(
                                    Interp.pow5Out.apply(1 - fin)
                                            * Mathf.curve(Interp.pow4Out.apply(1 - fin), 0f, 0.1f),
                                    0f,
                                    0.1f));
        }

        Draw.reset();
        Draw.z(z);
    }

    public void update(Unit unit, WeaponMount mount) {
        boolean can = unit.canShoot();
        float lastReload = mount.reload;
        mount.reload = Math.max(mount.reload - Time.delta * unit.reloadMultiplier, 0);
        mount.recoil = Mathf.approachDelta(mount.recoil, 0, unit.reloadMultiplier / recoilTime);
        if (recoils > 0) {
            if (mount.recoils == null) mount.recoils = new float[recoils];
            for (int i = 0; i < recoils; i++) {
                mount.recoils[i] =
                        Mathf.approachDelta(
                                mount.recoils[i], 0, unit.reloadMultiplier / recoilTime);
            }
        }
        mount.smoothReload =
                Mathf.lerpDelta(mount.smoothReload, mount.reload / reload, smoothReloadSpeed);
        mount.charge =
                mount.charging && shoot.firstShotDelay > 0
                        ? Mathf.approachDelta(mount.charge, 1, 1 / shoot.firstShotDelay)
                        : 0;

        float warmupTarget =
                (can && mount.shoot) || (continuous && mount.bullet != null) || mount.charging
                        ? 1f
                        : 0f;
        if (linearWarmup) {
            mount.warmup = Mathf.approachDelta(mount.warmup, warmupTarget, shootWarmupSpeed);
        } else {
            mount.warmup = Mathf.lerpDelta(mount.warmup, warmupTarget, shootWarmupSpeed);
        }

        // rotate if applicable
        if (can) {
            mount.targetRotation =
                    Angles.angle(unit.x, unit.y, unit.aimX, unit.aimY) - unit.rotation;
            mount.rotation =
                    Angles.moveToward(
                            mount.rotation, mount.targetRotation, rotateSpeed * Time.delta);
        }

        float weaponRotation = unit.rotation - 90 + (rotate ? mount.rotation : baseRotation),
                mountX = unit.x + Angles.trnsx(unit.rotation - 90, x, y),
                mountY = unit.y + Angles.trnsy(unit.rotation - 90, x, y),
                bulletX = mountX + Angles.trnsx(weaponRotation, this.shootX, this.shootY),
                bulletY = mountY + Angles.trnsy(weaponRotation, this.shootX, this.shootY),
                shootAngle = bulletRotation(unit, mount, bulletX, bulletY);

        // find a new target
        if (!controllable && autoTarget) {
            if ((mount.retarget -= Time.delta) <= 0f) {
                mount.target =
                        findTarget(
                                unit,
                                mountX,
                                mountY,
                                bullet.range,
                                bullet.collidesAir,
                                bullet.collidesGround);
                mount.retarget = mount.target == null ? targetInterval : targetSwitchInterval;
            }

            if (mount.target != null
                    && checkTarget(unit, mount.target, mountX, mountY, bullet.range)) {
                mount.target = null;
                    }

            boolean shoot = false;

            if (mount.target != null) {
                shoot =
                        mount.target.within(
                                        mountX,
                                        mountY,
                                        bullet.range
                                                + Math.abs(shootY)
                                                + (mount.target instanceof Sized
                                                        ? ((Sized) mount.target).hitSize() / 2f
                                                        : 0f))
                                && can;

                if (predictTarget) {
                    Vec2 to = Predict.intercept(unit, mount.target, bullet.speed);
                    mount.aimX = to.x;
                    mount.aimY = to.y;
                } else {
                    mount.aimX = mount.target.x();
                    mount.aimY = mount.target.y();
                }
            }

            mount.shoot = mount.rotate = shoot;

            // note that shooting state is not affected, as these cannot be controlled
            // logic will return shooting as false even if these return true, which is fine
        }

        if (alwaysShooting) mount.shoot = true;

        // update continuous state
        if (continuous && mount.bullet != null) {
            if (!mount.bullet.isAdded()
                    || mount.bullet.time >= mount.bullet.lifetime
                    || mount.bullet.type != bullet) {
                mount.bullet = null;
                    } else {
                mount.bullet.rotation(weaponRotation + 90);
                mount.bullet.set(bulletX, bulletY);
                mount.reload = reload;
                mount.recoil = 1f;
                unit.vel.add(
                        Tmp.v1.trns(unit.rotation + 180f, mount.bullet.type.recoil * Time.delta));
                if (shootSound != Sounds.none && !headless) {
                    if (mount.sound == null) mount.sound = new SoundLoop(shootSound, 1f);
                    mount.sound.update(bulletX, bulletY, true);
                }

                if (alwaysContinuous && mount.shoot) {
                    mount.bullet.time =
                            mount.bullet.lifetime
                                    * mount.bullet.type.optimalLifeFract
                                    * mount.warmup;
                    mount.bullet.keepAlive = true;

                    unit.apply(shootStatus, shootStatusDuration);
                }
                    }
        } else {
            // heat decreases when not firing
            mount.heat =
                    Math.max(mount.heat - Time.delta * unit.reloadMultiplier / cooldownTime, 0);

            if (mount.sound != null) {
                mount.sound.update(bulletX, bulletY, false);
            }
        }

        // flip weapon shoot side for alternating weapons
        boolean wasFlipped = mount.side;
        if (otherSide != -1
                && alternate
                && mount.side == flipSprite
                && mount.reload <= reload / 2f
                && lastReload > reload / 2f) {
            unit.mounts[otherSide].side = !unit.mounts[otherSide].side;
            mount.side = !mount.side;
                }

        // shoot if applicable
        if (mount.shoot
                && // must be shooting
                can
                && // must be able to shoot
                !(bullet.killShooter && mount.totalShots > 0)
                && // if the bullet kills the shooter, you should only ever be able to shoot once
                (!alternate || wasFlipped == flipSprite)
                && mount.warmup >= minWarmup
                && // must be warmed up
                unit.vel.len() >= minShootVelocity
                && // check velocity requirements
                (mount.reload <= 0.0001f || (alwaysContinuous && mount.bullet == null))
                && // reload has to be 0, or it has to be an always-continuous weapon
                (alwaysShooting
                        || Angles.within(
                                rotate ? mount.rotation : unit.rotation + baseRotation,
                                mount.targetRotation,
                                shootCone)) // has to be within the cone
        ) {
            shoot(unit, mount, bulletX, bulletY, shootAngle);

            mount.reload = reload;
        }
    }
}