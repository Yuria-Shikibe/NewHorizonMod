package newhorizon.expand.units.probe;

import newhorizon.content.units.AncientUnitTypes;


import arc.Events;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.IntMap;
import arc.struct.IntSet;
import arc.struct.ObjectFloatMap;
import arc.struct.Seq;
import arc.util.Interval;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.ai.types.LogicAI;
import mindustry.content.Fx;
import mindustry.entities.TargetPriority;
import mindustry.entities.Units;
import mindustry.entities.units.AIController;
import mindustry.game.EventType;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Call;
import mindustry.gen.Groups;
import mindustry.gen.Unit;
import mindustry.graphics.Layer;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import mindustry.world.Block;
import newhorizon.expand.logic.ThreatLevel;
import newhorizon.expand.logic.UnitProductionRecipe;
import newhorizon.expand.units.advanced.AncientAdvancedAttackFramework;
import newhorizon.expand.units.advanced.SynapticNetworkState;
import newhorizon.expand.units.ai.ProbeAI;
import newhorizon.expand.units.unitEntity.ProbeEntity;

import static mindustry.Vars.net;
import static mindustry.Vars.state;
import static mindustry.Vars.world;

public final class ProbeColonyManager {
    public static final float FACTORY_ARRIVAL_RANGE = 12f;
    private static final float MINING_STANDOFF = 3f * Vars.tilesize;
    private static final float SUPPORT_INTERVAL = 120f;
    private static final float ECONOMY_INTERVAL = 4f;
    private static final float SCANNER_COOLDOWN = 180f * Time.toSeconds;
    private static final int RECEIVERS_PER_FACTORY = 10;
    private static final int MAX_CANDIDATES = 36000;
    private static final int MAX_DEPLOYMENT_CANDIDATES = 512;
    private static final int TARGETS_PER_UPDATE = 2;
    private static final float DIVERSE_MINER_CHANCE = 0.3f;

    private static final Interval supportTimer = new Interval();
    private static final Interval economyTimer = new Interval();
    private static final Interval candidateTimer = new Interval();
    private static final IntMap<Seq<ProbeEntity>> teams = new IntMap<>();
    private static final IntMap<Seq<ProbeEntity>> factoryWorkers = new IntMap<>();
    private static final Seq<ProbeEntity> probes = new Seq<>();
    private static final Seq<ProbeMiningEntity> miners = new Seq<>();
    private static final Seq<ProbeScannerEntity> scanners = new Seq<>();
    private static final IntMap<IntSet> reservedTargets = new IntMap<>();
    private static final Seq<Tile> candidates = new Seq<>();
    private static final ObjectFloatMap<Item> resourceValues = new ObjectFloatMap<>();
    private static final ObjectFloatMap<Item> targetScores = new ObjectFloatMap<>();
    private static final ObjectFloatMap<Block> recycleValues = new ObjectFloatMap<>();
    private static boolean initialized;
    private static boolean rolesDirty = true;
    private static int targetSearchBudget;
    private static int targetSearchCursor;
    private static int candidateWorldWidth = -1;
    private static int candidateWorldHeight = -1;

    private ProbeColonyManager() {
    }

    public static void init() {
        if (initialized) return;
        initialized = true;
        Events.on(EventType.ResetEvent.class, event -> clear());
        Events.on(EventType.WorldLoadBeginEvent.class, event -> clear());
    }

    public static void update() {
        if (!initialized || !state.isPlaying() || state.isPaused() || net.client() || world == null
                || AncientAdvancedAttackFramework.restoringWorld()) return;

        if (rolesDirty || supportTimer.get(0, SUPPORT_INTERVAL)) refreshRoles();
        if (probes.isEmpty()) {
            economyTimer.reset(0, 0f);
            return;
        }
        float elapsed = economyTimer.getTime(0);
        if (economyTimer.get(0, ECONOMY_INTERVAL)) updateEconomy(elapsed);
    }

    public static void invalidateRoles() {
        rolesDirty = true;
    }

    private static void refreshRoles() {
        probes.clear();
        teams.clear();
        factoryWorkers.clear();
        miners.clear();
        scanners.clear();
        Groups.unit.each(unit -> {
            if (restoreFactoryExit(unit)) return;
            if (unit instanceof ProbeMiningEntity miner && miner.isValid()) miners.add(miner);
            if (unit instanceof ProbeScannerEntity scanner && scanner.isValid()) scanners.add(scanner);
            if (!(unit instanceof ProbeEntity probe) || !probe.isValid() || probe.team == null) return;
            probes.add(probe);
            Seq<ProbeEntity> group = teams.get(probe.team.id);
            if (group == null) {
                group = new Seq<>();
                teams.put(probe.team.id, group);
            }
            group.add(probe);
        });

        for (IntMap.Entry<Seq<ProbeEntity>> entry : teams) {
            Seq<Seq<ProbeEntity>> scopes = new Seq<>();
            for (ProbeEntity probe : entry.value) {
                int networkId = AncientAdvancedAttackFramework.networkId(probe);
                Seq<ProbeEntity> scope = scopes.find(group -> !group.isEmpty()
                        && AncientAdvancedAttackFramework.networkId(group.first()) == networkId);
                if (scope == null) {
                    scope = new Seq<>();
                    scopes.add(scope);
                }
                scope.add(probe);
            }
            for (Seq<ProbeEntity> scope : scopes) assignRoles(scope);
            for (ProbeEntity probe : entry.value) {
                if (probe.factory || probe.factoryCandidate || probe.factoryId < 0) continue;
                Seq<ProbeEntity> workers = factoryWorkers.get(probe.factoryId);
                if (workers == null) {
                    workers = new Seq<>();
                    factoryWorkers.put(probe.factoryId, workers);
                }
                workers.add(probe);
            }
        }
        for (ProbeEntity probe : probes) {
            probe.miningChildren = 0;
            probe.scannerChildren = 0;
        }
        for (ProbeMiningEntity miner : miners) {
            ProbeEntity owner = miner.owner();
            if (owner != null) owner.miningChildren++;
        }
        for (ProbeScannerEntity scanner : scanners) {
            ProbeEntity owner = scanner.owner();
            if (owner != null) owner.scannerChildren++;
        }
        rolesDirty = false;
        supportTimer.reset(0, 0f);
        for (ProbeEntity probe : probes) {
            if (probe.factory) updateFactory(probe);
        }
        updateProductionAssistants();
    }

