package newhorizon.expand.units.advanced;

import arc.Core;
import arc.Events;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.IntSet;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.Time;
import mindustry.Vars;
import mindustry.ai.types.CommandAI;
import mindustry.ai.types.LogicAI;
import mindustry.entities.Units;
import mindustry.entities.units.UnitController;
import mindustry.game.EventType;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Groups;
import mindustry.gen.Player;
import mindustry.gen.Unit;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import mindustry.world.blocks.storage.CoreBlock;
import newhorizon.content.units.AncientUnitTypes;
import newhorizon.expand.logic.ThreatLevel;
import newhorizon.expand.logic.UnitProductionRecipe;
import newhorizon.expand.units.ai.AdvancedAI;
import newhorizon.expand.units.probe.ProbeColonyManager;
import newhorizon.expand.units.probe.ProbeFactoryExitAI;
import newhorizon.expand.units.probe.ProbeMiningEntity;
import newhorizon.expand.units.probe.ProbeScannerEntity;
import newhorizon.expand.units.unitEntity.ProbeEntity;
import newhorizon.expand.units.unitEntity.SynapticClusterEntity;

import java.util.ArrayList;
import java.util.Comparator;

public final class AncientAdvancedAttackFramework {
    public static final int NODE_SPACING_TILES = 20;
    public static final int NODE_OPERATION_RADIUS_TILES = 120;
    public static final float DAMAGE_RESET_TICKS = 5f * Time.toMinutes;
    public static final float DEFENSE_RALLY_RADIUS = 96f;

    private static final float NODE_MINING_RADIUS = 20f * Vars.tilesize;
    private static final float DISCOVERY_INTERVAL = 20f;
    private static final float SCHEDULER_INTERVAL = 180f;
    private static final float DEFENSE_INTERVAL = 30f;
    private static final float FIRST_CHILD_TICKS = 10f * Time.toSeconds;
    private static final float MAX_GROWTH_INTERVAL_TICKS = 120f * Time.toSeconds;
    private static final int MAX_GROWTH_INTERVAL_NODES = 100;
    private static final float GROWTH_RETRY_TICKS = 15f * Time.toSeconds;
    private static final float GROUP_WAIT_TICKS = 90f * Time.toSeconds;
    private static final float ATTACK_TICKS = 180f * Time.toSeconds;
    private static final float RETURN_TICKS = 60f * Time.toSeconds;
    private static final int LOSS_GROUPS_PER_NODE = 4;
    private static final IntSet recruitmentDisabled = new IntSet();
    private static final IntSet pendingDefense = new IntSet();
    private static final SynapticNodeIndex nodeIndex = new SynapticNodeIndex();
    private static SynapticNetworkState state;
    private static float discoveryTicks;
    private static float schedulerTicks;
    private static float defenseTicks;
    private static boolean scheduleNetworks;
    private static float clientNodeCacheTime = Float.NEGATIVE_INFINITY;
    private static int worldRevision;
    private static boolean initialized;

    private AncientAdvancedAttackFramework() {
    }

    public static void init(SynapticNetworkState networkState) {
        if (initialized) return;
        initialized = true;
        state = networkState;
        Events.on(EventType.ResetEvent.class, event -> beginWorldChange());
        Events.on(EventType.WorldLoadBeginEvent.class, event -> beginWorldChange());
        Events.on(EventType.TileChangeEvent.class, event -> SynapticNetworkExpansion.terrainChanged(event.tile));
        Events.on(EventType.TileFloorChangeEvent.class, event -> SynapticNetworkExpansion.terrainChanged(event.tile));
        Events.on(EventType.TileOverlayChangeEvent.class, event -> SynapticNetworkExpansion.terrainChanged(event.tile));
        Events.on(EventType.WorldLoadEvent.class, event -> {
            int revision = worldRevision;
            Core.app.post(() -> {
                if (revision == worldRevision) restoreWorld();
            });
        });
    }

    public static SynapticNetworkState state() {
        return state;
    }

    public static SynapticNetworkState.Network network(int id) {
        return state == null || id <= 0 ? null : state.networks.get(id);
    }

    public static SynapticClusterEntity coreNode(int networkId) {
        SynapticNetworkState.Network network = network(networkId);
        Unit unit = network == null ? null : Groups.unit.getByID(network.coreUnitId);
        return unit instanceof SynapticClusterEntity node && node.isValid() ? node : null;
    }

    public static int networkId(Unit unit) {
        if (unit == null || unit.team == null || state == null) return 0;
        if (unit instanceof SynapticClusterEntity node) return node.networkId;
        if (authoritative()) {
            SynapticNetworkState.UnitBinding binding = state.bindings.get(unit.id());
            return binding == null || binding.teamId != unit.team.id ? 0 : binding.networkId;
        }
        if (!(unit instanceof ProbeEntity probe)) return 0;
        refreshClientNodes();
        SynapticClusterEntity selected = nodeIndex.find(probe.team, 0, probe.x, probe.y, NODE_OPERATION_RADIUS_TILES * Vars.tilesize, true);
        return selected == null ? 0 : selected.networkId;
    }

    public static SynapticNetworkState.UnitBinding binding(Unit unit) {
        return unit == null || state == null ? null : state.bindings.get(unit.id());
    }

    public static SynapticNetworkState.CombatGroup group(Unit unit) {
        SynapticNetworkState.UnitBinding binding = binding(unit);
        return binding == null || binding.groupId <= 0 ? null : state.groups.get(binding.groupId);
    }

    public static SynapticClusterEntity defenseNode(SynapticNetworkState.CombatGroup group) {
        if (!group.canDefend() || group.defenseNodeId < 0) return null;
        SynapticNetworkState.Network network = network(group.networkId);
        if (network == null || network.status != SynapticNetworkState.ACTIVE) return null;
        return SynapticNetworkDefense.target(network, group.defenseNodeId);
    }

    public static SynapticNetworkState.NodeLoss lossTarget(SynapticNetworkState.CombatGroup group) {
        SynapticNetworkState.Network network = group == null ? null : network(group.networkId);
        return network == null || group.lossTargetNodeId < 0 ? null : network.nodeLosses.get(group.lossTargetNodeId);
    }

    public static void enableRecruitment(Team team, boolean enabled) {
        if (team == null) return;
        if (enabled) recruitmentDisabled.remove(team.id);
        else recruitmentDisabled.add(team.id);
    }

    public static boolean restoringWorld() {
        return state != null && (state.restoring || state.worldChanging);
    }

    public static void onManualCommand(Unit unit) {
        if (state == null || restoringWorld() || !authoritative()) return;
        SynapticNetworkState.UnitBinding binding = state.bindings.get(unit.id());
        if (binding == null || binding.groupId == 0) return;
        releaseGroupLock(binding);
        scheduleNetworks = true;
    }

    public static SynapticClusterEntity createNode(Team team, float x, float y) {
        if (!authoritative() || state == null || restoringWorld() || team == null
                || AncientUnitTypes.synapticCluster == null || !insideWorld(x, y, 0f)) return null;
        SynapticClusterEntity node = (SynapticClusterEntity) AncientUnitTypes.synapticCluster.create(team);
        node.set(x, y);
        node.add();
        return node.isValid() && node.networkId > 0 ? node : null;
    }

    private static boolean placeNode(SynapticClusterEntity node) {
        if (!insideWorld(node.x, node.y, 0f)) return false;
        float margin = node.hitSize * 0.5f + Vars.tilesize;
        if (!SynapticNetworkExpansion.openSite(node.x, node.y, margin)) {
            Tile site = SynapticNetworkExpansion.nearbyCoreSite(node.x, node.y, margin, nodeIndex);
            if (site == null) return false;
            node.set(site.worldx(), site.worldy());
        }
        SynapticNetworkState.Network network = nearestNetwork(node.team, node.x, node.y);
        SynapticClusterEntity core = network == null ? null : coreNode(network.id);
        if (core == null || !SynapticNetworkExpansion.reachable(network, core, node.x, node.y)) {
            if (!nodeIndex.canPlace(node.x, node.y)) return false;
            int id = state.nextNetworkId;
            state.nextNetworkId = nextId(id);
            network = new SynapticNetworkState.Network(id, node.team, node.id());
            state.networks.put(id, network);
            node.gridQ = node.gridR = 0;
        } else {
            SynapticNetworkExpansion.Slot slot = SynapticNetworkExpansion.findSlot(network, core, node.x, node.y, false, nodeIndex);
            if (slot == null) return false;
            node.set(slot.x(), slot.y());
            node.gridQ = slot.q();
            node.gridR = slot.r();
        }

        node.networkId = network.id;
        node.coreUnitId = network.coreUnitId;
        registerNewNode(node);
        return true;
    }

    private static void registerNewNode(SynapticClusterEntity node) {
        registerNode(node);
        discoveryTicks = DISCOVERY_INTERVAL;
        scheduleNetworks = true;
        ProbeColonyManager.invalidateRoles();
        Log.info("[New Horizon] Registered synaptic node @ in network @ with core @.", node.id(), node.networkId, node.coreUnitId);
    }

    public static boolean containsPoint(int networkId, float x, float y, float margin) {
        return containsPoint(networkId, x, y, NODE_OPERATION_RADIUS_TILES * Vars.tilesize, margin);
    }

