package newhorizon.expand.logic;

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
import arc.audio.Sound;
import arc.graphics.Color;
import arc.math.Mathf;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.bullet.BulletType;
import mindustry.game.Team;
import mindustry.gen.Sounds;
import newhorizon.NewHorizon;
import newhorizon.expand.net.NHCall;
import newhorizon.content.FxBuilder;
import newhorizon.expand.bullets.behavior.common.AccelBehavior;
import newhorizon.expand.bullets.behavior.common.LightningLinkerPreset;
import newhorizon.expand.bullets.type.raid.RandomRaidBulletType;
import newhorizon.expand.game.RaidLogic;
import newhorizon.content.bullets.AirRaidBullets;
import newhorizon.content.bullets.RaidBullets;
import newhorizon.content.bullets.SpecialBullets;
import newhorizon.content.bullets.TurretBullets;
import newhorizon.content.bullets.UnitBullets;

import static mindustry.Vars.content;
import static mindustry.Vars.net;

public class RaidBulletUtil {
    public static final int RANDOM_RAID_ID = 666;

    public static boolean isRandomId(int type) {
        return type == RANDOM_RAID_ID || type == 11;
    }

    public static boolean isRandomType(BulletType type) {
        return RandomRaidBulletType.handles(type);
    }

    public static BulletType resolve(int type) {
        if (isRandomId(type)) return (new RandomRaidBulletType());
        if (type < 10000) {
            return switch (type) {
                case 1 -> RaidBullets.raid_defaultLight;
                case 2 -> RaidBullets.raid_defaultMedium;
                case 3 -> RaidBullets.raid_defaultHeavy;
                case 4 -> TurretBullets.railGun_setonAlloy;
                case 5 -> TurretBullets.railGun_nodexPlate;
                case 6 -> RaidBullets.raid_empShell;
                case 7 -> RaidBullets.raid_shieldDestroyer;
                case 8 -> TurretBullets.ancientArtillery_fusionEnergy;
                case 9 -> RaidBullets.raid_zetaRound;
                case 10 -> RaidBullets.raid_empMissile;
                default -> TurretBullets.railGun_irayrondPanel;
            };
        }
        BulletType bt = content.bullet(type - 10000);
        if (bt != null) return bt;
        return content.bullet(0);
    }

    public static float raidRange(BulletType type) {
        if (type.range > 0f) return type.range;
        LightningLinkerPreset linker = LightningLinkerPreset.find(type);
        if (linker != null && linker.range > 0f) return linker.range;
        return type.speed * type.lifetime;
    }

    public static float estimateTravel(BulletType type) {
        if (type == null) return 1f;
        AccelBehavior accelModule = AccelBehavior.find(type);
        if (accelModule != null) {
            return estimateAccelTravel(type, accelModule);
        }
        if (type.speed > 0.001f && type.lifetime > 0.001f) {
            return type.speed * type.lifetime;
        }
        LightningLinkerPreset linker = LightningLinkerPreset.find(type);
        if (linker != null && linker.range > 0f) {
            return linker.range;
        }
        return Math.max(type.range, 1f);
    }

    private static float estimateAccelTravel(BulletType type, AccelBehavior accel) {
        if (type.lifetime <= 0.001f) return 1f;
        if (accel.accelerateBegin >= 1f || Math.abs(accel.velocityIncrease) < 0.001f) {
            float v = accel.velocityBegin > 0.001f ? accel.velocityBegin : Math.max(type.speed, 0.1f);
            return v * type.lifetime;
        }
        float cal = 0f;
        for (float i = 0f; i <= 1f; i += 0.05f) {
            float s = accel.velocityBegin
                    + accel.accelInterp.apply(Mathf.curve(i, accel.accelerateBegin, accel.accelerateEnd)) * accel.velocityIncrease;
            cal += Math.max(s, 0f) * type.lifetime * 0.05f;
        }
        return Math.max(cal, 0.1f);
    }