    private static void assignRoles(Seq<ProbeEntity> group) {
        group.sort((left, right) -> Integer.compare(left.id(), right.id()));
        int minimumFactories = (group.size + RECEIVERS_PER_FACTORY - 1) / RECEIVERS_PER_FACTORY;
        int candidateSlots = minimumFactories - group.count(probe -> probe.factory || probe.manualFactory);
        Seq<ProbeEntity> factories = new Seq<>();
        for (ProbeEntity probe : group) {
            boolean candidate = !probe.factory && (probe.manualFactory || candidateSlots > 0);
            if (candidate && !probe.manualFactory) candidateSlots--;
            if (!probe.factory && probe.factoryCandidate != candidate) {
                probe.miningTargetTile = -1;
                probe.miningWorkProgress = 0f;
                probe.miningTargetRetry = 0f;
            }
            probe.factoryCandidate = candidate;
            if (probe.factory) {
                probe.factoryId = probe.id();
                factories.add(probe);
            } else if (candidate) {
                probe.factoryId = -1;
                probe.factoryRadius = ProbeProductionPlan.factoryRadius(null);
            }
            if (probe.factory || candidate) prepareProduction(probe);
        }

        Seq<ProbeEntity> workers = group.select(probe -> !probe.factory && !probe.factoryCandidate);
        int[] quotas = new int[factories.size];
        float[] remainders = new float[factories.size];
        double totalThreat = 0d;
        for (ProbeEntity factory : factories) {
            totalThreat += productionWeight(factory);
        }
        int remaining = workers.size;
        if (totalThreat > 0d) {
            for (int index = 0; index < factories.size; index++) {
                double share = workers.size * (double) productionWeight(factories.get(index)) / totalThreat;
                quotas[index] = (int) share;
                remainders[index] = (float) (share - quotas[index]);
                remaining -= quotas[index];
            }
            while (remaining-- > 0) {
                int best = 0;
                for (int index = 1; index < factories.size; index++) {
                    if (remainders[index] > remainders[best]) best = index;
                }
                quotas[best]++;
                remainders[best] = -1f;
            }
        }

        Seq<ProbeEntity> unassigned = new Seq<>();
        for (ProbeEntity worker : workers) {
            int ownerIndex = -1;
            for (int index = 0; index < factories.size; index++) {
                if (factories.get(index).id() == worker.factoryId && quotas[index] > 0) {
                    ownerIndex = index;
                    break;
                }
            }
            if (ownerIndex >= 0) {
                quotas[ownerIndex]--;
            } else {
                unassigned.add(worker);
            }
        }
        for (ProbeEntity worker : unassigned) {
            int nearest = -1;
            float distance = Float.MAX_VALUE;
            for (int index = 0; index < factories.size; index++) {
                if (quotas[index] <= 0) continue;
                float candidateDistance = worker.dst2(factories.get(index));
                if (candidateDistance < distance) {
                    distance = candidateDistance;
                    nearest = index;
                }
            }
            worker.factoryId = nearest < 0 ? -1 : factories.get(nearest).id();
            if (nearest >= 0) quotas[nearest]--;
            worker.miningTargetTile = -1;
            worker.miningWorkProgress = 0f;
            worker.miningTargetRetry = 0f;
        }
    }

    private static float productionWeight(ProbeEntity factory) {
        return AncientAdvancedAttackFramework.isNetworkBound(factory)
                ? Math.max(1f, factory.productionRequirement) : factory.productionRequirement;
    }

    static boolean canKeepFactoryPosition(ProbeEntity factory, UnitType type) {
        return ProbeFactoryLayout.canPlace(factory, type, factory.x, factory.y, ProbeProductionPlan.factoryRadius(type), probes);
    }

    private static ProbeEntity findFactory(ProbeEntity probe) {
        return probe.factoryOwner();
    }

    private static void updateFactoryCandidate(ProbeEntity probe) {
        Tile tile = deploymentTarget(probe);
        if (tile == null || !probe.within(tile.worldx(), tile.worldy(), FACTORY_ARRIVAL_RANGE)
                || !ProbeFactoryParts.retracted(probe)) return;

        probe.set(tile.worldx(), tile.worldy());
        probe.vel.setZero();
        probe.factory = true;
        probe.factoryCandidate = false;
        probe.factoryId = probe.id();
        probe.miningTargetTile = -1;
        if (probe.controller() instanceof ProbeAI colony) colony.clearCommands();
        probe.miningWorkProgress = 0f;
        consumeFactoryItems(probe);
        Fx.teleportActivate.at(probe.x, probe.y, probe.rotation, probe.team.color);
        updateFactory(probe);
        AncientAdvancedAttackFramework.onFactoryDeployed(probe);
        invalidateRoles();
    }

    private static Tile deploymentTarget(ProbeEntity factory) {
        Tile tile = targetTile(factory.miningTargetTile);
        if (tile != null && ProbeFactoryLayout.canPlace(factory, tile.worldx(), tile.worldy(), probes)) return tile;

        factory.miningTargetTile = factory.factory ? -2 : -1;
        if (!factory.factory && AncientAdvancedAttackFramework.isNetworkBound(factory)) {
            Tile currentTile = factory.tileOn();
            if (currentTile != null && ProbeFactoryLayout.canPlace(factory, currentTile.worldx(), currentTile.worldy(), probes)) {
                return currentTile;
            }
        }
        if (targetSearchBudget <= 0 || Time.time < factory.miningTargetRetry) return null;

        tile = targetTile(chooseTarget(factory, factory, true));
        if (tile == null) tile = ProbeFactoryLayout.findNearbyAnchor(factory, probes);
        if (tile != null) factory.miningTargetTile = tile.array();
        factory.miningTargetRetry = Time.time + SUPPORT_INTERVAL;
        return tile;
    }