    public static boolean containsMiningPoint(int networkId, float x, float y, float margin) {
        return containsPoint(networkId, x, y, NODE_MINING_RADIUS, margin);
    }

    private static boolean containsPoint(int networkId, float x, float y, float searchRadius, float margin) {
        float clearance = Math.max(0f, margin);
        float radius = searchRadius - clearance;
        if (networkId <= 0 || radius < 0f || !insideWorld(x, y, clearance)) return false;
        Team team = null;
        if (authoritative()) {
            SynapticNetworkState.Network network = network(networkId);
            if (network == null || network.status != SynapticNetworkState.ACTIVE) return false;
            SynapticClusterEntity core = coreNode(networkId);
            if (core == null || core.team != network.team) return false;
            if (core.dst2(x, y) <= radius * radius) return true;
            team = network.team;
        } else {
            refreshClientNodes();
        }
        return nodeIndex.find(team, networkId, x, y, radius, false) != null;
    }

    public static boolean containsTile(int networkId, Tile tile, float margin) {
        return tile != null && containsPoint(networkId, tile.worldx(), tile.worldy(), margin);
    }

    public static SynapticClusterEntity nearestNode(int networkId, float x, float y) {
        SynapticNetworkState.Network network = network(networkId);
        if (networkId <= 0 || (authoritative() && network == null)) return null;
        if (!authoritative()) refreshClientNodes();
        SynapticClusterEntity nearest = nodeIndex.find(network == null ? null : network.team, networkId,
                x, y, NODE_OPERATION_RADIUS_TILES * Vars.tilesize, true);
        if (nearest != null || network == null) return nearest;

        float distance = Float.POSITIVE_INFINITY;
        var ids = network.nodeIds.iterator();
        while (ids.hasNext) {
            Unit unit = Groups.unit.getByID(ids.next());
            if (!(unit instanceof SynapticClusterEntity node) || !node.isValid() || node.team != network.team) continue;
            float next = node.dst2(x, y);
            if (next < distance) {
                nearest = node;
                distance = next;
            }
        }
        return nearest;
    }

    public static Vec2 clampPoint(int networkId, float x, float y, float margin, Vec2 result) {
        if (containsPoint(networkId, x, y, margin)) return result.set(x, y);
        SynapticClusterEntity node = nearestNode(networkId, x, y);
        if (node == null) return result.set(x, y);
        float clearance = Math.max(0f, margin);
        float radius = Math.max(0f, NODE_OPERATION_RADIUS_TILES * Vars.tilesize - clearance);
        result.set(x - node.x, y - node.y).limit(radius).add(node);
        return result.set(Mathf.clamp(result.x, clearance, Vars.world.unitWidth() - clearance),
                Mathf.clamp(result.y, clearance, Vars.world.unitHeight() - clearance));
    }

    public static int networkForProbeOwner(int ownerId) {
        Unit owner = Groups.unit.getByID(ownerId);
        return owner == null ? 0 : networkId(owner);
    }

    public static void onProbeTeamChanged(ProbeEntity probe) {
        if (state == null || restoringWorld() || !authoritative()) return;
        SynapticNetworkState.UnitBinding binding = state.bindings.get(probe.id());
        if (binding != null) releaseBinding(probe, binding);
        onProbeAdded();
        ProbeColonyManager.invalidateRoles();
    }

    public static void onProbeAdded() {
        if (state != null && !state.networks.isEmpty()) discoveryTicks = DISCOVERY_INTERVAL;
    }

    public static void onFactoryDeployed(ProbeEntity factory) {
        if (isNetworkBound(factory)) scheduleNetworks = true;
    }

    public static int networkForFactory(int factoryId) {
        Unit unit = Groups.unit.getByID(factoryId);
        return unit instanceof ProbeEntity ? networkId(unit) : 0;
    }

    public static boolean isNetworkBound(ProbeEntity probe) {
        return networkId(probe) > 0;
    }

    public static String productionReason(ProbeEntity factory) {
        if (!authoritative()) return "";
        int networkId = networkId(factory);
        if (networkId <= 0) return "";
        for (SynapticNetworkState.ProductionRequest request : state.requests.values()) {
            if (request.factoryId == factory.id() && request.networkId == networkId) return request.reason;
        }
        return "";
    }

    public static SynapticNetworkState.ProductionRequest claimProductionRequest(ProbeEntity factory) {
        if (!authoritative() || restoringWorld() || !factory.isValid() || !factory.factory) return null;
        int networkId = networkId(factory);
        if (networkId <= 0) return null;
        SynapticNetworkState.ProductionRequest selected = null;
        int bestReadiness = -1;
        for (SynapticNetworkState.ProductionRequest request : state.requests.values()) {
            if (request.networkId != networkId) continue;
            if (request.factoryId == factory.id()) {
                if (hasStarted(factory, request) || canStart(request)) return request;
                request.factoryId = -1;
            }
            if (request.factoryId != -1) continue;
            UnitType type = request.type();
            if (!canStart(request, type)) continue;
            int readiness = !Units.canCreate(factory.team, type) ? 0
                    : factory.productionContribution >= UnitProductionRecipe.get(type).contribution ? 2 : 1;
            if (selected == null || request.priority > selected.priority
                    || request.priority == selected.priority && (readiness > bestReadiness
                    || readiness == bestReadiness && request.id < selected.id)) {
                selected = request;
                bestReadiness = readiness;
            }
        }
        if (selected != null) {
            selected.factoryId = factory.id();
            selected.reason = "IN_PROGRESS";
        }
        return selected;
    }

    public static boolean authorizesProduction(ProbeEntity factory) {
        int networkId = networkId(factory);
        if (factory.selectedProduction == null || networkId <= 0) return false;
        for (SynapticNetworkState.ProductionRequest request : state.requests.values()) {
            if (request.factoryId == factory.id() && request.networkId == networkId
                    && request.typeName.equals(factory.selectedProduction.name)
                    && (hasStarted(factory, request) || canStart(request))) return true;
        }
        return false;
    }

    private static boolean hasStarted(ProbeEntity factory, SynapticNetworkState.ProductionRequest request) {
        return factory.isValid() && factory.factory && factory.productionProgress > 0f && factory.selectedProduction != null
                && request.typeName.equals(factory.selectedProduction.name);
    }

    private static boolean canStart(SynapticNetworkState.ProductionRequest request) {
        return canStart(request, request.type());
    }

    private static boolean canStart(SynapticNetworkState.ProductionRequest request, UnitType type) {
        if (request.cancelled || request.remaining <= 0) return false;
        SynapticNetworkState.CombatGroup group = state.groups.get(request.groupId);
        if (group == null || group.status != SynapticNetworkState.GROUP_WAITING || group.networkId != request.networkId
                || !group.presetId.equals(request.presetId)) return false;
        AdvancedGroupPresets.Preset preset = AdvancedGroupPresets.get(group.presetId);
        return preset != null && type != null && type.constructor != null && preset.allows(type) && !type.isBanned()
                && type.supportsEnv(Vars.state.rules.env) && hasRecipe(type);
    }

    public static void releaseProductionRequest(ProbeEntity factory, SynapticNetworkState.ProductionRequest request, String reason) {
        if (factory == null || request == null || request.factoryId != factory.id()) return;
        request.factoryId = -1;
        request.reason = reason;
    }

    public static void updateProductionRequestReason(ProbeEntity factory, String reason) {
        if (factory == null || state == null) return;
        for (SynapticNetworkState.ProductionRequest request : state.requests.values()) {
            if (request.factoryId != factory.id() || request.networkId != networkId(factory)) continue;
            request.reason = reason;
            if ("IN_PROGRESS".equals(reason)) {
                SynapticNetworkState.CombatGroup group = state.groups.get(request.groupId);
                if (group != null && group.status == SynapticNetworkState.GROUP_WAITING) group.remainingTicks = GROUP_WAIT_TICKS;
            }
            return;
        }
    }

    public static void onProductionStarted(ProbeEntity factory, Unit unit) {
        if (!authoritative() || state == null || state.bindings.containsKey(unit.id()) || !isCombatUnit(unit)) return;
        int networkId = networkId(factory);
        SynapticNetworkState.UnitBinding binding = new SynapticNetworkState.UnitBinding(unit.id(), networkId,
                factory.team.id, unit.type.name, SynapticNetworkState.UnitBinding.PRODUCED);
        binding.factoryId = factory.id();
        binding.factoryExit = true;
        state.bindings.put(unit.id(), binding);
        for (SynapticNetworkState.ProductionRequest request : state.requests.values()) {
            if (request.networkId != networkId || request.factoryId != factory.id()
                    || !request.typeName.equals(unit.type.name)) continue;
            binding.requestId = request.id;
            request.remaining = Math.max(0, request.remaining - 1);
            request.inFlight++;
            request.factoryId = -1;
            request.reason = "WAIT_FACTORY_EXIT";
            request.producedUnitIds.add(unit.id());
            scheduleNetworks = true;
            break;
        }
    }

