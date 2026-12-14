package newhorizon.expand.game;

import arc.Core;
import arc.Events;
import arc.math.Mathf;
import arc.math.Rand;
import arc.math.geom.Geometry;
import arc.struct.IntMap;
import arc.struct.Seq;
import arc.util.Interval;
import arc.util.Time;
import mindustry.entities.bullet.BulletType;
import mindustry.game.EventType;
import mindustry.game.Gamemode;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Call;
import mindustry.gen.Player;
import mindustry.world.Tile;
import mindustry.world.meta.BlockFlag;
import newhorizon.content.NHLogic;
import newhorizon.content.bullets.AirRaidBullets;
import newhorizon.content.bullets.RaidBullets;
import newhorizon.content.bullets.TurretBullets;
import newhorizon.content.bullets.UnitBullets;
import newhorizon.expand.logic.components.Action;
import newhorizon.expand.logic.components.ActionBus;
import newhorizon.expand.logic.components.action.EventRaidAction;
import newhorizon.expand.logic.cutscene.types.RaidPreset;
import newhorizon.expand.net.NHCall;
import newhorizon.util.func.WeightedRandom;
import newhorizon.util.struct.WeightedOption;

import java.util.concurrent.atomic.AtomicReference;

import static mindustry.Vars.*;
import static newhorizon.NHVars.cutscene;

public class DefaultRaid {
    private static final float PROTECTION_TIME = 600f;
    private static final float COOLDOWN_MIN = 60f;
    private static final float COOLDOWN_RANGE = 120f;
    private static final int OVERRIDE_CHECK_INTERVAL = 120;

    private static final Interval overrideCheck = new Interval(OVERRIDE_CHECK_INTERVAL);
    private static final IntMap<RaidEvent> raids = new IntMap<>();
    private static final Seq<int[]> tierPoolBuilder = new Seq<>();
    private static int[][] tierPools;

    private static long nextRaidAt = Long.MAX_VALUE;
    private static boolean raidRunning;
    private static ActionBus currentRaidBus;

    public static final class RaidEvent {
        public final int id;
        public final BulletType bullet;
        public final float alertTime;
        public final float raidTime;
        public final float raidScale;
        public final float inaccuracy;

        public RaidEvent(int id, BulletType bullet, float alertTime, float raidTime, float raidScale, float inaccuracy) {
            this.id = id;
            this.bullet = bullet;
            this.alertTime = alertTime;
            this.raidTime = raidTime;
            this.raidScale = raidScale;
            this.inaccuracy = inaccuracy;
        }
    }

    private static void event(int id, BulletType bullet, float alert, float raid, float scale, float spread) {
        register(id, bullet, alert, raid, scale, spread);
    }

    private static void tier(int... ids) {
        tierPoolBuilder.add(ids);
    }

    public static void load() {
        registerRaids();

        Events.on(EventType.PlayEvent.class, event -> {
            NHLogic.refreshCustomRaidLogic();
            RaidState.init();
            reset();
        });
        Events.on(EventType.WorldLoadEvent.class, event -> {
            NHLogic.refreshCustomRaidLogic();
            RaidState.init();
            reset();
            if (RaidLogic.isRemoteClient()) {
                Core.app.post(NHCall::requestRaidSync);
            }
        });

        Events.on(EventType.PlayerConnect.class, e -> {
            if (!net.server() || !net.active() || e.player == null) return;
            RaidSync.pushStateTo(e.player);
        });

        Events.on(EventType.ServerLoadEvent.class, e -> registerSyncCommand());
    }

    private static void registerSyncCommand() {
        if (netServer == null) return;
        netServer.clientCommands.removeCommand("sync");
        netServer.clientCommands.<Player>register("sync", "Re-synchronize world state.", (args, player) -> {
            if (player.isLocal()) {
                player.sendMessage("[scarlet]Re-synchronizing as the host is pointless.");
            } else {
                if (Time.timeSinceMillis(player.getInfo().lastSyncTime) < 1000 * 5) {
                    player.sendMessage("[scarlet]You may only /sync every 5 seconds.");
                    return;
                }
                player.getInfo().lastSyncTime = Time.millis();
                Call.worldDataBegin(player.con());
                netServer.sendWorldData(player);
            }
        });
    }