    private static boolean updateFactoryPlacement(ProbeEntity factory) {
        if (!ProbeFactoryLayout.moving(factory) && !ProbeFactoryLayout.canStay(factory, probes)) {
            factory.miningTargetTile = -2;
            factory.miningTargetRetry = 0f;
        }
        boolean networkManaged = AncientAdvancedAttackFramework.isNetworkBound(factory);
        if (ProbeFactoryLayout.moving(factory)) {
            Tile tile = deploymentTarget(factory);
            if (tile == null) {
                if (networkManaged) {
                    factory.factoryRadius = Math.min(factory.factoryRadius, ProbeProductionPlan.factoryRadius(null));
                    if (ProbeFactoryLayout.canStay(factory, probes)) factory.miningTargetTile = -1;
                }
                return false;
            }
            if (!factory.within(tile.worldx(), tile.worldy(), FACTORY_ARRIVAL_RANGE)
                    || !ProbeFactoryParts.retracted(factory) || !ProbeFactoryLayout.canUnfoldAt(factory, tile, probes)) return false;
            factory.set(tile.worldx(), tile.worldy());
            factory.vel.setZero();
            factory.miningTargetTile = -1;
            Fx.teleportActivate.at(factory.x, factory.y, factory.rotation, factory.team.color);
        }
        return (!networkManaged || updateNetworkFactoryRadius(factory)) && ProbeFactoryParts.stationary(factory);
    }

    private static boolean updateNetworkFactoryRadius(ProbeEntity factory) {
        if (factory.selectedProduction == null) return true;
        float radius = ProbeProductionPlan.factoryRadius(factory.selectedProduction);
        float previousRadius = factory.factoryRadius;
        if (radius == previousRadius) return true;
        if (ProbeFactoryLayout.canPlace(factory, factory.x, factory.y, radius, probes)) {
            factory.factoryRadius = radius;
            return true;
        }

        boolean searchDue = targetSearchBudget > 0 && Time.time >= factory.miningTargetRetry;
        factory.factoryRadius = radius;
        if (deploymentTarget(factory) != null) return false;

        factory.factoryRadius = previousRadius;
        factory.miningTargetTile = -1;
        if (searchDue && factory.productionRequirement > 0f && factory.productionContribution >= factory.productionRequirement
                && Units.canCreate(factory.team, factory.selectedProduction)
                && AncientAdvancedAttackFramework.authorizesProduction(factory)
                && ProbeFactoryRelocation.arrange(factory, radius, probes)) return false;

        AncientAdvancedAttackFramework.updateProductionRequestReason(factory, "NO_SPACE");
        return false;
    }

    private static void updateFactory(ProbeEntity factory) {
        if (!factory.isValid()) return;
        prepareProduction(factory);
        if (!ProbeFactoryLayout.moving(factory) && !ProbeFactoryLayout.canStay(factory, probes)) {
            factory.miningTargetTile = -2;
            factory.miningTargetRetry = 0f;
        }
        if (ProbeFactoryLayout.moving(factory)) return;
        maintainMiningSupport(factory);
        updateScanner(factory);
    }

    private static void prepareProduction(ProbeEntity factory) {
        int networkId = AncientAdvancedAttackFramework.networkId(factory);
        if (networkId > 0) {
            prepareNetworkProduction(factory);
            return;
        }

        int threat = ProbeProductionPlan.level(ThreatLevel.getTeamThreat(factory.team));
        if (factory.selectedProduction == null
                || (factory.productionProgress <= 0f && (!ProbeProductionPlan.canProduce(factory.selectedProduction, factory.team, threat)
                || (!factory.manualFactory && !factory.selectedProduction.flying
                && !ProbeProductionPlan.hasGroundPath(factory))))) {
            UnitType selected = ProbeProductionPlan.choose(factory, threat, null);
            if (selected != factory.selectedProduction) factory.productionProgress = 0f;
            factory.selectedProduction = selected;
        }
        factory.productionThreatLevel = threat;
        if (factory.selectedProduction == null) {
            factory.productionRequirement = 0f;
            factory.productionProgress = 0f;
            return;
        }

        factory.factoryRadius = ProbeProductionPlan.factoryRadius(factory.selectedProduction);
        factory.productionRequirement = ProbeProductionPlan.cost(factory.selectedProduction) * 1f;
        updateProgress(factory);
    }

    private static void prepareNetworkProduction(ProbeEntity factory) {
        SynapticNetworkState.ProductionRequest request = AncientAdvancedAttackFramework.claimProductionRequest(factory);
        if (request == null) {
            factory.selectedProduction = null;
            factory.productionRequirement = 0f;
            factory.productionProgress = 0f;
            return;
        }

        UnitType type = request.type();
        if (type == null) {
            AncientAdvancedAttackFramework.releaseProductionRequest(factory, request, "PRESET_UNAVAILABLE");
            factory.selectedProduction = null;
            factory.productionRequirement = 0f;
            factory.productionProgress = 0f;
            return;
        }
        if (factory.selectedProduction != type) factory.productionProgress = 0f;
        factory.selectedProduction = type;
        factory.productionThreatLevel = Math.max(1, ThreatLevel.getTeamThreat(factory.team));
        factory.productionRequirement = UnitProductionRecipe.get(type).contribution;
        updateProgress(factory);
    }