    public static void onFactoryExitFinished(Unit unit, int factoryId) {
        if (!authoritative() || state == null || !isCombatUnit(unit)) return;
        SynapticNetworkState.UnitBinding binding = state.bindings.get(unit.id());
        if (binding == null || binding.factoryId != factoryId) {
            Unit factory = Groups.unit.getByID(factoryId);
            if (!(factory instanceof ProbeEntity)) return;
            int networkId = networkId(factory);
            binding = new SynapticNetworkState.UnitBinding(unit.id(), networkId, unit.team.id,
                    unit.type.name, SynapticNetworkState.UnitBinding.PRODUCED);
            binding.factoryId = factoryId;
            state.bindings.put(unit.id(), binding);
        }
        if (!binding.factoryExit && unit.controller() instanceof AdvancedAI) return;
        binding.factoryExit = false;
        SynapticNetworkState.ProductionRequest request = state.requests.get(binding.requestId);
        if (request != null && request.producedUnitIds.remove((Integer) unit.id())) {
            request.inFlight = Math.max(0, request.inFlight - 1);
            if (request.remaining == 0 && request.inFlight == 0) state.requests.remove(request.id);
        }
        unit.vel.setZero();
        if (!externallyControlled(unit)) unit.controller(new AdvancedAI());
        attachToWaitingGroup(unit, binding, request == null ? null : state.groups.get(request.groupId));
        scheduleNetworks = true;
    }

    public static void onFactoryExitLost(Unit unit) {
        if (state == null || restoringWorld() || Groups.isClearing || !authoritative()) return;
        SynapticNetworkState.UnitBinding binding = state.bindings.get(unit.id());
        if (binding == null || !binding.factoryExit) return;
        releaseBinding(unit, binding);
        scheduleNetworks = true;
    }

    public static int nodeAt(SynapticNetworkState.Network network, int q, int r) {
        if (network == null) return -1;
        return network.grid.get(SynapticNodeIndex.key(q, r), -1);
    }

    public static void onNodeAdded(SynapticClusterEntity node) {
        if (!authoritative()) {
            SynapticNetworkRenderer.index(node);
            return;
        }
        if (state == null || restoringWorld() || !node.isValid()) return;
        if (node.networkId == 0) {
            if (!placeNode(node)) node.remove();
        } else if (network(node.networkId) != null) {
            registerNewNode(node);
        }
    }

    public static void onNodeRemoved(SynapticClusterEntity node) {
        nodeIndex.remove(node);
        if (state == null || node.networkId <= 0 || restoringWorld() || Groups.isClearing || !authoritative()) return;
        SynapticNetworkState.Network network = state.networks.get(node.networkId);
        if (network == null || network.status == SynapticNetworkState.COLLAPSING) return;
        if (node.id() == network.coreUnitId) {
            collapseNetwork(network);
            return;
        }
        network.nodeIds.remove(node.id());
        network.coverage = null;
        network.defenseRequests.remove(node.id());
        network.nodeIds.each(id -> {
            Unit unit = Groups.unit.getByID(id);
            if (unit instanceof SynapticClusterEntity child && child.bridgeSourceId == node.id()) child.bridgeSourceId = -1;
        });
        long key = SynapticNodeIndex.key(node.gridQ, node.gridR);
        if (network.grid.get(key, -1) == node.id()) {
            network.grid.remove(key);
        }
        scheduleNetworks = true;
    }

    public static void onNodeDestroyed(SynapticClusterEntity node) {
        if (state == null || node == null || !authoritative() || restoringWorld() || !node.isAdded() || node.isCore()) return;
        SynapticNetworkState.Network network = state.networks.get(node.networkId);
        if (network == null || network.status != SynapticNetworkState.ACTIVE || !network.nodeIds.contains(node.id())
                || network.nodeLosses.containsKey(node.id())) return;

        int front = SynapticNetworkExpansion.frontId(node.gridQ, node.gridR);
        network.nodeLosses.put(node.id(), new SynapticNetworkState.NodeLoss(node.id(), front,
                node.gridQ, node.gridR, node.x, node.y));
        network.recoveryTargetNodeCount = Math.max(network.recoveryTargetNodeCount,
                network.nodeIds.size + network.nodeLosses.size - 1);
        dispatchLossResponse(network);
        network.growthElapsed = 0f;
        scheduleNetworks = true;
        Log.info("[New Horizon] Synaptic node @ was destroyed on front @ of network @.", node.id(), front, network.id);
    }

    public static void onNodeDamaged(SynapticClusterEntity node, float loss) {
        if (state == null || node == null || !node.isValid() || loss <= 0f || !authoritative() || restoringWorld()) return;
        SynapticNetworkState.Network network = state.networks.get(node.networkId);
        if (network != null && network.status == SynapticNetworkState.ACTIVE) {
            network.lastDamagePressure += loss;
            SynapticNetworkDefense.recordHit(network, node);
            pendingDefense.add(network.id);
        }
    }

    public static void update() {
        if (state == null || restoringWorld() || !authoritative()
                || !Vars.state.isPlaying() || Vars.state.isPaused() || Vars.world == null) return;

        for (SynapticNetworkState.Network network : state.networks.values()) {
            if (SynapticNetworkDefense.advance(network, Time.delta)) pendingDefense.add(network.id);
        }
        state.damageResetRemaining -= Time.delta;
        if (state.damageResetRemaining <= 0f) {
            resetNodeDamage();
            state.damageResetRemaining = DAMAGE_RESET_TICKS;
            scheduleNetworks = true;
        }

        updateNodeGrowth(Time.delta);

        discoveryTicks += Time.delta;
        if (discoveryTicks >= DISCOVERY_INTERVAL) {
            discoveryTicks %= DISCOVERY_INTERVAL;
            discoverUnits();
        }

        schedulerTicks += Time.delta;
        if (scheduleNetworks || schedulerTicks >= SCHEDULER_INTERVAL) {
            float elapsed = schedulerTicks;
            schedulerTicks = 0f;
            scheduleNetworks = false;
            updateNetworks(elapsed);
        }

        defenseTicks = Math.min(DEFENSE_INTERVAL, defenseTicks + Time.delta);
        if (defenseTicks >= DEFENSE_INTERVAL && pendingDefense.notEmpty()) {
            pendingDefense.each(id -> {
                SynapticNetworkState.Network network = state.networks.get(id);
                if (network != null && network.status == SynapticNetworkState.ACTIVE) {
                    SynapticNetworkDefense.assign(network, state.groups.values());
                }
            });
            pendingDefense.clear();
            defenseTicks = 0f;
        }
    }

    private static void updateNodeGrowth(float elapsed) {
        for (SynapticNetworkState.Network network : state.networks.values()) {
            if (network.status != SynapticNetworkState.ACTIVE) continue;
            float progress = Mathf.clamp((network.nodeIds.size - 1f) / (MAX_GROWTH_INTERVAL_NODES - 1f));
            boolean recovering = !network.nodeLosses.isEmpty()
                    || network.recoveryTargetNodeCount > network.nodeIds.size;
            float interval = recovering ? FIRST_CHILD_TICKS
                    : Mathf.lerp(FIRST_CHILD_TICKS, MAX_GROWTH_INTERVAL_TICKS, progress);
            network.growthElapsed += elapsed;
            if (network.growthElapsed < interval) continue;
            if (growChild(network)) {
                network.growthElapsed = 0f;
            } else {
                float retryDelay = Math.min(interval, GROWTH_RETRY_TICKS);
                network.growthElapsed = Math.max(0f, interval - retryDelay);
            }
        }
    }

    private static boolean growChild(SynapticNetworkState.Network network) {
        SynapticClusterEntity core = coreNode(network.id);
        UnitType type = AncientUnitTypes.synapticCluster;
        if (core == null || core.team != network.team || core.networkId != network.id || !core.isCore()
                || type == null || type.isBanned() || !type.supportsEnv(Vars.state.rules.env)) return false;

        SynapticNetworkExpansion.Slot slot = SynapticNetworkExpansion.findSlot(network, core, core.x, core.y, true, nodeIndex);
        if (slot == null) return false;
        SynapticClusterEntity child = (SynapticClusterEntity) type.create(network.team);
        child.set(slot.x(), slot.y());
        child.gridQ = slot.q();
        child.gridR = slot.r();
        child.networkId = network.id;
        child.coreUnitId = core.id();
        child.bridgeSourceId = slot.bridgeSourceId();
        child.add();
        return child.isValid() && network.nodeIds.contains(child.id());
    }

    private static void beginWorldChange() {
        if (state == null) return;
        worldRevision++;
        recruitmentDisabled.clear();
        pendingDefense.clear();
        SynapticNetworkRenderer.clear();
        SynapticNetworkExpansion.clear();
        nodeIndex.clear();
        clientNodeCacheTime = Float.NEGATIVE_INFINITY;
        state.clear();
        state.worldChanging = true;
        state.restoring = true;
        discoveryTicks = 0f;
        schedulerTicks = 0f;
        defenseTicks = DEFENSE_INTERVAL;
        scheduleNetworks = false;
    }

