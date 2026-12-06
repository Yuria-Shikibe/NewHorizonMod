package newhorizon.expand.bullets.type.raid;

import newhorizon.expand.bullets.drawer.*;

import newhorizon.expand.bullets.behavior.basic.*;
import newhorizon.expand.bullets.behavior.laser.*;
import newhorizon.expand.bullets.behavior.point.*;
import newhorizon.expand.bullets.behavior.common.*;

import arc.struct.Seq;
import mindustry.entities.Mover;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.Bullet;
import mindustry.gen.Entityc;
import newhorizon.expand.logic.RaidBulletUtil;
import newhorizon.content.bullets.AirRaidBullets;
import newhorizon.content.bullets.RaidBullets;
import newhorizon.content.bullets.SpecialBullets;
import newhorizon.content.bullets.TurretBullets;
import newhorizon.content.bullets.UnitBullets;

public class RandomRaidBulletType extends BasicRaidBulletType {
    public static final float proxySpeed = 10f;
    public static final float proxyLifetime = 120f;
    public static final Seq<BulletType> pool = new Seq<>();

    public RandomRaidBulletType() {
        speed = proxySpeed;
        lifetime = proxyLifetime;
        collides = collidesAir = collidesGround = collidesTiles = false;
        hittable = false;
        drawSize = 0;
    }

    public static boolean handles(BulletType type) {
        return type instanceof RandomRaidBulletType;
    }

    public static void initPool() {
        if (!pool.isEmpty()) return;
        pool.add(RaidBullets.raid_hydroShell, RaidBullets.raid_multiShell, RaidBullets.raid_ngtShell, RaidBullets.raid_fusionShell);
        pool.add(RaidBullets.raid_phaseShell, RaidBullets.raid_shieldDestroyer, TurretBullets.ancientArtillery_fusionEnergy, UnitBullets.nucleoid_ancientBall);
        pool.add(UnitBullets.pester_ancientShot, UnitBullets.pester_blackHole, UnitBullets.nucleoid_blackHole, UnitBullets.veil_laugra);
        pool.add(UnitBullets.collapser_shot, TurretBullets.railGun_irayrondPanel, TurretBullets.railGun_setonAlloy, TurretBullets.railGun_nodexPlate);
        pool.add(UnitBullets.declining_projectile, TurretBullets.atomSeparator_beam, TurretBullets.executor_thermoCorePositive, TurretBullets.executor_thermoCoreNegative);
        pool.add(UnitBullets.warper_bolt, AirRaidBullets.airRaider_bomb, TurretBullets.hyperBlast_linker, TurretBullets.hyperBlast);
        pool.add(TurretBullets.endOfEra_darkEnergy, TurretBullets.eternity_darkEnergy, TurretBullets.endOfEra_darkEnergy_frag, TurretBullets.synchro_zeta);
        pool.add(RaidBullets.raid_synchroThermo, TurretBullets.synchro_fusionEnergy, TurretBullets.synchro_titanium, TurretBullets.synchro_tungsten);
        pool.add(TurretBullets.multipleLauncher_titanium, TurretBullets.multipleLauncher_thorium, TurretBullets.multipleLauncher_zeta, TurretBullets.multipleLauncher_graphite);
        pool.add(TurretBullets.multipleLauncher_presstanium, SpecialBullets.ultFireball, UnitBullets.basicSkyFrag, UnitBullets.sin_annMissile);
        pool.add(UnitBullets.guardian_shot, UnitBullets.guardian_lightningBall, UnitBullets.saviour_emp, RaidBullets.raid_basic);
        pool.add(RaidBullets.raid_standard);
        pool.removeAll(type -> type == null);
    }

    public static void fire(Team team, float x, float y, float angle, float damage, float velocityScl, float dst, float aimX, float aimY) {
        if (pool.isEmpty()) initPool();
        if (pool.isEmpty()) return;
        BulletType type = pool.random();
        RaidBulletUtil.spawn(type, team, x, y, angle, damage, velocityScl, dst, aimX, aimY);
    }

    @Override
    public Bullet create(Entityc owner, Team team, float x, float y, float rotation, float damage, float velocityScl, float lifetimeScl, Object data, Mover mover, float aimX, float aimY) {
        float dst = lifetimeScl * proxySpeed * proxyLifetime;
        fire(team, x, y, rotation, damage, velocityScl, dst, aimX, aimY);
        return null;
    }
}