    public static EventRaidAction activeRaidAction() {
        if (!raidRunning || currentRaidBus == null) return null;
        if (currentRaidBus.current instanceof EventRaidAction action) return action;
        for (Action queued : currentRaidBus.queue) {
            if (queued instanceof EventRaidAction action) return action;
        }
        return null;
    }

    public static void restoreAction(ActionBus bus, EventRaidAction action) {
        if (bus == null || action == null) return;
        currentRaidBus = bus;
        raidRunning = true;
    }

    public static void register(int id, BulletType bullet, float alertTime, float raidTime, float raidScale, float inaccuracy) {
        raids.put(id, new RaidEvent(id, bullet, alertTime, raidTime, raidScale, inaccuracy));
    }

    public static RaidEvent get(int id) {
        return raids.get(id);
    }

    public static EventRaidAction launchProbeRaid(Team attacker, Team threatTeam, float sourceX, float sourceY, Building target, int seed) {
        if (!RaidLogic.isLogicSide() || attacker == null || threatTeam == null
                || target == null || !target.isValid() || target.team == attacker) return null;

        if (tierPools == null || tierPools.length == 0) registerRaids();
        int tier = getRaidTier(threatTeam);
        RaidEvent raid = pickRaid(tier, seed);
        if (raid == null) return null;

        EventRaidAction action = createAction(raid, attacker,
                sourceX / tilesize, sourceY / tilesize,
                target.x / tilesize, target.y / tilesize, seed);
        action.gatedByRaidState = false;
        action.raidScale = raid.raidScale;
        action.postInit();

        ActionBus bus = new ActionBus();
        bus.add(action);
        cutscene.addSubActionBus(bus);
        return action;
    }

    public static IntMap<RaidEvent> all() {
        return raids;
    }

    private static void registerRaids() {
        if (raids.size > 0) return;
        tierPoolBuilder.clear();

        registerRaidEvents();
        registerTierPools();

        tierPools = tierPoolBuilder.toArray(int[].class);
    }

    private static void registerRaidEvents() {
        event(1, RaidBullets.raid_defaultLight, 60, 8, 3.0f, 60);
        event(2, TurretBullets.synchro_zeta, 120, 10, 16f, 90);
        event(3, RaidBullets.raid_zetaRound, 180, 20, 5f, 75);
        event(4, TurretBullets.executor_thermoCorePositive, 180, 10, 3f, 120);
        event(5, TurretBullets.synchro_fusionEnergy, 180, 10, 10f, 120);
        event(6, UnitBullets.veil_laugra, 180, 3, 3f, 60);
        event(7, UnitBullets.saviour_emp, 240, 20, 4f, 90);
        event(8, RaidBullets.raid_fusionShell, 180, 20, 6f, 72);
        event(9, RaidBullets.raid_ngtShell, 30, 10, 4f, 80);
        event(10, UnitBullets.guardian_lightningBall, 180, 6, 2f, 60);
        event(11, TurretBullets.railGun_irayrondPanel, 120, 8, 3.0f, 30);
        event(12, RaidBullets.raid_empShell, 120, 12, 2f, 180);
        event(13, UnitBullets.saviour_emp, 240, 30, 12f, 180);
        event(14, RaidBullets.raid_ngtShell, 180, 10, 8f, 120);
        event(15, TurretBullets.executor_thermoCoreNegative, 240, 12, 10f, 30);
        event(16, UnitBullets.collapser_shot, 240, 8, 6, 240);
        event(17, RaidBullets.raid_shieldDestroyer, 60, 9, 2f, 120);
        event(18, TurretBullets.ancientArtillery_fusionEnergy, 300, 6, 1f, 90);
        event(19, AirRaidBullets.airRaider_bomb, 360, 20, 1f, 90);
        event(20, TurretBullets.endOfEra_darkEnergy, 300, 3, 1f, 60);
    }