    private static void restoreWorld() {
        if (state == null) return;
        state.worldChanging = false;
        if (!authoritative()) {
            state.restoring = false;
            return;
        }
        state.restoring = true;
        restoreNodes();
        float legacyDefenseTicks = state.restoreLegacyDefense ? state.damageResetRemaining : 0f;
        for (SynapticNetworkState.Network network : state.networks.values()) {
            SynapticNetworkDefense.restore(network, legacyDefenseTicks);
        }
        state.restoreLegacyDefense = false;

        ArrayList<Integer> staleBindings = new ArrayList<>();
        for (arc.struct.IntMap.Entry<SynapticNetworkState.UnitBinding> entry : state.bindings) {
            int id = entry.key;
            SynapticNetworkState.UnitBinding binding = entry.value;
            Unit unit = Groups.unit.getByID(id);
            SynapticNetworkState.Network network = state.networks.get(binding.networkId);
            if (unit == null || !unit.isValid() || network == null && binding.networkId > 0 || unit.team.id != binding.teamId
                    || !unit.type.name.equals(binding.typeName)) {
                staleBindings.add(id);
                continue;
            }
            if (binding.groupId > 0) {
                SynapticNetworkState.CombatGroup group = state.groups.get(binding.groupId);
                if (group == null || group.networkId != binding.networkId) releaseGroupLock(binding);
                else group.memberIds.add(id);
            }
            if (binding.source == SynapticNetworkState.UnitBinding.PROBE) continue;
            if (isCombatUnit(unit) && !binding.factoryExit && !externallyControlled(unit)) {
                unit.controller(new AdvancedAI());
            }
        }
        for (int id : staleBindings) releaseBinding(Groups.unit.getByID(id), state.bindings.get(id));

        Groups.unit.each(unit -> {
            if (!unit.isValid() || !isCombatUnit(unit) || unit.flag <= 0d || unit.flag != (int) unit.flag) return;
            Unit owner = Groups.unit.getByID((int) unit.flag);
            if (!(owner instanceof ProbeEntity factory) || factory.team != unit.team || state.bindings.containsKey(unit.id())) return;
            SynapticNetworkState.UnitBinding binding = new SynapticNetworkState.UnitBinding(unit.id(), 0,
                    unit.team.id, unit.type.name, SynapticNetworkState.UnitBinding.PRODUCED);
            binding.factoryId = factory.id();
            state.bindings.put(unit.id(), binding);
            if (!externallyControlled(unit)) unit.controller(new AdvancedAI());
        });

        ArrayList<Integer> invalidGroups = new ArrayList<>();
        for (arc.struct.IntMap.Entry<SynapticNetworkState.CombatGroup> entry : state.groups) {
            SynapticNetworkState.CombatGroup group = entry.value;
            SynapticNetworkState.Network network = state.networks.get(group.networkId);
            AdvancedGroupPresets.Preset preset = AdvancedGroupPresets.get(group.presetId);
            if (network == null || preset == null || preset.mode.id != group.aiMode) {
                invalidGroups.add(group.id);
                continue;
            }
            arc.struct.IntSeq invalidMembers = new arc.struct.IntSeq();
            group.memberIds.each(memberId -> {
                SynapticNetworkState.UnitBinding binding = state.bindings.get(memberId);
                if (binding == null || binding.groupId != group.id) invalidMembers.add(memberId);
            });
            for (int memberId : invalidMembers.toArray()) group.memberIds.remove(memberId);
            if (group.remainingTicks <= 0f) {
                if (group.status == SynapticNetworkState.GROUP_ACTIVE) group.remainingTicks = ATTACK_TICKS;
                if (group.status == SynapticNetworkState.GROUP_RETURNING) group.remainingTicks = RETURN_TICKS;
            }
        }
        for (int id : invalidGroups) {
            SynapticNetworkState.CombatGroup group = state.groups.get(id);
            if (group != null) cancelGroup(group);
        }

        auditProductionRequests();
        state.restoring = false;
        discoveryTicks = DISCOVERY_INTERVAL;
        scheduleNetworks = true;
        ProbeColonyManager.invalidateRoles();
        Log.info("[New Horizon] Restored @ synaptic network(s) and @ live unit binding(s).", state.networks.size, state.bindings.size);
    }

    private static void restoreNodes() {
        Seq<SynapticClusterEntity> nodes = new Seq<>();
        Groups.unit.each(unit -> {
            if (unit instanceof SynapticClusterEntity node && node.isValid()) nodes.add(node);
        });
        nodes.sort(Comparator.comparingInt(SynapticClusterEntity::id));
        IntSet cores = new IntSet();
        for (SynapticClusterEntity node : nodes) {
            if (node.networkId <= 0 || !node.isCore()) continue;
            SynapticNetworkState.Network network = state.networks.get(node.networkId);
            if (network == null) {
                network = new SynapticNetworkState.Network(node.networkId, node.team, node.id());
                state.networks.put(network.id, network);
            }
            if (network.coreUnitId == node.id() && network.team == node.team) {
                cores.add(network.id);
                state.nextNetworkId = Math.max(state.nextNetworkId, nextId(network.id));
            }
        }
        ArrayList<Integer> missingCores = new ArrayList<>();
        for (SynapticNetworkState.Network network : state.networks.values()) {
            if (!cores.contains(network.id)) missingCores.add(network.id);
        }
        for (int id : missingCores) {
            Log.warn("[New Horizon] Removing synaptic network @ without its saved core.", id);
            removeNetworkReferences(id);
        }
        for (SynapticClusterEntity node : nodes) {
            if (node.networkId <= 0) continue;
            SynapticNetworkState.Network network = network(node.networkId);
            if (network == null || node.team != network.team || node.coreUnitId != network.coreUnitId
                    || nodeAt(network, node.gridQ, node.gridR) >= 0) {
                Log.warn("[New Horizon] Removing synaptic node @ with an invalid saved network or grid position.", node.id());
                node.remove();
            } else {
                registerNode(node);
            }
        }
        for (SynapticClusterEntity node : nodes) {
            if (node.networkId == 0 && node.isValid() && !placeNode(node)) node.remove();
        }
        for (SynapticClusterEntity node : nodes) {
            if (node.isValid() && node.bridgeSourceId >= 0 && node.bridgeSource() == null) node.bridgeSourceId = -1;
        }
    }

    private static void registerNode(SynapticClusterEntity node) {
        SynapticNetworkState.Network network = state.networks.get(node.networkId);
        if (network == null) return;
        if (network.coreUnitId < 0) network.coreUnitId = node.coreUnitId;
        network.nodeIds.add(node.id());
        long key = SynapticNodeIndex.key(node.gridQ, node.gridR);
        int existing = network.grid.get(key, -1);
        if (existing < 0 || existing == node.id()) network.grid.put(key, node.id());
        int restoredLoss = -1;
        for (SynapticNetworkState.NodeLoss loss : network.nodeLosses.values()) {
            if (loss.gridQ == node.gridQ && loss.gridR == node.gridR) {
                restoredLoss = loss.id;
                break;
            }
        }
        if (restoredLoss >= 0) network.nodeLosses.remove(restoredLoss);
        if (network.recoveryTargetNodeCount > 0 && network.nodeIds.size >= network.recoveryTargetNodeCount) {
            network.nodeLosses.clear();
            network.recoveryTargetNodeCount = 0;
        }
        nodeIndex.add(node);
        network.coverage = null;
        SynapticNetworkRenderer.index(node);
    }

    private static SynapticNetworkState.Network nearestNetwork(Team team, float x, float y) {
        SynapticClusterEntity node = nodeIndex.find(team, 0, x, y, NODE_OPERATION_RADIUS_TILES * Vars.tilesize, true);
        SynapticNetworkState.Network network = node == null ? null : network(node.networkId);
        return network != null && network.status == SynapticNetworkState.ACTIVE && coreNode(network.id) != null ? network : null;
    }

    static boolean insideWorld(float x, float y, float margin) {
        return Vars.world != null && x >= margin && y >= margin
                && x <= Vars.world.unitWidth() - margin && y <= Vars.world.unitHeight() - margin;
    }

    private static int nextId(int current) {
        return current == Integer.MAX_VALUE || current <= 0 ? 1 : current + 1;
    }

    private static boolean authoritative() {
        return Vars.net == null || !Vars.net.client();
    }

    private static void refreshClientNodes() {
        if (clientNodeCacheTime == Time.time) return;
        nodeIndex.clear();
        Groups.unit.each(unit -> {
            if (unit instanceof SynapticClusterEntity node && node.isValid() && node.networkId > 0) nodeIndex.add(node);
        });
        clientNodeCacheTime = Time.time;
    }

    private static void collapseNetwork(SynapticNetworkState.Network network) {
        network.status = SynapticNetworkState.COLLAPSING;
        int networkId = network.id;
        arc.struct.Seq<SynapticClusterEntity> nodes = new arc.struct.Seq<>();
        Groups.unit.each(unit -> {
            if (unit instanceof SynapticClusterEntity node && node.networkId == networkId
                    && node.id() != network.coreUnitId) nodes.add(node);
        });
        for (SynapticClusterEntity node : nodes) if (node.isValid()) node.kill();
        removeNetworkReferences(networkId);
        Log.info("[New Horizon] Collapsed synaptic network @ after core unit @ was removed.", network.id, network.coreUnitId);
    }