    private static void updateProduction(ProbeEntity factory, float elapsed) {
        boolean networkManaged = AncientAdvancedAttackFramework.isNetworkBound(factory);
        if (networkManaged && !AncientAdvancedAttackFramework.authorizesProduction(factory)) {
            prepareNetworkProduction(factory);
            if (!updateFactoryPlacement(factory)) return;
        }
        UnitType type = factory.selectedProduction;
        if (type == null || factory.productionRequirement <= 0f) return;
        if (factory.productionContribution < factory.productionRequirement) {
            AncientAdvancedAttackFramework.updateProductionRequestReason(factory, "WAITING_RESOURCES");
            factory.productionProgress = 0f;
            return;
        }
        if (!Units.canCreate(factory.team, type)) {
            AncientAdvancedAttackFramework.updateProductionRequestReason(factory, "NO_CAPACITY");
            return;
        }
        if (!ProbeFactoryExitAI.hasExit(factory, type)) {
            AncientAdvancedAttackFramework.updateProductionRequestReason(factory, "NO_EXIT");
            if (factory.controller() instanceof ProbeAI && targetSearchBudget > 0 && Time.time >= factory.miningTargetRetry) {
                factory.miningTargetTile = -2;
                deploymentTarget(factory);
            }
            return;
        }
        float buildTime = ProbeProductionPlan.buildTime(type);
        if (buildTime <= 0f) return;
        float previousProgress = factory.productionProgress;
        factory.productionProgress += elapsed * factory.productionSpeed / buildTime;
        updateProgress(factory);
        if (networkManaged && factory.productionProgress > previousProgress) {
            AncientAdvancedAttackFramework.updateProductionRequestReason(factory, "IN_PROGRESS");
        }
        if (factory.productionProgress < 1f) return;
        if (!spawnProduced(factory, type)) return;

        factory.productionContribution = Math.max(0f, factory.productionContribution - factory.productionRequirement);
        factory.productionProgress = 0f;
        Fx.spawn.at(factory.x + factory.factoryRadius, factory.y + factory.factoryRadius,
                type.hitSize, factory.team.color);
        factory.productionSpeed = 1f;
        factory.selectedProduction = null;
        prepareProduction(factory);
        invalidateRoles();
    }

    public static boolean selectProduction(ProbeEntity factory, UnitType type) {
        if (factory == null || !factory.isValid() || type == null || factory.team == null) return false;
        if (AncientAdvancedAttackFramework.restoringWorld() || AncientAdvancedAttackFramework.isNetworkBound(factory)) return false;

        refreshRoles();

        int threat = ProbeProductionPlan.level(ThreatLevel.getTeamThreat(factory.team));
        if (!ProbeProductionPlan.canProduce(type, factory.team, threat)
                || (!type.flying && !ProbeProductionPlan.hasGroundPath(factory))) return false;

        boolean previousManualFactory = factory.manualFactory;
        boolean previousFactoryCandidate = factory.factoryCandidate;
        UnitType previousProduction = factory.selectedProduction;
        float previousProgress = factory.productionProgress;
        int previousThreat = factory.productionThreatLevel;
        factory.manualFactory = true;
        factory.selectedProduction = type;
        if (previousProduction != type) factory.productionProgress = 0f;
        factory.productionThreatLevel = threat;
        refreshRoles();
        if (factory.factory || factory.factoryCandidate) return true;

        factory.manualFactory = previousManualFactory;
        factory.factoryCandidate = previousFactoryCandidate;
        factory.selectedProduction = previousProduction;
        factory.productionProgress = previousProgress;
        factory.productionThreatLevel = previousThreat;
        refreshRoles();
        return false;
    }

    private static boolean spawnProduced(ProbeEntity factory, UnitType type) {
        float centerX = factory.x + factory.factoryRadius;
        float centerY = factory.y + factory.factoryRadius;
        Unit unit = type.create(factory.team);
        unit.set(centerX, centerY);
        unit.rotation = Mathf.random(360f);
        unit.flag = -(factory.id() + 1d);
        unit.add();
        if (!unit.isValid()) return false;
        unit.controller(new ProbeFactoryExitAI(factory));
        AncientAdvancedAttackFramework.onProductionStarted(factory, unit);
        factory.lastProducedThreat = ThreatLevel.getTeamThreat(factory.team);
        return true;
    }

    public static boolean isLeavingFactory(Unit unit) {
        return unit.controller() instanceof ProbeFactoryExitAI || exitFactory(unit) != null;
    }

    private static ProbeEntity exitFactory(Unit unit) {
        if (!unit.isValid() || unit.flag >= 0d || unit.flag != (int) unit.flag) return null;
        Unit owner = Groups.unit.getByID((int) -(unit.flag + 1d));
        return owner instanceof ProbeEntity factory && factory.isValid() && factory.factory && factory.team == unit.team
                ? factory : null;
    }

    private static boolean restoreFactoryExit(Unit unit) {
        ProbeEntity factory = exitFactory(unit);
        if (factory == null) return false;
        if (!(unit.controller() instanceof ProbeFactoryExitAI) && !unit.isPlayer()
                && !(unit.controller() instanceof LogicAI)) unit.controller(new ProbeFactoryExitAI(factory));
        return true;
    }

    static void finishFactoryExit(Unit unit, int factoryId) {
        unit.flag = factoryId;
        unit.vel.setZero();
        if (unit instanceof ProbeEntity) {
            unit.controller(new ProbeAI());
            invalidateRoles();
        } else {
            AncientAdvancedAttackFramework.onFactoryExitFinished(unit, factoryId);
        }
    }

    static boolean canExitAt(Unit unit, float x, float y) {
        return canExitAt(unit, x, y, -1);
    }

    static boolean canExitAt(Unit unit, float x, float y, int factoryId) {
        return canExitAt(unit.type, x, y, factoryId);
    }

    static boolean canExitAt(UnitType type, float x, float y, int factoryId) {
        float margin = type.hitSize / 2f + Vars.tilesize;
        Unit owner = Groups.unit.getByID(factoryId);
        int networkId = owner instanceof ProbeEntity ? AncientAdvancedAttackFramework.networkId(owner) : 0;
        if (networkId > 0 && !AncientAdvancedAttackFramework.containsPoint(networkId, x, y, margin)) return false;
        for (ProbeEntity factory : probes) {
            if (!factory.isValid() || !factory.factory || ProbeFactoryLayout.moving(factory)) continue;
            if (ProbeFactoryLayout.blocksExit(x, y, margin, factory.factoryRadius, factory.x, factory.y)) return false;
        }
        return true;
    }