    public static float lifetimeScl(BulletType type, float dst) {
        if (type == null || dst <= 0f) return 1f;
        float travel = estimateTravel(type);
        if (travel <= 0.001f) return 1f;
        return dst / travel;
    }

    public static BulletType prepareForRaid(BulletType type) {
        if (type == null) return null;
        BulletType copy = type.copy();
        copy.collideFloor = false;
        copy.shootSound = raidSound(copy.shootSound);
        copy.hitSound = raidSound(copy.hitSound);
        copy.despawnSound = raidSound(copy.despawnSound);
        copy.healSound = raidSound(copy.healSound);

        LightningLinkerPreset preset = LightningLinkerPreset.find(copy);
        if (preset != null) {
            preset.randomGenerateSound = raidSound(preset.randomGenerateSound);
            copy.collidesTiles = false;
            copy.drag = 0f;
            copy.scaleLife = false;
            return copy;
        }

        copy.scaleLife = true;
        AccelBehavior accelModule = AccelBehavior.find(copy);
        if (accelModule != null) {
            if (accelModule.velocityIncrease > 0.001f) {
                float begin = accelModule.velocityBegin > 0.001f ? accelModule.velocityBegin : Math.max(copy.speed, 0.1f);
                accelModule.velocityBegin = begin + accelModule.velocityIncrease * 0.5f;
                accelModule.velocityIncrease = 0f;
                accelModule.disableAccel();
                copy.speed = accelModule.velocityBegin;
            }
        }
        return copy;
    }

    private static Sound raidSound(Sound sound) {
        return sound == Sounds.beamPlasma ? Sounds.explosionQuad : sound;
    }

    public static void spawn(BulletType type, Team team, float x, float y, float angle, float damage, float velocityScl, float dst, float aimX, float aimY) {
        spawn(type, team, x, y, angle, damage, velocityScl, dst, aimX, aimY, null);
    }

    public static void spawn(BulletType type, Team team, float x, float y, float angle, float damage, float velocityScl, float dst, float aimX, float aimY, BulletType syncAs) {
        if (RaidLogic.isRemoteClient()) return;
        if (type == null || team == null) return;
        if (isRandomType(type)) {
            RandomRaidBulletType.fire(team, x, y, angle, damage, velocityScl, dst, aimX, aimY);
            return;
        }
        BulletType prepared = prepareForRaid(type);
        float lifeScl = lifetimeScl(prepared, dst);
        prepared.create(null, team, x, y, angle, damage, velocityScl, lifeScl, null, null, aimX, aimY);
        if (net.server() && net.active()) {
            BulletType syncType = resolveSyncType(type, syncAs);
            if (syncType != null) {
                int lightning = prepared.lightning;
                int lightningLength = prepared.lightningLength;
                float lightningDamage = prepared.lightningDamage;
                if (lightning <= 0 || lightningLength <= 0) {
                    lightning = 0;
                    lightningLength = 0;
                    lightningDamage = 0f;
                }
                NHCall.syncRaidBullet(syncType, team, x, y, angle, damage, velocityScl, lifeScl, aimX, aimY, raidTint(type), lightning, lightningLength, lightningDamage, prepared.speed, prepared.lifetime);
            }
        }
    }

    private static Color raidTint(BulletType type) {
        if (type == null) return Color.white;
        if (type.hitColor != null && !type.hitColor.equals(Color.white)) return type.hitColor;
        if (type.trailColor != null && !type.trailColor.equals(Color.white)) return type.trailColor;
        if (type instanceof BasicBulletType basic && basic.backColor != null) return basic.backColor;
        return Color.white;
    }

    private static BulletType resolveSyncType(BulletType type, BulletType syncAs) {
        if (syncAs != null) {
            BulletType fromKey = content.bullet(syncAs.id);
            if (fromKey != null) return fromKey;
        }
        if (type != null) {
            BulletType fromType = content.bullet(type.id);
            if (fromType != null) return fromType;
        }
        return syncAs != null ? syncAs : type;
    }