    private static void removeNetworkReferences(int networkId) {
        pendingDefense.remove(networkId);
        ArrayList<Integer> groupIds = new ArrayList<>();
        for (SynapticNetworkState.CombatGroup group : state.groups.values()) {
            if (group.networkId == networkId) groupIds.add(group.id);
        }
        for (int id : groupIds) {
            SynapticNetworkState.CombatGroup group = state.groups.get(id);
            if (group != null) cancelGroup(group);
        }
        ArrayList<Integer> requestIds = new ArrayList<>();
        for (SynapticNetworkState.ProductionRequest request : state.requests.values()) {
            if (request.networkId == networkId) requestIds.add(request.id);
        }
        for (int id : requestIds) {
            SynapticNetworkState.ProductionRequest request = state.requests.get(id);
            if (request != null) stopUnstartedRequest(request);
            state.requests.remove(id);
        }
        ArrayList<Integer> bindingIds = new ArrayList<>();
        for (SynapticNetworkState.UnitBinding binding : state.bindings.values()) {
            if (binding.networkId == networkId) bindingIds.add(binding.unitId);
        }
        for (int id : bindingIds) {
            Unit unit = Groups.unit.getByID(id);
            SynapticNetworkState.UnitBinding binding = state.bindings.get(id);
            if (binding != null && binding.source == SynapticNetworkState.UnitBinding.PRODUCED) {
                releaseGroupLock(binding);
                binding.networkId = 0;
                continue;
            }
            releaseBinding(unit, binding);
        }
        state.networks.remove(networkId);
    }

    private static void cancelGroup(SynapticNetworkState.CombatGroup group) {
        group.status = SynapticNetworkState.GROUP_CANCELLED;
        for (int unitId : intArray(group.memberIds)) {
            SynapticNetworkState.UnitBinding binding = state.bindings.get(unitId);
            if (binding != null && binding.groupId == group.id) {
                binding.groupId = 0;
                binding.defenseAttackNodeId = -1;
            }
        }
        cancelGroupRequests(group);
        state.groups.remove(group.id);
    }

    private static void cancelGroupRequests(SynapticNetworkState.CombatGroup group) {
        ArrayList<Integer> requestIds = new ArrayList<>();
        for (SynapticNetworkState.ProductionRequest request : state.requests.values()) {
            if (request.groupId != group.id) continue;
            request.cancelled = true;
            request.remaining = 0;
            Unit assigned = Groups.unit.getByID(request.factoryId);
            if (!(assigned instanceof ProbeEntity factory) || !hasStarted(factory, request)) {
                stopUnstartedRequest(request);
                request.factoryId = -1;
            }
            if (request.inFlight == 0 && request.factoryId < 0) requestIds.add(request.id);
        }
        for (int id : requestIds) state.requests.remove(id);
    }

    private static void shrinkPatrolGroups(SynapticNetworkState.Network network) {
        ArrayList<SynapticNetworkState.CombatGroup> patrols = new ArrayList<>();
        int count = 0;
        for (SynapticNetworkState.CombatGroup group : state.groups.values()) {
            if (group.networkId != network.id || !group.patrolSlot) continue;
            count++;
            if (defenseNode(group) == null) patrols.add(group);
        }
        patrols.sort(Comparator.comparingInt(group -> group.id));
        while (count > network.nodeIds.size && !patrols.isEmpty()) {
            SynapticNetworkState.CombatGroup group = patrols.remove(patrols.size() - 1);
            group.patrolSlot = false;
            count--;
            if (group.status != SynapticNetworkState.GROUP_RETURNING) {
                cancelGroupRequests(group);
                beginReturn(group);
            }
        }
    }

    private static void resetNodeDamage() {
        for (SynapticNetworkState.Network network : state.networks.values()) {
            for (int id : intArray(network.nodeIds)) {
                Unit unit = Groups.unit.getByID(id);
                if (unit instanceof SynapticClusterEntity node && node.isValid()) node.recentDamage = 0f;
            }
            network.lastDamagePressure = 0f;
        }
    }

    private static void discoverUnits() {
        if (state.networks.isEmpty()) return;
        Groups.unit.each(unit -> {
            if (!unit.isValid() || unit.team == null) return;
            SynapticNetworkState.UnitBinding existing = state.bindings.get(unit.id());
            if (existing != null) {
                if (existing.teamId != unit.team.id || !unit.type.name.equals(existing.typeName)) {
                    releaseBinding(unit, existing);
                    existing = null;
                }
            }
            if (existing != null && existing.networkId > 0) {
                if (!state.networks.containsKey(existing.networkId)) {
                    releaseBinding(unit, existing);
                    return;
                }
                if (isCombatUnit(unit) && !existing.factoryExit) {
                    if (externallyControlled(unit)) releaseGroupLock(existing);
                    else if (!(unit.controller() instanceof AdvancedAI)) unit.controller(new AdvancedAI());
                }
                return;
            }
            if ((existing != null && existing.factoryExit) || ProbeColonyManager.isLeavingFactory(unit)) return;
            if (!(unit instanceof ProbeEntity) && (!isCombatUnit(unit)
                    || recruitmentDisabled.contains(unit.team.id) || externallyControlled(unit))) return;
            SynapticNetworkState.Network network = nearestNetwork(unit.team, unit.x, unit.y);
            if (network == null) return;
            if (unit instanceof ProbeEntity probe) {
                SynapticNetworkState.UnitBinding binding = new SynapticNetworkState.UnitBinding(unit.id(), network.id,
                        unit.team.id, unit.type.name, SynapticNetworkState.UnitBinding.PROBE);
                state.bindings.put(unit.id(), binding);
                stopProduction(probe);
                if (!probe.factory && probe.factoryOwner() == null) probe.factoryId = -1;
                Tile target = ProbeColonyManager.targetTile(probe.miningTargetTile);
                if (target != null && !containsTile(network.id, target, probe.hitSize * 0.5f + Vars.tilesize)) {
                    probe.miningTargetTile = probe.factory ? -2 : -1;
                    probe.miningTargetRetry = 0f;
                    probe.miningWorkProgress = 0f;
                }
                ProbeColonyManager.invalidateRoles();
                return;
            }
            if (!allowedByAvailablePreset(unit.type, network.team)) return;
            if (existing == null) {
                bindRecruit(unit, network);
            } else {
                existing.networkId = network.id;
                if (!(unit.controller() instanceof AdvancedAI)) unit.controller(new AdvancedAI());
                scheduleNetworks = true;
            }
        });

    }

    private static void updateNetworks(float elapsed) {
        auditNetworks();
        auditBindings();
        ArrayList<Integer> networkIds = new ArrayList<>();
        for (SynapticNetworkState.Network network : state.networks.values()) networkIds.add(network.id);
        for (int networkId : networkIds) {
            SynapticNetworkState.Network network = state.networks.get(networkId);
            if (network == null) continue;
            if (network.status != SynapticNetworkState.ACTIVE) continue;
            if (network.nodeLosses.isEmpty()) shrinkPatrolGroups(network);
            Seq<SynapticNetworkState.CombatGroup> groups = new Seq<>();
            for (SynapticNetworkState.CombatGroup group : state.groups.values()) {
                if (group.networkId == network.id) groups.add(group);
            }
            for (SynapticNetworkState.CombatGroup group : groups) {
                updateGroup(network, group, elapsed);
            }
            scheduleGroupProduction(network, groups);
            dispatchLossResponse(network);
            SynapticNetworkDefense.assign(network, state.groups.values());
            pendingDefense.remove(networkId);
        }
    }

    private static void updateGroup(SynapticNetworkState.Network network, SynapticNetworkState.CombatGroup group, float elapsed) {
        if (group.lossTargetNodeId >= 0) {
            SynapticNetworkState.NodeLoss loss = network.nodeLosses.get(group.lossTargetNodeId);
            if (loss == null) {
                group.lossTargetNodeId = -1;
                if (group.status != SynapticNetworkState.GROUP_WAITING) beginReturn(group);
                return;
            }
            group.anchorX = loss.x;
            group.anchorY = loss.y;
            if (group.status == SynapticNetworkState.GROUP_WAITING) {
                group.remainingTicks = GROUP_WAIT_TICKS;
                return;
            }
            if (group.memberIds.isEmpty()) {
                cancelGroup(group);
                return;
            }
            group.status = SynapticNetworkState.GROUP_ACTIVE;
            group.remainingTicks = ATTACK_TICKS;
            return;
        }
        boolean rallyingToDefense = group.status == SynapticNetworkState.GROUP_READY && defenseNode(group) != null;
        if (!rallyingToDefense) group.remainingTicks = Math.max(0f, group.remainingTicks - elapsed);
        switch (group.status) {
            case SynapticNetworkState.GROUP_WAITING -> {
                if (group.remainingTicks <= 0f) cancelGroup(group);
            }
            case SynapticNetworkState.GROUP_READY -> {
                if (groupAssembled(group)) {
                    group.status = SynapticNetworkState.GROUP_ACTIVE;
                    group.remainingTicks = ATTACK_TICKS;
                } else if (group.memberIds.isEmpty() || (!rallyingToDefense && group.remainingTicks <= 0f)) {
                    cancelGroup(group);
                }
            }
            case SynapticNetworkState.GROUP_ACTIVE -> {
                if (group.memberIds.isEmpty()) cancelGroup(group);
                else if (!group.patrolSlot) {
                    if (group.remainingTicks <= 0f) beginReturn(group);
                    else if (!validEnemyCore(network.team, group.targetTile)) {
                        Building replacement = nearestEnemyCore(network.team, group.anchorX, group.anchorY);
                        if (replacement == null) beginReturn(group);
                        else group.targetTile = replacement.tile.array();
                    }
                }
            }
            case SynapticNetworkState.GROUP_RETURNING -> {
                if (group.remainingTicks <= 0f || groupReturned(group)) cancelGroup(group);
            }
        }
    }