    private static void updateScanner(ProbeEntity factory) {
        Seq<ProbeEntity> group = teams.get(factory.team.id);
        int networkId = AncientAdvancedAttackFramework.networkId(factory);
        int total = group == null ? 1 : group.count(probe -> AncientAdvancedAttackFramework.networkId(probe) == networkId);
        int active = 0;
        for (ProbeScannerEntity scanner : scanners) {
            if (scanner.isValid() && scanner.team == factory.team
                    && AncientAdvancedAttackFramework.networkForProbeOwner(scanner.ownerId) == networkId) active++;
        }
        int max = Math.max(1, total / 10);
        if (active >= max || factory.scannerChildren > 0 || Time.time < factory.scannerCooldownUntil) return;

        Building target = findScanTarget(factory);
        if (target == null || AncientUnitTypes.probeScannerPhantom == null) return;

        ProbeScannerEntity scanner = (ProbeScannerEntity) AncientUnitTypes.probeScannerPhantom.create(factory.team);
        scanner.ownerId = factory.id();
        scanner.targetTile = target.tile.array();
        scanner.set(factory.x, factory.y);
        scanner.add();
        scanners.add(scanner);
        factory.scannerChildren++;
        Fx.spawn.at(scanner.x, scanner.y, scanner.hitSize, factory.team.color);
    }

    private static Building findScanTarget(ProbeEntity factory) {
        Team enemy = enemyTeam(factory.team);
        if (enemy == null) return null;
        factory.targetTeam = enemy;
        int networkId = AncientAdvancedAttackFramework.networkId(factory);
        return Vars.indexer.findTile(enemy, factory.x, factory.y, factory.scanRange,
                building -> building.block.priority >= TargetPriority.base
                        && (networkId <= 0 || AncientAdvancedAttackFramework.containsPoint(networkId, building.x, building.y,
                        building.block.size * Vars.tilesize * 0.5f + factory.hitSize)));
    }

    private static void updateEconomy(float elapsed) {
        if (candidateTimer.get(0, 600f)
                || candidateWorldWidth != world.width() || candidateWorldHeight != world.height()) rebuildCandidates();
        targetSearchBudget = TARGETS_PER_UPDATE;
        for (ProbeEntity probe : probes) {
            if (probe.isValid() && probe.factory) consumeFactoryItems(probe);
        }
        updateProductionAssistants();
        rebuildReservations();

        for (ProbeEntity probe : probes) {
            if (!probe.isValid()) continue;
            if (probe.factoryCandidate) {
                updateFactoryCandidate(probe);
            } else if (probe.factory && updateFactoryPlacement(probe)) {
                updateProduction(probe, elapsed);
            }
        }

        for (ProbeEntity probe : probes) {
            if (!probe.isValid() || probe.factory || probe.factoryCandidate) continue;
            ProbeEntity factory = findFactory(probe);
            if (factory != null) updateMiningProbe(probe, factory, elapsed);
        }

        for (ProbeMiningEntity miner : miners) {
            if (!miner.isValid()) continue;
            ProbeEntity factory = miner.owner();
            if (factory != null) updateMiningPhantom(miner, factory, elapsed);
        }
    }

    private static void updateMiningProbe(ProbeEntity miner, ProbeEntity factory, float elapsed) {
        if (factory == null) return;
        if (isProductionAssistant(miner)) {
            if (ProbeFactoryLayout.inAssistantOrbit(miner, factory)) deliverItems(miner, factory);
            return;
        }
        if (shouldDeliver(miner, miner.miningTargetTile)) {
            if (miner.within(factory, deliveryRange(miner, factory))) {
                deliverItems(miner, factory);
                miner.miningTargetTile = -1;
                miner.miningWorkProgress = 0f;
                miner.miningTargetRetry = 0f;
            }
            return;
        }

        updateMiningTarget(miner, factory);
        Tile tile = targetTile(miner.miningTargetTile);
        if (!canHarvest(miner, tile) || !withinMiningRange(miner, tile)) return;
        miner.miningWorkProgress += miningIncrement(miner, tile, elapsed);
        if (miner.miningWorkProgress >= 1f) {
            int amount = (int) miner.miningWorkProgress;
            miner.miningWorkProgress -= amount;
            collect(miner, tile, factory, amount);
        }
    }

    private static boolean readyToProduce(ProbeEntity factory) {
        return factory != null && factory.isValid() && factory.factory && factory.selectedProduction != null
                && factory.productionRequirement > 0f && factory.productionContribution >= factory.productionRequirement
                && factory.factoryRadius >= ProbeProductionPlan.factoryRadius(factory.selectedProduction)
                && !ProbeFactoryLayout.moving(factory) && ProbeFactoryParts.stationary(factory);
    }

    public static boolean isProductionAssistant(ProbeEntity probe) {
        return !probe.factory && !probe.factoryCandidate && probe.productionAssistIndex >= 0
                && readyToProduce(probe.factoryOwner());
    }

    private static void updateProductionAssistants() {
        for (ProbeEntity probe : probes) {
            probe.productionSpeed = 1f;
            probe.productionAssistIndex = -1;
            probe.productionAssistCount = 0;
        }
        for (ProbeEntity factory : probes) {
            if (!readyToProduce(factory)) continue;
            Seq<ProbeEntity> workers = factoryWorkers.get(factory.id());
            if (workers == null) continue;
            int helpers = workers.count(worker -> worker.isValid() && !worker.factory && !worker.factoryCandidate
                    && worker.team == factory.team && worker.factoryId == factory.id()) / 2;
            int index = 0;
            for (ProbeEntity worker : workers) {
                if (index >= helpers) break;
                if (!worker.isValid() || worker.factory || worker.factoryCandidate
                        || worker.team != factory.team || worker.factoryId != factory.id()) continue;
                worker.productionAssistIndex = index++;
                worker.productionAssistCount = helpers;
                worker.miningTargetTile = -1;
                worker.miningWorkProgress = 0f;
                if (ProbeFactoryLayout.inAssistantOrbit(worker, factory)) factory.productionSpeed += 1f;
            }
        }
    }

    private static void collect(Unit miner, Tile tile, ProbeEntity factory, int amount) {
        if (tile.build != null && tile.build.team == Team.derelict) {
            collect(factory, tile);
            return;
        }

        Item item = miner.getMineResult(tile);
        if (item == null) return;
        int collected = Math.min(amount, Math.max(0, miner.itemCapacity() - miner.stack.amount));
        if (collected <= 0) return;
        miner.addItem(item, collected);
        showItemTransfer(item, collected, tile.worldx(), tile.worldy(), miner);
    }

