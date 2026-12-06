package newhorizon.expand.units.unitType.content;

import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.abilities.RepairFieldAbility;
import mindustry.entities.bullet.BulletType;
import mindustry.entities.bullet.RailBulletType;
import mindustry.entities.pattern.ShootPattern;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.type.Weapon;
import mindustry.world.meta.BlockFlag;
import newhorizon.NewHorizon;
import newhorizon.content.FxBuilder;
import newhorizon.content.FxPresets;
import newhorizon.content.NHSounds;
import newhorizon.content.NHStatusEffects;
import newhorizon.expand.ability.passive.AccumulateAccelerate;
import newhorizon.expand.units.ai.SniperAI;
import newhorizon.expand.units.unitType.NHUnitType;

import static arc.graphics.g2d.Draw.color;
import static arc.graphics.g2d.Lines.stroke;

public class Destruction extends NHUnitType {
    public BulletType gauss = new RailBulletType() {
        {
            length = 360f;
            damage = 300f;

            hitColor = Pal.techBlue;
            hitEffect = endEffect = Fx.hitBulletColor;
            pierceDamageFactor = 0.4f;

            status = NHStatusEffects.emp1;
            statusDuration = 180f;

            smokeEffect = Fx.colorSpark;

            endEffect = FxPresets.triEnd;

            shootEffect = FxPresets.triShoot;

            lineEffect = FxBuilder.triLine(40, 2f, 1200f);
        }

        @Override
        public void hitTile(Bullet b, Building build, float x, float y, float initialHealth, boolean direct) {
            super.hitTile(b, build, x, y, initialHealth, direct);

            build.applySlowdown(0.25f, 180f);
        }
    };

    public Destruction() {
        super("destruction");

        outlineColor = grayOutline;

        aiController = SniperAI::new;

        weapons.addAll(
                new Weapon(NewHorizon.name("gauss-cannon")) {{
                    alternate = mirror = top = rotate = true;
                    rotationLimit = 10f;

                    x = 15f;
                    y = 2f;
                    recoil = 3f;
                    shootCone = 20f;
                    reload = 25f;
                    shoot = new ShootPattern();
                    inaccuracy = 6f;
                    shake = 5f;
                    shootY = 5f;
                    ejectEffect = Fx.none;
                    predictTarget = false;
                    bullet = gauss;

                    shootSound = NHSounds.shootCoil2;
                }},
                new Weapon(NewHorizon.name("gauss-cannon")) {{
                    alternate = mirror = top = rotate = true;
                    rotationLimit = 30f;

                    x = 30f;
                    y = -5f;
                    recoil = 3f;
                    shootCone = 15f;
                    reload = 25f;
                    inaccuracy = 6f;
                    shake = 5f;
                    shootY = 5f;
                    ejectEffect = Fx.none;
                    predictTarget = false;
                    bullet = gauss;

                    shootSound = NHSounds.shootCoil1;
                }}
        );

        armor = 15.0f;
        health = 15000.0f;
        speed = 3f;
        rotateSpeed = 1.0f;
        accel = 0.04f;
        drag = 0.02f;
        engineOffset = 13f;
        engineSize = 9f;
        hitSize = 36.0f;
        buildBeamOffset = 15f;
        ammoCapacity = 800;

        flying = true;
        drawShields = false;
        lowAltitude = true;
        singleTarget = false;

        abilities.add(
                new RepairFieldAbility(500f, 160f, 240f) {{
                    healEffect = FxPresets.healEffectSky;
                    activeEffect = FxPresets.activeEffectSky;
                }},
                //new RepulsionWaveAbility()
                new AccumulateAccelerate()
        );

        trailLength = 30;
        trailScl = 0.8f;

        targetFlags = new BlockFlag[]{BlockFlag.turret, BlockFlag.factory, BlockFlag.reactor, BlockFlag.generator, BlockFlag.core, null};
    }
}