    private static void dispatchLossResponse(SynapticNetworkState.Network network) {
        SynapticNetworkState.NodeLoss target = strongestLossFront(network);
        if (target == null) return;

        Seq<SynapticNetworkState.CombatGroup> available = new Seq<>();
        for (SynapticNetworkState.CombatGroup group : state.groups.values()) {
            if (group.networkId == network.id && group.status != SynapticNetworkState.GROUP_CANCELLED
                    && !group.memberIds.isEmpty()) {
                available.add(group);
            }
        }
        if (available.isEmpty()) return;

        float responseFraction = Math.min(1f, 0.8f + 0.2f * (network.nodeLosses.size - 1));
        int wanted = Math.min(available.size, Mathf.ceil(available.size * responseFraction));
        available.sort((first, second) -> {
            int bySize = Integer.compare(second.memberIds.size, first.memberIds.size);
            return bySize != 0 ? bySize : Integer.compare(first.id, second.id);
        });
        for (int i = 0; i < wanted; i++) {
            SynapticNetworkState.CombatGroup group = available.get(i);
            boolean changedTarget = group.lossTargetNodeId != target.id;
            group.lossTargetNodeId = target.id;
            group.patrolSlot = false;
            group.defenseNodeId = -1;
            group.anchorX = target.x;
            group.anchorY = target.y;
            group.targetTile = -1;
            if (changedTarget && group.status != SynapticNetworkState.GROUP_WAITING) {
                group.status = SynapticNetworkState.GROUP_ACTIVE;
                group.remainingTicks = ATTACK_TICKS;
            }
        }
    }

    private static SynapticNetworkState.NodeLoss strongestLossFront(SynapticNetworkState.Network network) {
        int[] lossesByFront = new int[SynapticNodeIndex.NEIGHBORS.length];
        for (SynapticNetworkState.NodeLoss loss : network.nodeLosses.values()) lossesByFront[loss.frontId]++;
        int front = -1;
        for (int candidate = 0; candidate < lossesByFront.length; candidate++) {
            if (front < 0 || lossesByFront[candidate] > lossesByFront[front]) front = candidate;
        }

        SynapticClusterEntity core = coreNode(network.id);
        float originX = core == null ? 0f : core.x;
        float originY = core == null ? 0f : core.y;
        SynapticNetworkState.NodeLoss target = null;
        float farthest = Float.NEGATIVE_INFINITY;
        for (SynapticNetworkState.NodeLoss loss : network.nodeLosses.values()) {
            if (loss.frontId != front) continue;
            float distance = Mathf.dst2(originX, originY, loss.x, loss.y);
            if (distance > farthest || distance == farthest && (target == null || loss.id < target.id)) {
                target = loss;
                farthest = distance;
            }
        }
        return target;
    }

    private static void beginReturn(SynapticNetworkState.CombatGroup group) {
        group.status = SynapticNetworkState.GROUP_RETURNING;
        group.remainingTicks = RETURN_TICKS;
    }

    private static boolean isCombatUnit(Unit unit) {
        return !(unit instanceof ProbeEntity || unit instanceof SynapticClusterEntity || unit instanceof ProbeMiningEntity
                || unit instanceof ProbeScannerEntity) && unit.type != AncientUnitTypes.nucleoid;
    }

    static boolean externallyControlled(Unit unit) {
        UnitController controller = unit.controller();
        if (controller instanceof AdvancedAI ai) return ai.hasManualOrder();
        return controller instanceof Player || controller instanceof LogicAI
                || controller instanceof CommandAI command && !(command instanceof ProbeFactoryExitAI)
                && (command.hasCommand() || command.attackTarget != null || command.commandQueue.any());
    }

    private static boolean allowedByAvailablePreset(UnitType type, Team team) {
        int level = Math.max(1, ThreatLevel.getTeamThreat(team));
        for (AdvancedGroupPresets.Preset preset : AdvancedGroupPresets.all()) {
            if (preset.minThreat <= level && preset.allows(type)) return true;
        }
        return false;
    }

    private static void bindRecruit(Unit unit, SynapticNetworkState.Network network) {
        SynapticNetworkState.UnitBinding binding = new SynapticNetworkState.UnitBinding(unit.id(), network.id,
                unit.team.id, unit.type.name, SynapticNetworkState.UnitBinding.RECRUITED);
        state.bindings.put(unit.id(), binding);
        unit.controller(new AdvancedAI());
        scheduleNetworks = true;
    }

    private static void attachToWaitingGroup(Unit unit, SynapticNetworkState.UnitBinding binding,
                                             SynapticNetworkState.CombatGroup requestedGroup) {
        if (!isCombatUnit(unit) || binding.factoryExit || binding.groupId > 0 || externallyControlled(unit)) return;
        SynapticNetworkState.Network network = state.networks.get(binding.networkId);
        if (network == null || network.team != unit.team) return;
        SynapticNetworkState.CombatGroup selected = requestedGroup;
        if (!hasVacancy(network, selected, unit.type)) {
            selected = null;
            for (SynapticNetworkState.CombatGroup group : state.groups.values()) {
                if ((selected == null || group.id < selected.id) && hasVacancy(network, group, unit.type)) selected = group;
            }
        }
        if (selected != null) {
            reserveMember(selected, binding);
            activateGroupIfReady(network, selected, AdvancedGroupPresets.get(selected.presetId));
        }
    }

    private static boolean hasVacancy(SynapticNetworkState.Network network, SynapticNetworkState.CombatGroup group, UnitType type) {
        if (group == null || group.networkId != network.id || group.status != SynapticNetworkState.GROUP_WAITING) return false;
        AdvancedGroupPresets.Preset preset = AdvancedGroupPresets.get(group.presetId);
        return preset != null && preset.allows(type) && memberCount(group, type) < preset.count(type);
    }

    private static void reserveMember(SynapticNetworkState.CombatGroup group, SynapticNetworkState.UnitBinding binding) {
        binding.groupId = group.id;
        group.memberIds.add(binding.unitId);
    }

    private static ObjectMap<UnitType, Seq<SynapticNetworkState.UnitBinding>> idleMembers(SynapticNetworkState.Network network) {
        ObjectMap<UnitType, Seq<SynapticNetworkState.UnitBinding>> idle = new ObjectMap<>();
        for (SynapticNetworkState.UnitBinding binding : state.bindings.values()) {
            if (binding.networkId != network.id || binding.groupId != 0 || binding.factoryExit) continue;
            Unit unit = Groups.unit.getByID(binding.unitId);
            if (unit == null || !unit.isValid() || unit.team != network.team || !isCombatUnit(unit) || externallyControlled(unit)) continue;
            idle.get(unit.type, Seq::new).add(binding);
        }
        return idle;
    }

    private static void fillWaitingGroup(SynapticNetworkState.Network network, SynapticNetworkState.CombatGroup group,
                                         ObjectMap<UnitType, Seq<SynapticNetworkState.UnitBinding>> idle) {
        AdvancedGroupPresets.Preset preset = AdvancedGroupPresets.get(group.presetId);
        if (preset == null) return;
        for (AdvancedGroupPresets.Member member : preset.members) {
            Seq<SynapticNetworkState.UnitBinding> members = idle.get(member.type);
            if (members == null) continue;
            int missing = member.minCount - memberCount(group, member.type);
            while (missing > 0 && members.any()) {
                reserveMember(group, members.pop());
                missing--;
            }
        }
        activateGroupIfReady(network, group, preset);
    }

    private static int memberCount(SynapticNetworkState.CombatGroup group, UnitType type) {
        int count = 0;
        for (int id : intArray(group.memberIds)) {
            SynapticNetworkState.UnitBinding binding = state.bindings.get(id);
            if (binding != null && type.name.equals(binding.typeName)) count++;
        }
        return count;
    }