    private static void updateMiningPhantom(ProbeMiningEntity miner, ProbeEntity factory, float elapsed) {
        if (shouldDeliver(miner, miner.targetTile)) {
            if (miner.within(factory, deliveryRange(miner, factory))) {
                deliverItems(miner, factory);
                miner.targetTile = -1;
                miner.workProgress = 0f;
                miner.targetRetry = 0f;
            }
            return;
        }

        if (!canHarvest(miner, targetTile(miner.targetTile)) && targetSearchBudget > 0 && Time.time >= miner.targetRetry) {
            miner.targetTile = chooseTarget(factory, miner, false);
            miner.workProgress = 0f;
            miner.targetRetry = Time.time + SUPPORT_INTERVAL;
        }
        Tile tile = targetTile(miner.targetTile);
        if (!canHarvest(miner, tile) || !withinMiningRange(miner, tile)) return;
        miner.workProgress += miningIncrement(miner, tile, elapsed);
        if (miner.workProgress >= 1f) {
            int amount = (int) miner.workProgress;
            miner.workProgress -= amount;
            collect(miner, tile, factory, amount);
        }
    }

    private static void updateMiningTarget(ProbeEntity miner, ProbeEntity factory) {
        if (canHarvest(miner, targetTile(miner.miningTargetTile)) || targetSearchBudget <= 0 || Time.time < miner.miningTargetRetry) return;
        miner.miningTargetTile = chooseTarget(factory, miner, false);
        miner.miningWorkProgress = 0f;
        miner.miningTargetRetry = Time.time + SUPPORT_INTERVAL;
    }

    private static int chooseTarget(ProbeEntity factory, Unit miner, boolean deployment) {
        targetSearchBudget--;
        if (candidates.isEmpty()) return -1;
        int seed = miner.id();
        Tile selected = null;
        float best = Float.NEGATIVE_INFINITY;
        boolean diverse = !deployment && Mathf.randomSeed(seed * 523L) < DIVERSE_MINER_CHANCE;
        float preferredValue = Mathf.randomSeed(seed * 953L, 1f, 3f);
        targetScores.clear();
        int networkId = AncientAdvancedAttackFramework.networkId(factory);
        IntSet used = reservations(factory.team, networkId);
        Team enemy = enemyTeam(factory.team);
        Building enemyCore = enemy == null ? null : enemy.core();
        int limit = Math.min(deployment ? MAX_DEPLOYMENT_CANDIDATES : MAX_CANDIDATES, candidates.size);
        int start = targetSearchCursor % candidates.size;
        targetSearchCursor = (start + 1) % candidates.size;
        for (int checked = 0; checked < limit; checked++) {
            Tile candidate = candidates.get((int) ((start + (long) checked * candidates.size / limit) % candidates.size));
            if (!validCandidate(candidate) || used.contains(candidate.array())) continue;
            if (deployment && !canUseMine(factory, candidate)) continue;
            if (!deployment && !canHarvest(miner, candidate)) continue;
            Item item = candidate.build != null ? null : deployment
                    ? (candidate.drop() != null ? candidate.drop() : candidate.wallDrop()) : miner.getMineResult(candidate);
            float value = item == null ? buildingValue(candidate.build) : resourceValue(item);
            float resourceScore = value * 100f;
            if (diverse) {
                resourceScore = item == null ? 0f : targetScores.get(item, -1f);
                if (resourceScore < 0f) {
                    resourceScore = 80f / (1f + Math.abs(value - preferredValue))
                            + Mathf.randomSeed(seed * 31L + item.id * 8191L, 20f);
                    targetScores.put(item, resourceScore);
                }
            }
            float distance = enemyCore == null ? 0f : candidate.dst(enemyCore);
            float local = miner.dst(candidate.worldx(), candidate.worldy());
            float score = resourceScore + distance * 0.025f - local * (diverse ? 0.05f : 0.02f);
            if (score > best) {
                Tile target = deployment ? ProbeFactoryLayout.findAnchor(factory, candidate, probes) : candidate;
                if (target == null) continue;
                best = score;
                selected = target;
            }
        }
        if (selected == null) return -1;
        used.add(selected.array());
        return selected.array();
    }

    private static IntSet reservations(Team team, int networkId) {
        int key = reservationKey(team, networkId);
        IntSet used = reservedTargets.get(key);
        if (used == null) {
            used = new IntSet();
            reservedTargets.put(key, used);
        }
        return used;
    }

    private static int reservationKey(Team team, int networkId) {
        return networkId > 0 ? networkId : -team.id - 1;
    }

    private static void rebuildReservations() {
        for (IntMap.Entry<IntSet> entry : reservedTargets) entry.value.clear();
        for (ProbeEntity probe : probes) {
            if (probe.isValid() && !probe.factory && probe.miningTargetTile >= 0) {
                reservations(probe.team, AncientAdvancedAttackFramework.networkId(probe)).add(probe.miningTargetTile);
            }
        }
        for (ProbeMiningEntity miner : miners) {
            if (miner.isValid() && miner.targetTile >= 0) {
                reservations(miner.team, AncientAdvancedAttackFramework.networkForProbeOwner(miner.ownerId)).add(miner.targetTile);
            }
        }
    }

    public static boolean shouldDeliver(Unit miner, int target) {
        if (!miner.hasItem()) return false;
        Tile tile = targetTile(target);
        if (miner.stack.amount >= miner.itemCapacity() || !canHarvest(miner, tile)) return true;
        Item item = miner.getMineResult(tile);
        return item != miner.item();
    }

    public static boolean canHarvest(Unit miner, Tile tile) {
        if (!validCandidate(tile) || !miner.canMine() || tile.build == null && !miner.validMine(tile, false)) return false;
        int networkId = networkId(miner);
        if (networkId <= 0) return true;

        float margin = Math.max(miningMinimumRange(miner), miner.hitSize * 0.5f) + Vars.tilesize;
        float x = tile.worldx(), y = tile.worldy();
        return x >= margin && y >= margin && x <= world.unitWidth() - margin && y <= world.unitHeight() - margin
                && AncientAdvancedAttackFramework.containsMiningPoint(networkId, x, y, 0f);
    }