    public static void createSynced(BulletType type, Team team, float x, float y, float angle, float damage, float velocityScl, float lifetimeScl, float aimX, float aimY) {
        createSynced(type, team, x, y, angle, damage, velocityScl, lifetimeScl, aimX, aimY, null, 0, 0, 0f, 0f, 0f);
    }

    public static void createSynced(BulletType type, Team team, float x, float y, float angle, float damage, float velocityScl, float lifetimeScl, float aimX, float aimY, Color tint) {
        createSynced(type, team, x, y, angle, damage, velocityScl, lifetimeScl, aimX, aimY, tint, 0, 0, 0f, 0f, 0f);
    }

    public static void createSynced(BulletType type, Team team, float x, float y, float angle, float damage, float velocityScl, float lifetimeScl, float aimX, float aimY, Color tint, int lightning, int lightningLength, float lightningDamage) {
        createSynced(type, team, x, y, angle, damage, velocityScl, lifetimeScl, aimX, aimY, tint, lightning, lightningLength, lightningDamage, 0f, 0f);
    }

    public static void createSynced(BulletType type, Team team, float x, float y, float angle, float damage, float velocityScl, float lifetimeScl, float aimX, float aimY, Color tint, int lightning, int lightningLength, float lightningDamage, float bulletSpeed, float bulletLifetime) {
        if (type == null || team == null) return;
        BulletType bt = prepareForRaid(type);
        if (tint != null && !tint.equals(Color.white)) {
            bt = applyRaidTint(bt, tint);
        }
        applySyncedMotion(bt, bulletSpeed, bulletLifetime);
        applySyncedLightning(bt, lightning, lightningLength, lightningDamage);
        bt.create(null, team, x, y, angle, damage, velocityScl, lifetimeScl, null, null, aimX, aimY);
    }

    private static void applySyncedMotion(BulletType type, float bulletSpeed, float bulletLifetime) {
        if (type == null) return;
        if (bulletSpeed > 0.001f) {
            type.speed = bulletSpeed;
        }
        if (bulletLifetime > 0.001f) {
            type.lifetime = bulletLifetime;
        }
        AccelBehavior accelModule = AccelBehavior.find(type);
        if (accelModule != null) {
            accelModule.velocityBegin = type.speed;
            accelModule.velocityIncrease = 0f;
            accelModule.disableAccel();
        }
        if (LightningLinkerPreset.find(type) == null) {
            type.scaleLife = true;
            type.range = type.speed * type.lifetime;
        }
    }

    private static void applySyncedLightning(BulletType type, int lightning, int lightningLength, float lightningDamage) {
        if (type == null) return;
        if (lightning <= 0 || lightningLength <= 0) {
            type.lightning = 0;
            type.lightningLength = 0;
            type.lightningLengthRand = 0;
            type.lightningDamage = 0f;
        } else {
            type.lightning = lightning;
            type.lightningLength = lightningLength;
            type.lightningLengthRand = Math.max(0, lightningLength / 3);
            type.lightningDamage = Math.max(lightningDamage, 0f);
        }
        if (type.fragBullet != null) {
            BulletType frag = type.fragBullet.copy();
            frag.lightning = 0;
            frag.lightningLength = 0;
            frag.lightningLengthRand = 0;
            frag.lightningDamage = 0f;
            boolean shareInterval = type.intervalBullet == type.fragBullet;
            type.fragBullet = frag;
            if (shareInterval) type.intervalBullet = frag;
        }
        if (type.intervalBullet != null && type.intervalBullet != type.fragBullet) {
            BulletType interval = type.intervalBullet.copy();
            interval.lightning = 0;
            interval.lightningLength = 0;
            interval.lightningLengthRand = 0;
            interval.lightningDamage = 0f;
            type.intervalBullet = interval;
        }
    }