    private static void registerTierPools() {
        tier(1, 2, 3);                     // tier 1
        tier(3, 4, 5);                     // tier 2
        tier(5, 6, 7);                     // tier 3
        tier(7, 8, 9);                     // tier 4
        tier(7, 9, 10, 11);                   // tier 5
        tier(6, 11, 12, 13);                  // tier 6
        tier(13, 14, 15, 16, 17);          // tier 7
        tier(16, 17, 18, 19, 20);          // tier 8
    }

    public static void reset() {
        scheduleNextRaid(PROTECTION_TIME);
        raidRunning = false;
        currentRaidBus = null;
        overrideCheck.reset(0, OVERRIDE_CHECK_INTERVAL);
    }

    private static void scheduleNextRaid(float delaySeconds) {
        // Schedule against game time so both manual and background pauses freeze the cooldown.
        nextRaidAt = (long) (state.tick + delaySeconds * Time.toSeconds);
    }

    public static void update() {
        if (!RaidState.enabled()) return;
        if (!RaidLogic.isLogicSide()) return;
        if (!state.isPlaying()) return;
        if (state.rules.editor || state.rules.mode() == Gamemode.sandbox || state.rules.mode() == Gamemode.pvp) return;

        if (overrideCheck.get(0, OVERRIDE_CHECK_INTERVAL)) {
            NHLogic.refreshCustomRaidLogic();
        }
        if (NHLogic.hasCustomRaidLogic()) return;

        Team wave = state.rules.waveTeam;
        Team player = state.rules.defaultTeam;
        if (wave == null || player == null) return;

        if (raidRunning) {
            if (currentRaidBus == null || currentRaidBus.complete()) {
                raidRunning = false;
                currentRaidBus = null;
                scheduleNextRaid(COOLDOWN_MIN + new Rand((int) Time.time).random(COOLDOWN_RANGE));
            }
            return;
        }

        if (state.tick < nextRaidAt) return;

        dispatchRaid(wave, player);
    }

    private static void dispatchRaid(Team wave, Team player) {
        int tier = getRaidTier(player);
        RaidEvent raid = pickRaid(tier, raidSeed());
        if (raid == null) return;

        float[] target = pickTarget(wave, player, raidSeed());
        if (target[0] == 0f && target[1] == 0f) {
            target = pickTargetCore(wave, player, raidSeed() + 1);
        }
        if (target[0] == 0f && target[1] == 0f) return;

        float[] source = pickSpawn(wave, target[0], target[1]);

        currentRaidBus = new ActionBus();
        currentRaidBus.add(createAction(raid, wave, source[0], source[1], target[0], target[1]));
        cutscene.addSubActionBus(currentRaidBus);
        raidRunning = true;
    }

    private static RaidEvent pickRaid(int tier, int seed) {
        if (tierPools == null || tierPools.length == 0) return raids.get(1);

        int[] pool = tierPools[Mathf.clamp(tier - 1, 0, tierPools.length - 1)];
        if (pool.length == 0) return raids.get(1);

        int id = pool[new Rand(seed).random(0, pool.length - 1)];
        RaidEvent event = raids.get(id);
        return event != null ? event : raids.get(1);
    }

    private static EventRaidAction createAction(RaidEvent raid, Team wave, float sourceX, float sourceY, float targetX, float targetY) {
        return createAction(raid, wave, sourceX, sourceY, targetX, targetY, raidSeed());
    }