    public static boolean canUseMine(ProbeEntity factory, Tile tile) {
        if (factory == null || tile == null) return false;
        int networkId = AncientAdvancedAttackFramework.networkId(factory);
        return networkId <= 0 || AncientAdvancedAttackFramework.containsPoint(networkId, tile.worldx(), tile.worldy(),
                Math.max(MINING_STANDOFF, factory.hitSize * 0.5f));
    }

    private static int networkId(Unit unit) {
        if (unit instanceof ProbeEntity) return AncientAdvancedAttackFramework.networkId(unit);
        if (unit instanceof ProbeMiningEntity miner) return AncientAdvancedAttackFramework.networkForProbeOwner(miner.ownerId);
        if (unit instanceof ProbeScannerEntity scanner) return AncientAdvancedAttackFramework.networkForProbeOwner(scanner.ownerId);
        return 0;
    }

    public static boolean withinMiningRange(Unit miner, Tile tile) {
        if (tile == null || !miner.within(tile.worldx(), tile.worldy(), miner.type.mineRange)) return false;
        float minimum = miningMinimumRange(miner);
        if (miner.dst2(tile.worldx(), tile.worldy()) < minimum * minimum) return false;
        int networkId = networkId(miner);
        return networkId <= 0 || canStandToMine(miner, networkId, miner.x, miner.y);
    }

    private static float miningMinimumRange(Unit miner) {
        return Math.min(MINING_STANDOFF, miner.type.mineRange * 0.8f);
    }

    public static void approachMine(AIController controller, Unit miner, Tile tile) {
        if (withinMiningRange(miner, tile)) {
            miner.vel.setZero();
        } else {
            float minimum = miningMinimumRange(miner);
            float distance = (minimum + miner.type.mineRange) / 2f;
            int networkId = networkId(miner);
            if (networkId > 0) {
                Vec2 position = miningPosition(miner, tile, networkId, distance);
                if (position == null) miner.vel.setZero();
                else controller.moveTo(position, 0f, 8f, false, null);
            } else if (miner.dst2(tile.worldx(), tile.worldy()) < minimum * minimum) {
                Tmp.v1.set(miner.x - tile.worldx(), miner.y - tile.worldy());
                if (Tmp.v1.isZero()) Tmp.v1.trns(Mathf.randomSeed(miner.id(), 360f), 1f);
                Tmp.v1.setLength(distance).add(tile.worldx(), tile.worldy());
                controller.moveTo(Tmp.v1, 0f, 8f, false, null);
            } else {
                controller.moveTo(Tmp.v1.set(tile.worldx(), tile.worldy()), distance, 8f, false, null);
            }
        }
        miner.lookAt(tile.worldx(), tile.worldy());
    }

    private static boolean canStandToMine(Unit miner, int networkId, float x, float y) {
        float margin = miner.hitSize * 0.5f + Vars.tilesize;
        return AncientAdvancedAttackFramework.containsMiningPoint(networkId, x, y, margin);
    }

    private static Vec2 miningPosition(Unit miner, Tile tile, int networkId, float distance) {
        float x = tile.worldx(), y = tile.worldy();
        Vec2 position = Tmp.v1.set(miner.x - x, miner.y - y);
        if (position.isZero()) position.trns(Mathf.randomSeed(miner.id(), 360f), 1f);
        position.setLength(distance).add(x, y);
        if (canStandToMine(miner, networkId, position.x, position.y)) return position;

        var node = AncientAdvancedAttackFramework.nearestNode(networkId, x, y);
        if (node == null) return null;
        float inward = Mathf.angle(node.x - x, node.y - y);
        for (int i = 0; i < 8; i++) {
            position.trns(inward + i * 45f, distance).add(x, y);
            if (canStandToMine(miner, networkId, position.x, position.y)) return position;
        }
        return null;
    }

    public static float deliveryRange(Unit miner, ProbeEntity factory) {
        return (miner.hitSize + factory.hitSize) * 0.5f + Vars.tilesize;
    }

    private static float miningIncrement(Unit miner, Tile tile, float elapsed) {
        Item item = miner.getMineResult(tile);
        float duration = 50f + (miner.type.mineHardnessScaling && item != null ? item.hardness * 15f : 15f);
        return elapsed * miner.type.mineSpeed * state.rules.unitMineSpeed(miner.team) / duration;
    }

    private static void collect(ProbeEntity factory, Tile tile) {
        if (tile.build != null && tile.build.team == Team.derelict) {
            ItemStack[] requirements = tile.build.block.requirements;
            for (ItemStack stack : requirements) {
                if (stack.item != null && stack.amount > 0) deliver(factory, stack.item, Math.max(1, stack.amount / 4));
            }
            tile.build.kill();
            return;
        }

        Item item = tile.drop() != null ? tile.drop() : tile.wallDrop();
        if (item == null) return;
        deliver(factory, item, 1);
    }

    private static void deliverItems(Unit miner, ProbeEntity factory) {
        Item item = miner.item();
        int amount = miner.stack.amount;
        deliver(factory, item, amount);
        miner.clearItem();
        showItemTransfer(item, amount, miner.x, miner.y, factory);
    }

    private static void showItemTransfer(Item item, int amount, float x, float y, Unit to) {
        if (item == null || amount <= 0) return;
        Call.transferItemEffect(item, x, y, to);
        int particles = Mathf.clamp(amount / 3, 1, 8);
        for (int particle = 1; particle < particles; particle++) {
            Time.run(particle * 3f, () -> {
                if (to.isValid()) Call.transferItemEffect(item, x, y, to);
            });
        }
    }

    private static void deliver(ProbeEntity factory, Item item, int amount) {
        if (item == null || amount <= 0) return;
        factory.productionContribution += amount * ThreatLevel.getItemWeight(item);
        updateProgress(factory);
    }