    public static BulletType applyRaidTint(BulletType type, Color tint) {
        if (type == null || tint == null) return type;
        BulletType copy = type.copy();
        Color back = tint.cpy();
        Color front = tint.cpy().lerp(Color.white, 0.3f);
        if (copy instanceof BasicBulletType basic) {
            basic.backColor = back;
            basic.frontColor = front;
        }
        copy.trailColor = back.cpy();
        copy.hitColor = back.cpy();
        copy.lightColor = back.cpy();
        copy.lightningColor = back.cpy();
        if (AccelBehavior.find(copy) != null) {
            Color fx = tint.cpy();
            float blastSize = Math.max(72f, copy.splashDamageRadius * 0.65f);
            if (TurretBullets.executor_thermoCorePositive != null && type.id == TurretBullets.executor_thermoCorePositive.id) {
                copy.hitEffect = FxBuilder.crossBlast(fx, blastSize);
                copy.despawnEffect = FxBuilder.hyperBlast(fx);
            } else {
                copy.hitEffect = FxBuilder.lightningHitLarge(fx);
                copy.despawnEffect = FxBuilder.crossBlast(fx, blastSize);
            }
            copy.shootEffect = FxBuilder.shootCircleSmall(fx);
        }
        if (copy.fragBullet != null) {
            BulletType frag = copy.fragBullet.copy();
            if (frag instanceof BasicBulletType fragBasic) {
                fragBasic.backColor = back.cpy();
                fragBasic.frontColor = front.cpy();
            }
            frag.trailColor = back.cpy();
            frag.hitColor = back.cpy();
            frag.lightColor = back.cpy();
            frag.lightningColor = back.cpy();
            boolean shareInterval = copy.intervalBullet == copy.fragBullet;
            copy.fragBullet = frag;
            if (shareInterval) copy.intervalBullet = frag;
        }
        return copy;
    }

    public static String alertKey(BulletType type) {
        return raidKey(bundleCategory(type), "alert");
    }

    public static String popupKey(BulletType type) {
        return raidKey(bundleCategory(type), "popup");
    }

    public static String warningIcon(BulletType type) {
        return warningIcon(bundleCategory(type));
    }

    public static String alertKey(int type) {
        return raidKey(bundleCategory(type), "alert");
    }

    public static String popupKey(int type) {
        return raidKey(bundleCategory(type), "popup");
    }

    public static String warningIcon(int type) {
        return warningIcon(bundleCategory(type));
    }