    private static void activateGroupIfReady(SynapticNetworkState.Network network, SynapticNetworkState.CombatGroup group,
                                             AdvancedGroupPresets.Preset preset) {
        if (group.status != SynapticNetworkState.GROUP_WAITING) return;
        for (AdvancedGroupPresets.Member member : preset.members) {
            if (memberCount(group, member.type) < member.minCount) return;
        }
        group.status = SynapticNetworkState.GROUP_READY;
        cancelGroupRequests(group);
        SynapticNetworkState.NodeLoss loss = network.nodeLosses.get(group.lossTargetNodeId);
        if (loss != null) {
            group.anchorX = loss.x;
            group.anchorY = loss.y;
            group.targetTile = -1;
            group.status = SynapticNetworkState.GROUP_ACTIVE;
            group.remainingTicks = ATTACK_TICKS;
            return;
        }
        Vec2 anchor = choosePressureAnchor(network);
        group.anchorX = anchor.x;
        group.anchorY = anchor.y;
        group.remainingTicks = 60f * Time.toSeconds;
        group.targetTile = -1;
        if (!group.patrolSlot) {
            Building core = nearestEnemyCore(network.team, group.anchorX, group.anchorY);
            if (core != null) group.targetTile = core.tile.array();
        }
        if (groupAssembled(group)) {
            group.status = SynapticNetworkState.GROUP_ACTIVE;
            group.remainingTicks = ATTACK_TICKS;
        }
    }

    private static void scheduleGroupProduction(SynapticNetworkState.Network network, Seq<SynapticNetworkState.CombatGroup> groups) {
        int patrolSlots = network.nodeIds.size;
        boolean attackSlot = true;
        Seq<SynapticNetworkState.CombatGroup> waiting = new Seq<>();
        for (SynapticNetworkState.CombatGroup group : groups) {
            if (group.status == SynapticNetworkState.GROUP_CANCELLED) continue;
            if (group.patrolSlot) patrolSlots--;
            else if (group.status != SynapticNetworkState.GROUP_RETURNING) attackSlot = false;
            if (group.status == SynapticNetworkState.GROUP_WAITING) waiting.add(group);
        }
        SynapticClusterEntity core = coreNode(network.id);
        attackSlot = attackSlot && core != null && nearestEnemyCore(network.team, core.x, core.y) != null;
        if (waiting.isEmpty() && patrolSlots <= 0 && !attackSlot && network.nodeLosses.isEmpty()) return;

        int factories = networkFactoryCount(network.id);
        int queueWidth = Math.max(1, factories);
        int waitingCount = 0;
        ObjectMap<UnitType, Seq<SynapticNetworkState.UnitBinding>> idle = idleMembers(network);
        waiting.sort(Comparator.comparingInt(group -> group.id));
        for (SynapticNetworkState.CombatGroup group : waiting) {
            fillWaitingGroup(network, group, idle);
            if (group.status != SynapticNetworkState.GROUP_WAITING) continue;
            updateGroupRequests(group, factories > 0);
            waitingCount++;
        }

        ensureLossGroups(network, idle, factories);

        // Replenish demand for free factories while each waiting group still occupies its mission slot.
        for (int added = 0; added < queueWidth && waitingCount < queueWidth && (patrolSlots > 0 || attackSlot); added++) {
            if (countProductionJobs(network) >= queueWidth) break;
            SynapticNetworkState.CombatGroup group = createGroup(network, idle, patrolSlots > 0, attackSlot);
            if (group == null) break;
            if (group.patrolSlot) patrolSlots--;
            else attackSlot = false;
            fillWaitingGroup(network, group, idle);
            if (group.status == SynapticNetworkState.GROUP_WAITING) {
                updateGroupRequests(group, factories > 0);
                waitingCount++;
            }
        }
    }

    private static void ensureLossGroups(SynapticNetworkState.Network network,
                                         ObjectMap<UnitType, Seq<SynapticNetworkState.UnitBinding>> idle,
                                         int factories) {
        if (network.nodeLosses.isEmpty()) return;
        SynapticNetworkState.NodeLoss target = strongestLossFront(network);
        if (target == null) return;

        int desired = Math.max(1, network.nodeLosses.size * LOSS_GROUPS_PER_NODE);
        int existing = 0;
        for (SynapticNetworkState.CombatGroup group : state.groups.values()) {
            if (group.networkId == network.id && group.lossTargetNodeId >= 0
                    && group.status != SynapticNetworkState.GROUP_CANCELLED) existing++;
        }
        int productionWidth = Math.max(1, factories);
        int guard = desired - existing;
        while (guard-- > 0 && countProductionJobs(network) < productionWidth) {
            SynapticNetworkState.CombatGroup group = createGroup(network, idle, false, true);
            if (group == null) break;
            group.lossTargetNodeId = target.id;
            group.patrolSlot = false;
            group.anchorX = target.x;
            group.anchorY = target.y;
            group.targetTile = -1;
            fillWaitingGroup(network, group, idle);
            if (group.status == SynapticNetworkState.GROUP_WAITING) updateGroupRequests(group, factories > 0);
        }
    }

    private static int countProductionJobs(SynapticNetworkState.Network network) {
        int jobs = 0;
        for (SynapticNetworkState.ProductionRequest request : state.requests.values()) {
            if (request.networkId != network.id) continue;
            Unit assigned = Groups.unit.getByID(request.factoryId);
            if (assigned instanceof ProbeEntity factory && hasStarted(factory, request)) {
                jobs++;
            } else {
                UnitType type = request.type();
                if (canStart(request, type) && Units.canCreate(network.team, type)) jobs++;
            }
        }
        return jobs;
    }

    private static SynapticNetworkState.CombatGroup createGroup(SynapticNetworkState.Network network,
            ObjectMap<UnitType, Seq<SynapticNetworkState.UnitBinding>> idle, boolean canPatrol, boolean canAttack) {
        int level = Math.max(1, ThreatLevel.getTeamThreat(network.team));
        ArrayList<GroupChoice> available = new ArrayList<>();
        boolean hasCompleteGroup = false;
        for (AdvancedGroupPresets.Preset preset : AdvancedGroupPresets.all()) {
            if (preset.minThreat > level) continue;
            boolean complete = !preset.members.contains(member -> {
                Seq<SynapticNetworkState.UnitBinding> members = idle.get(member.type);
                return members == null || members.size < member.minCount;
            });
            if (canPatrol && preset.patrolWeight > 0f) available.add(new GroupChoice(preset, true, complete, preset.patrolWeight));
            if (canAttack && preset.attackWeight > 0f) available.add(new GroupChoice(preset, false, complete, preset.attackWeight));
            hasCompleteGroup |= complete && (canPatrol && preset.patrolWeight > 0f || canAttack && preset.attackWeight > 0f);
        }
        if (available.isEmpty()) return null;

        float totalWeight = 0f;
        for (GroupChoice choice : available) if (!hasCompleteGroup || choice.complete) totalWeight += choice.weight;
        float roll = Mathf.random(totalWeight);
        GroupChoice selected = null;
        for (GroupChoice choice : available) {
            if (hasCompleteGroup && !choice.complete) continue;
            selected = choice;
            if ((roll -= choice.weight) <= 0f) break;
        }
        int id = nextId(state.nextGroupId);
        state.nextGroupId = nextId(id);
        SynapticNetworkState.CombatGroup group = new SynapticNetworkState.CombatGroup(id, network.id, selected.preset.id, selected.preset.mode.id);
        group.createdTick = Time.time;
        group.remainingTicks = GROUP_WAIT_TICKS;
        group.patrolSlot = selected.patrol;
        state.groups.put(group.id, group);
        return group;
    }

    private record GroupChoice(AdvancedGroupPresets.Preset preset, boolean patrol, boolean complete, float weight) {
    }

    private static void updateGroupRequests(SynapticNetworkState.CombatGroup group, boolean hasFactories) {
        AdvancedGroupPresets.Preset preset = AdvancedGroupPresets.get(group.presetId);
        if (preset == null) return;
        for (AdvancedGroupPresets.Member member : preset.members) {
            int missing = Math.max(0, member.minCount - memberCount(group, member.type));
            String reason = !hasRecipe(member.type) ? "NO_RECIPE" : hasFactories ? "QUEUED" : "NO_FACTORY";
            updateMemberRequests(group, preset, member.type, missing, reason);
        }
        ProbeColonyManager.invalidateRoles();
    }

    private static boolean hasRecipe(UnitType type) {
        UnitProductionRecipe recipe = UnitProductionRecipe.get(type);
        return recipe.contribution > 0f && recipe.buildTime > 0f;
    }

    private static void updateMemberRequests(SynapticNetworkState.CombatGroup group, AdvancedGroupPresets.Preset preset,
                                             UnitType type, int missing, String reason) {
        Seq<SynapticNetworkState.ProductionRequest> queued = new Seq<>();
        for (SynapticNetworkState.ProductionRequest request : state.requests.values()) {
            if (request.groupId != group.id || !request.typeName.equals(type.name)) continue;
            missing -= request.inFlight;
            Unit assigned = Groups.unit.getByID(request.factoryId);
            if (assigned instanceof ProbeEntity factory && hasStarted(factory, request)) {
                missing--;
                if (!request.cancelled) request.remaining = 1;
            } else if (!request.cancelled && (request.remaining > 0 || request.factoryId >= 0 || request.inFlight == 0)) {
                queued.add(request);
            }
        }

        // Keep existing assignments and split older multi-unit requests into one cycle per request.
        queued.sort(Comparator.comparingInt((SynapticNetworkState.ProductionRequest request) -> request.factoryId < 0 ? 1 : 0)
                .thenComparingInt(request -> request.id));
        for (SynapticNetworkState.ProductionRequest request : queued) {
            if (missing > 0) {
                missing--;
                request.remaining = 1;
                request.remainingTicks = group.remainingTicks;
                if (request.factoryId < 0) request.reason = reason;
            } else {
                stopUnstartedRequest(request);
                request.factoryId = -1;
                request.remaining = 0;
                if (request.inFlight == 0) state.requests.remove(request.id);
            }
        }
        for (; missing > 0; missing--) {
            int id = nextId(state.nextRequestId);
            state.nextRequestId = nextId(id);
            SynapticNetworkState.ProductionRequest request =
                    new SynapticNetworkState.ProductionRequest(id, group.networkId, group.id, preset.id, type.name, 1);
            request.reason = reason;
            request.priority = 1;
            request.remainingTicks = group.remainingTicks;
            state.requests.put(id, request);
        }
    }