    private static void consumeFactoryItems(ProbeEntity factory) {
        if (!factory.hasItem()) return;
        Item item = factory.item();
        int amount = factory.stack.amount;
        factory.clearItem();
        deliver(factory, item, amount);
    }

    private static void updateProgress(ProbeEntity factory) {
        factory.productionProgress = factory.productionRequirement <= 0f
                || factory.productionContribution < factory.productionRequirement ? 0f : Mathf.clamp(factory.productionProgress);
    }

    public static float resourceProgress(ProbeEntity factory) {
        return factory.productionRequirement <= 0f ? 0f
                : Mathf.clamp(factory.productionContribution / factory.productionRequirement);
    }

    private static boolean validCandidate(Tile tile) {
        if (tile == null) return false;
        if (tile.build != null) return tile.build.team == Team.derelict && tile.build.block.requirements.length > 0;
        return tile.drop() != null || tile.wallDrop() != null;
    }

    private static float buildingValue(Building build) {
        if (build == null || build.block.requirements == null) return 0f;
        float cached = recycleValues.get(build.block, -1f);
        if (cached >= 0f) return cached;
        float value = 0f;
        for (ItemStack stack : build.block.requirements) value += stack.amount * resourceValue(stack.item);
        recycleValues.put(build.block, value);
        return value;
    }

    private static float resourceValue(Item item) {
        if (item == null) return 0f;
        float cached = resourceValues.get(item, -1f);
        if (cached >= 0f) return cached;
        float value = ThreatLevel.getItemWeight(item);
        resourceValues.put(item, value);
        return value;
    }

    public static Tile targetTile(int array) {
        return array < 0 || world == null || array >= (long) world.width() * world.height() ? null : world.tiles.geti(array);
    }

    private static void rebuildCandidates() {
        candidates.clear();
        resourceValues.clear();
        targetScores.clear();
        recycleValues.clear();
        candidateWorldWidth = world.width();
        candidateWorldHeight = world.height();
        for (Tile tile : world.tiles) {
            if (validCandidate(tile) && (tile.build == null || tile == tile.build.tile)) candidates.add(tile);
        }
        targetSearchCursor = 0;
        candidateTimer.reset(0, 0f);
    }

    private static void spawnMiningPhantom(ProbeEntity factory) {
        if (AncientUnitTypes.probeMiningPhantom == null) return;
        ProbeMiningEntity miner = (ProbeMiningEntity) AncientUnitTypes.probeMiningPhantom.create(factory.team);
        miner.ownerId = factory.id();
        miner.set(factory.x + Mathf.random(-16f, 16f), factory.y + Mathf.random(-16f, 16f));
        miner.health = Math.max(1f, factory.maxHealth * 0.1f);
        miner.add();
        miners.add(miner);
        factory.miningChildren++;
        Fx.spawn.at(miner.x, miner.y, miner.hitSize, factory.team.color);
    }

    private static void maintainMiningSupport(ProbeEntity factory) {
        if (factory == null || !factory.factory || AncientUnitTypes.probeMiningPhantom == null) return;
        Seq<ProbeEntity> group = teams.get(factory.team.id);
        int workers = group == null ? 0 : group.count(probe -> !probe.factory && !probe.factoryCandidate && probe.factoryId == factory.id());
        if (workers > 0) {
            for (ProbeMiningEntity miner : miners) {
                if (miner.isValid() && miner.ownerId == factory.id() && !miner.hasItem()) miner.kill();
            }
        } else if (factory.miningChildren == 0) {
            spawnMiningPhantom(factory);
        }
    }

    public static void onMiningRemoved(ProbeMiningEntity miner) {
        Unit unit = Groups.unit.getByID(miner.ownerId);
        if (unit instanceof ProbeEntity factory) factory.miningChildren = Math.max(0, factory.miningChildren - 1);
    }

    public static void onScannerRemoved(int ownerId) {
        Unit unit = Groups.unit.getByID(ownerId);
        if (unit instanceof ProbeEntity factory) {
            factory.scannerChildren = Math.max(0, factory.scannerChildren - 1);
            factory.scannerCooldownUntil = Time.time + SCANNER_COOLDOWN;
        }
    }

    public static void drawMining(Unit miner, int target, float progress) {
        Tile tile = targetTile(target);
        if (!canHarvest(miner, tile) || shouldDeliver(miner, target) || !withinMiningRange(miner, tile)) return;
        float z = Draw.z();
        Draw.z(Layer.effect);
        Draw.color(miner.team.color);
        Lines.stroke(0.7f);
        Lines.line(miner.x, miner.y, tile.worldx(), tile.worldy());
        Lines.circle(tile.worldx(), tile.worldy(), 2f + progress * 2f);
        Draw.reset();
        Draw.z(z);
    }

    public static void drawFactory(ProbeEntity factory) {
        if (factory != null) ProbeFactoryRenderer.draw(factory);
    }

    private static Team enemyTeam(Team team) {
        if (state.rules.defaultTeam != null && state.rules.defaultTeam != team) return state.rules.defaultTeam;
        if (state.rules.waveTeam != null && state.rules.waveTeam != team) return state.rules.waveTeam;
        Team selected = null;
        float distance = Float.MAX_VALUE;
        Building ownCore = team.core();
        for (Team candidate : Team.all) {
            if (candidate == team || !candidate.active() || candidate.core() == null) continue;
            float dst = ownCore == null ? 0f : candidate.core().dst2(ownCore);
            if (dst < distance) {
                distance = dst;
                selected = candidate;
            }
        }
        return selected;
    }

    private static void clear() {
        probes.clear();
        teams.clear();
        factoryWorkers.clear();
        miners.clear();
        scanners.clear();
        reservedTargets.clear();
        candidates.clear();
        resourceValues.clear();
        targetScores.clear();
        recycleValues.clear();
        supportTimer.reset(0, SUPPORT_INTERVAL);
        economyTimer.reset(0, 0f);
        candidateTimer.reset(0, 600f);
        candidateWorldWidth = candidateWorldHeight = -1;
        targetSearchCursor = 0;
        rolesDirty = true;
    }
}
