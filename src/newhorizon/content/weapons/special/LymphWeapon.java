package newhorizon.content.weapons.special;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.*;

import static mindustry.Vars.*;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;
import arc.struct.IntFloatMap;
import arc.util.Time;
import arc.util.Tmp;

import mindustry.Vars;
import mindustry.entities.*;
import mindustry.entities.abilities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.part.DrawPart;
import mindustry.entities.part.RegionPart;
import mindustry.entities.pattern.*;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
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
import newhorizon.util.graphic.DrawFunc;

public class LymphWeapon extends Weapon {
    private static final float groundLayer = 74f;

    public LymphWeapon() {
        super(NewHorizon.name("lymph-weapon"));
    }

    final Color teamColor = new Color();
    final IntFloatMap drawRotAngles = new IntFloatMap();
    final IntFloatMap curRotSpeeds = new IntFloatMap();
    float drawRotAngle;

    final float baseRotSpeed = 0.5f;
    final float activeRotSpeed = 1.2f;

    {
        mirror = false;
        top = true;
        rotate = false;
        x = 0f;
        y = 0f;
        shootY = 20f;

        reload = 120f;
        shootWarmupSpeed = 0.05f;
        minWarmup = 0.6f;
        cooldownTime = 90f;
        shootSound = NHSounds.hugeShoot;
        recoil = 2f;

        parts.add(
                new RegionPart("-grab") {{
                    layerOffset = -0.001f;
                    heatLayerOffset = 0;

                    mirror = outline = true;
                    layer = groundLayer + 0.02f;
                    x = 0.5f;
                    y = 0.5f;

                    moveY = -0.5f;
                    moveRot = 40f;
                    heatLightOpacity = 0.75f;

                    heatColor = Pal.techBlue;
                    progress = PartProgress.warmup;
                    heatProgress = PartProgress.warmup.compress(0.85f, 0.975f);
                }});

        parts.add(
                new RegionPart("-grab2") {{
                    layerOffset = -0.001f;
                    heatLayerOffset = 0;

                    mirror = outline = true;
                    layer = groundLayer + 0.01f;
                    x = -1f;
                    y = -3.4f;

                    moveX = 1f;
                    moveY = 20f;
                    heatLightOpacity = 0.75f;

                    heatColor = Pal.techBlue;
                    progress = PartProgress.warmup;
                    heatProgress = PartProgress.warmup.compress(0.85f, 0.975f);
                }});

        parts.add(
                new DrawPart() {
                    float triScl = 1f;
                    float radius = 6f;
                    float forceZ = Layer.effect + 0.01f;

                    @Override
                    public void draw(PartParams params) {
                        float scale = Math.max(params.warmup, params.heat);
                        boolean active = scale > 0.0001f;
                        float z = Draw.z();
                        if (forceZ > 0f) Draw.z(forceZ);
                        float rot = params.rotation - 90f;

                        Color color =
                                Tmp.c1
                                        .set(teamColor)
                                        .lerp(Color.white, 0.1f + Mathf.absin(4f, 0.15f));

                        Tmp.v1.set(0f, 20f).rotate(rot).add(params.x, params.y);
                        float ex = Tmp.v1.x, ey = Tmp.v1.y;

                        Draw.color(color);
                        float ang = drawRotAngle;

                        for (int i : Mathf.signs) {
                            DrawFunc.tri(
                                    ex,
                                    ey,
                                    radius / 3f * triScl,
                                    radius * 2.35f * triScl,
                                    ang + 90f * i);
                        }

                        float ang2 = -drawRotAngle * 1.5f;
                        for (int i : Mathf.signs) {
                            DrawFunc.tri(
                                    ex,
                                    ey,
                                    radius / 4f * triScl,
                                    radius * 1.85f * triScl,
                                    ang2 + 90f * i);
                        }

                        if (active) {
                            float rad = (radius + Mathf.absin(Time.time, 4f, radius / 4f)) * scale;

                            Draw.color(color);
                            Fill.circle(ex, ey, rad);
                            Draw.color(Color.white);
                            Fill.circle(ex, ey, rad * 0.785f);

                            Draw.color(Color.black);
                            Fill.circle(ex, ey, rad * 0.7f);

                            Drawf.light(ex, ey, rad * 1.9f, color, 0.85f * scale);
                        }

                        Draw.reset();
                        Draw.z(z);
                    }
                });

        BulletType b = UnitBullets.guardian_lightningBall.copy();
        b.damage = 120f;
        b.speed = 3f;
        b.lifetime = 120f;
        b.lightning = 2;
        b.lightningLength = 8;
        b.lightningDamage = 30f;
        b.homingRange = 20f;
        b.homingPower = 0.05f;
        b.homingDelay = 10f;
        this.bullet = b;
    }

    @Override
    public void draw(Unit unit, WeaponMount mount) {
        teamColor.set(unit.team.color);

        int id = unit.id;
        float angle = drawRotAngles.get(id, 0f);
        float speed = curRotSpeeds.get(id, baseRotSpeed);

        if (!Vars.state.isPaused()) {
            boolean active = mount.warmup > 0.01f;
            float targetSpeed = active ? activeRotSpeed : baseRotSpeed;
            speed = Mathf.lerpDelta(speed, targetSpeed, 0.08f);
            angle += speed * Time.delta;
            drawRotAngles.put(id, angle);
            curRotSpeeds.put(id, speed);
        }

        drawRotAngle = angle;
        super.draw(unit, mount);
    }
}