    private static EventRaidAction createAction(RaidEvent raid, Team wave, float sourceX, float sourceY, float targetX, float targetY, int seed) {
        EventRaidAction action = new EventRaidAction();
        action.raidType = RaidPreset.CUSTOM_RAID;
        action.customBullet = raid.bullet;
        action.team = wave;
        action.overrideRaidStats = true;
        action.alertTime = raid.alertTime * Time.toSeconds;
        action.raidTime = raid.raidTime * Time.toSeconds;
        action.raidScale = raid.raidScale;
        action.inaccuracy = raid.inaccuracy;
        action.overrideDefaultCoordinate = true;
        action.syncSeed = seed;
        action.sourceX = sourceX * tilesize;
        action.sourceY = sourceY * tilesize;
        action.targetX = targetX * tilesize;
        action.targetY = targetY * tilesize;
        action.postInit();
        return action;
    }

    private static int raidSeed() {
        return (int) (Time.time + state.rules.waveTeam.id);
    }

    public static int getRaidTier(Team player) {
        int maxTier = tierPools != null && tierPools.length > 0 ? tierPools.length : DefaultRaidStrength.maxTier();
        return DefaultRaidStrength.toTier(player, maxTier);
    }

    public static float getRaidStrength(Team player) {
        return DefaultRaidStrength.evaluate(player);
    }

    private static float[] pickTarget(Team wave, Team player, int seed) {
        float[] out = new float[2];
        Rand r = new Rand(seed);
        float wx = r.random(0f, world.unitWidth());
        float wy = r.random(0f, world.unitHeight());

        AtomicReference<BlockFlag> flag = new AtomicReference<>(BlockFlag.turret);
        WeightedRandom.random(
                new WeightedOption(3f, () -> flag.set(BlockFlag.turret)),
                new WeightedOption(3f, () -> flag.set(BlockFlag.generator)),
                new WeightedOption(3f, () -> flag.set(BlockFlag.factory))
        );

        Building b = findClosestBuilding(wave, player, flag.get(), wx, wy);
        if (b == null) {
            for (BlockFlag fallback : new BlockFlag[]{BlockFlag.turret, BlockFlag.generator, BlockFlag.factory}) {
                if (fallback == flag.get()) continue;
                b = findClosestBuilding(wave, player, fallback, wx, wy);
                if (b != null) break;
            }
        }
        if (b == null) return out;

        out[0] = b.tileX();
        out[1] = b.tileY();
        return out;
    }

    private static float[] pickTargetCore(Team wave, Team player, int seed) {
        float[] out = new float[2];
        Rand r = new Rand(seed);
        float wx = r.random(0f, world.unitWidth());
        float wy = r.random(0f, world.unitHeight());

        Building b = findClosestBuilding(wave, player, BlockFlag.core, wx, wy);
        if (b == null) b = player.core();
        if (b == null) return out;

        out[0] = b.tileX();
        out[1] = b.tileY();
        return out;
    }

    private static Building findClosestBuilding(Team wave, Team player, BlockFlag flag, float wx, float wy) {
        Building b = Geometry.findClosest(wx, wy, indexer.getEnemy(wave, flag));
        if (b == null) b = Geometry.findClosest(wx, wy, indexer.getFlagged(player, flag));
        return b;
    }

    private static float[] pickSpawn(Team wave, float targetX, float targetY) {
        float[] out = new float[2];
        Seq<Tile> spawns = spawner.getSpawns();
        if (!spawns.isEmpty()) {
            Tile closest = spawns.first();
            float minDst = Mathf.dst2(closest.x, closest.y, targetX, targetY);

            for (int i = 1; i < spawns.size; i++) {
                Tile t = spawns.get(i);
                float dst = Mathf.dst2(t.x, t.y, targetX, targetY);
                if (dst < minDst) {
                    minDst = dst;
                    closest = t;
                }
            }

            out[0] = closest.x;
            out[1] = closest.y;
            return out;
        }

        Building core = Geometry.findClosest(targetX * tilesize, targetY * tilesize, wave.cores());
        if (core != null) {
            out[0] = core.tileX();
            out[1] = core.tileY();
        }
        return out;
    }
}