    private static int networkFactoryCount(int networkId) {
        int count = 0;
        for (SynapticNetworkState.UnitBinding binding : state.bindings.values()) {
            if (binding.networkId != networkId || binding.source != SynapticNetworkState.UnitBinding.PROBE) continue;
            Unit unit = Groups.unit.getByID(binding.unitId);
            if (unit instanceof ProbeEntity probe && probe.isValid() && probe.factory) count++;
        }
        return count;
    }

    private static Vec2 choosePressureAnchor(SynapticNetworkState.Network network) {
        SynapticClusterEntity selected = null;
        float best = Float.NEGATIVE_INFINITY;
        for (int id : intArray(network.nodeIds)) {
            Unit unit = Groups.unit.getByID(id);
            if (!(unit instanceof SynapticClusterEntity node) || !node.isValid()) continue;
            float pressure = SynapticNetworkDefense.pressure(node);
            float weight = 1f + Mathf.clamp(pressure * 2f, 0f, 4f);
            float score = Mathf.random(1f) * weight;
            if (score > best) {
                selected = node;
                best = score;
            }
        }
        Unit core = Groups.unit.getByID(network.coreUnitId);
        if (selected == null && core instanceof SynapticClusterEntity node) selected = node;
        return selected == null ? new Vec2() : new Vec2(selected.x, selected.y);
    }

    private static Building nearestEnemyCore(Team team, float x, float y) {
        Building selected = null;
        float best = Float.MAX_VALUE;
        for (Team other : Team.all) {
            if (other == team || other == Team.derelict || !other.active() || other.core() == null) continue;
            Building core = other.core();
            float distance = Mathf.dst2(x, y, core.x, core.y);
            if (distance < best) {
                selected = core;
                best = distance;
            }
        }
        return selected;
    }

    private static boolean validEnemyCore(Team team, int tilePosition) {
        Tile tile = ProbeColonyManager.targetTile(tilePosition);
        return tile != null && tile.build != null && tile.build.isValid() && tile.build.team != team
                && tile.build.block instanceof CoreBlock;
    }

    private static boolean groupReturned(SynapticNetworkState.CombatGroup group) {
        for (int id : intArray(group.memberIds)) {
            Unit unit = Groups.unit.getByID(id);
            if (unit != null && unit.isValid() && unit.dst(group.anchorX, group.anchorY) > 80f) return false;
        }
        return true;
    }

    private static boolean groupAssembled(SynapticNetworkState.CombatGroup group) {
        SynapticClusterEntity defense = defenseNode(group);
        float anchorX = defense == null ? group.anchorX : defense.x;
        float anchorY = defense == null ? group.anchorY : defense.y;
        for (int id : intArray(group.memberIds)) {
            Unit unit = Groups.unit.getByID(id);
            if (unit == null || !unit.isValid()) return false;
            if (unit.within(anchorX, anchorY, DEFENSE_RALLY_RADIUS)) continue;
            // Members that reached the rally point can already be pursuing targets elsewhere.
            SynapticNetworkState.UnitBinding binding = state.bindings.get(id);
            if (defense == null || binding == null || binding.defenseAttackNodeId != defense.id()) return false;
        }
        return !group.memberIds.isEmpty();
    }

    private static void auditBindings() {
        ArrayList<Integer> stale = new ArrayList<>();
        for (SynapticNetworkState.UnitBinding binding : state.bindings.values()) {
            Unit unit = Groups.unit.getByID(binding.unitId);
            if (unit == null || !unit.isValid() || unit.team == null || unit.team.id != binding.teamId) {
                stale.add(binding.unitId);
            } else if (externallyControlled(unit)) {
                releaseGroupLock(binding);
            }
        }
        for (int id : stale) {
            SynapticNetworkState.UnitBinding binding = state.bindings.get(id);
            Unit unit = Groups.unit.getByID(id);
            releaseBinding(unit, binding);
        }
        auditProductionRequests();
    }

    private static void auditProductionRequests() {
        ArrayList<Integer> invalid = new ArrayList<>();
        for (SynapticNetworkState.ProductionRequest request : state.requests.values()) {
            if (state.networks.get(request.networkId) == null || AdvancedGroupPresets.get(request.presetId) == null
                    || request.type() == null) {
                invalid.add(request.id);
                continue;
            }
            if (request.factoryId >= 0) {
                Unit unit = Groups.unit.getByID(request.factoryId);
                if (!(unit instanceof ProbeEntity factory) || !factory.isValid() || !factory.factory
                        || networkId(factory) != request.networkId) {
                    request.factoryId = -1;
                    request.reason = "NO_FACTORY";
                }
            }
            if (request.cancelled && request.factoryId < 0 && request.inFlight == 0) invalid.add(request.id);
        }
        for (int id : invalid) state.requests.remove(id);
    }

    private static void auditNetworks() {
        ArrayList<Integer> networkIds = new ArrayList<>();
        for (SynapticNetworkState.Network network : state.networks.values()) networkIds.add(network.id);
        for (int id : networkIds) {
            SynapticNetworkState.Network network = state.networks.get(id);
            if (network == null) continue;
            Unit coreUnit = Groups.unit.getByID(network.coreUnitId);
            if (!(coreUnit instanceof SynapticClusterEntity core) || !core.isValid()
                    || core.networkId != network.id || core.team != network.team) {
                collapseNetwork(network);
                if (coreUnit instanceof SynapticClusterEntity displaced && displaced.networkId == network.id
                        && displaced.isValid()) displaced.remove();
                continue;
            }

            for (int nodeId : intArray(network.nodeIds)) {
                if (nodeId == network.coreUnitId) continue;
                Unit unit = Groups.unit.getByID(nodeId);
                if (unit instanceof SynapticClusterEntity node && node.isValid()
                        && node.networkId == network.id && node.team == network.team) continue;
                network.nodeIds.remove(nodeId);
                network.coverage = null;
                network.defenseRequests.remove(nodeId);
                if (unit instanceof SynapticClusterEntity node) {
                    long key = SynapticNodeIndex.key(node.gridQ, node.gridR);
                    if (network.grid.get(key, -1) == nodeId) network.grid.remove(key);
                    if (node.networkId == network.id) {
                        node.remove();
                    }
                }
            }
        }
    }

    private static void releaseGroupLock(SynapticNetworkState.UnitBinding binding) {
        binding.defenseAttackNodeId = -1;
        if (binding.groupId <= 0) return;
        SynapticNetworkState.CombatGroup group = state.groups.get(binding.groupId);
        if (group != null) group.memberIds.remove(binding.unitId);
        binding.groupId = 0;
    }

    private static void releaseBinding(Unit unit, SynapticNetworkState.UnitBinding binding) {
        if (binding == null) return;
        if (binding.factoryExit) releaseInFlight(binding);
        releaseGroupLock(binding);
        state.bindings.remove(binding.unitId);
        if (binding.source == SynapticNetworkState.UnitBinding.RECRUITED && unit != null && unit.isValid()
                && unit.controller() instanceof AdvancedAI) {
            unit.resetController();
        }
        if (binding.source == SynapticNetworkState.UnitBinding.PROBE) {
            if (unit instanceof ProbeEntity probe) {
                stopProduction(probe);
            }
            ProbeColonyManager.invalidateRoles();
        }
    }

    private static void releaseInFlight(SynapticNetworkState.UnitBinding binding) {
        SynapticNetworkState.ProductionRequest request = state.requests.get(binding.requestId);
        if (request == null || !request.producedUnitIds.remove((Integer) binding.unitId)) return;
        request.inFlight = Math.max(0, request.inFlight - 1);
    }

    private static void stopUnstartedRequest(SynapticNetworkState.ProductionRequest request) {
        Unit assigned = Groups.unit.getByID(request.factoryId);
        if (assigned instanceof ProbeEntity factory && matchesUnstarted(factory, request)) {
            stopProduction(factory);
        }
    }

    private static boolean matchesUnstarted(ProbeEntity factory, SynapticNetworkState.ProductionRequest request) {
        return factory.isValid() && factory.selectedProduction != null
                && factory.selectedProduction.name.equals(request.typeName)
                && factory.productionProgress <= 0f;
    }

    private static void stopProduction(ProbeEntity factory) {
        factory.selectedProduction = null;
        factory.productionProgress = 0f;
        factory.productionRequirement = 0f;
    }

    private static int[] intArray(IntSet values) {
        int[] result = new int[values.size];
        int[] index = {0};
        values.each(value -> result[index[0]++] = value);
        return result;
    }

}