    public static String bundleCategory(BulletType type) {
        if (type == null) return "custom-raid";
        if (isRandomType(type)) return "bullet-random";

        if (is(type,
                UnitBullets.collapser_shot,
                TurretBullets.endOfEra_darkEnergy,
                TurretBullets.endOfEra_darkEnergy_frag,
                TurretBullets.hyperBlast_linker,
                TurretBullets.hyperBlast,
                UnitBullets.guardian_lightningBall
        )) return "bullet-area-ionization";

        if (is(type,
                UnitBullets.pester_blackHole,
                UnitBullets.nucleoid_blackHole,
                UnitBullets.declining_projectile,
                UnitBullets.guardian_shot
        )) return "bullet-black-hole";

        if (is(type,
                TurretBullets.multipleLauncher_titanium,
                TurretBullets.multipleLauncher_thorium,
                TurretBullets.multipleLauncher_zeta,
                TurretBullets.multipleLauncher_graphite,
                TurretBullets.multipleLauncher_presstanium,
                UnitBullets.sin_annMissile
        )) return "bullet-missile";

        if (is(type,
                TurretBullets.synchro_zeta,
                RaidBullets.raid_synchroThermo,
                TurretBullets.synchro_fusionEnergy,
                TurretBullets.synchro_titanium,
                TurretBullets.synchro_tungsten,
                TurretBullets.eternity_darkEnergy,
                UnitBullets.warper_bolt
        )) return "bullet-synchro";

        if (type == TurretBullets.atomSeparator_beam) return "bullet-atom";

        if (is(type, RaidBullets.raid_shieldDestroyer, RaidBullets.raid_shieldDestroyer)) return "bullet-shield-breaker";

        if (is(type,
                TurretBullets.ancientArtillery_fusionEnergy,
                UnitBullets.nucleoid_ancientBall,
                UnitBullets.pester_ancientShot,
                TurretBullets.ancientArtillery_fusionEnergy
        )) return "bullet-ancient";

        if (is(type, TurretBullets.railGun_nodexPlate, TurretBullets.railGun_nodexPlate)) {
            return "bullet-railgun-heavy";
        }

        if (is(type,
                TurretBullets.railGun_irayrondPanel,
                TurretBullets.railGun_setonAlloy,
                TurretBullets.railGun_irayrondPanel,
                TurretBullets.railGun_setonAlloy,
                RaidBullets.raid_rail
        )) return "bullet-railgun";

        if (is(type,
                RaidBullets.raid_empShell,
                TurretBullets.executor_thermoCorePositive,
                TurretBullets.executor_thermoCoreNegative,
                UnitBullets.saviour_emp
        )) return "bullet-emp";

        if (is(type,
                RaidBullets.raid_zetaRound,
                RaidBullets.raid_empMissile,
                RaidBullets.raid_explosive,
                AirRaidBullets.airRaider_bomb,
                SpecialBullets.ultFireball,
                UnitBullets.basicSkyFrag
        )) return "bullet-cluster";

        if (is(type,
                RaidBullets.raid_defaultHeavy,
                UnitBullets.veil_laugra,
                RaidBullets.raid_hydroShell,
                RaidBullets.raid_multiShell,
                RaidBullets.raid_ngtShell,
                RaidBullets.raid_fusionShell,
                RaidBullets.raid_phaseShell
        )) return "bullet-artillery-super";

        if (type == RaidBullets.raid_defaultMedium) return "bullet-artillery-heavy";

        if (is(type, RaidBullets.raid_defaultLight, RaidBullets.raid_basic, RaidBullets.raid_standard)) {
            return "bullet-artillery-light";
        }

        return "custom-raid";
    }

    public static String bundleCategory(int type) {
        if (type >= 10000) return "bullet-content-" + (type - 10000);
        if (isRandomId(type)) return "bullet-random";
        return switch (type) {
            case 1 -> "bullet-artillery-light";
            case 2 -> "bullet-artillery-heavy";
            case 3 -> "bullet-artillery-super";
            case 4 -> "bullet-railgun";
            case 5 -> "bullet-railgun-heavy";
            case 6 -> "bullet-emp";
            case 7 -> "bullet-shield-breaker";
            case 8 -> "bullet-ancient";
            default -> "custom-raid";
        };
    }

    public static String warningIcon(String category) {
        String icon = switch (category) {
            case "bullet-artillery-light", "bullet-artillery-heavy", "bullet-artillery-super",
                    "bullet-synchro", "bullet-atom" -> "event-default-raid-t1";
            case "bullet-railgun", "bullet-railgun-heavy", "bullet-shield-breaker", "bullet-ancient" -> "event-rail-raid-t1";
            case "bullet-emp", "bullet-cluster", "bullet-area-ionization", "bullet-black-hole", "bullet-missile",
                    "bullet-random" -> "event-explosive-raid-t1";
            default -> "event-default-raid-t1";
        };
        if (category.startsWith("bullet-content-")) return NewHorizon.name("event-default-raid-t1");
        return NewHorizon.name(icon);
    }

    private static String raidKey(String category, String suffix) {
        return "css-raid." + category + "." + suffix;
    }

    private static boolean is(BulletType type, BulletType... candidates) {
        for (BulletType candidate : candidates) {
            if (type == candidate) return true;
        }
        return false;
    }
}




