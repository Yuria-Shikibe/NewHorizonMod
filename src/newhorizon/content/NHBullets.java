package newhorizon.content;

import mindustry.entities.bullet.BulletType;
import mindustry.gen.Sounds;
import newhorizon.NewHorizon;
import newhorizon.content.bullets.AirRaidBullets;
import newhorizon.content.bullets.RaidBullets;
import newhorizon.content.bullets.SpecialBullets;
import newhorizon.content.bullets.TurretBullets;
import newhorizon.content.bullets.UnitBullets;
import newhorizon.content.bullets.WeaponBullets;
import newhorizon.content.bullets.VanillaTurretBullets;
import newhorizon.expand.bullets.behavior.common.LightningLinkerPreset;
import newhorizon.expand.bullets.type.NHBasicBulletType;

public class NHBullets {
    public static String CIRCLE_BOLT, STRIKE, MISSILE_LARGE = "missile-large", MINE_BULLET = "mine-bullet";

    public static void load() {
        CIRCLE_BOLT = NewHorizon.name("circle-bolt");
        STRIKE = NewHorizon.name("strike");

        TurretBullets.load();
        SpecialBullets.load();
        UnitBullets.load();
        AirRaidBullets.load();
        RaidBullets.load();
        VanillaTurretBullets.load();
        WeaponBullets.load();
    }

    public static void frag(BulletType parent, BulletType frag, int amount, float spread, float angle) {
        parent.fragBullet = frag;
        parent.fragBullets = amount;
        parent.fragSpread = spread;
        parent.fragAngle = angle;
    }

    public static void frag(BulletType parent, BulletType frag, int amount, float lifeMin, float lifeMax, float velocityMin, float velocityMax) {
        parent.fragBullet = frag;
        parent.fragBullets = amount;
        parent.fragLifeMin = lifeMin;
        parent.fragLifeMax = lifeMax;
        parent.fragVelocityMin = velocityMin;
        parent.fragVelocityMax = velocityMax;
    }

    public static void frag(
            BulletType parent,
            BulletType frag,
            int amount,
            float spread,
            float angle,
            float lifeMin,
            float lifeMax,
            float velocityMin,
            float velocityMax
    ) {
        frag(parent, frag, amount, lifeMin, lifeMax, velocityMin, velocityMax);
        parent.fragSpread = spread;
        parent.fragAngle = angle;
    }

    public static void loadArc9000Variant() {
        NHBasicBulletType variant = (NHBasicBulletType) TurretBullets.endOfEra_darkEnergy.copy();
        LightningLinkerPreset preset = LightningLinkerPreset.find(variant);
        if (preset != null) preset.randomGenerateSound = Sounds.explosionQuad;
        TurretBullets.eternity_darkEnergy.fragBullet = variant;
    }
}
