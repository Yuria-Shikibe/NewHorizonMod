package newhorizon.expand.units.advanced;

import arc.struct.IntMap;
import arc.struct.IntSet;
import arc.struct.LongMap;
import arc.struct.Seq;
import mindustry.game.Team;
import mindustry.type.UnitType;

public final class SynapticNetworkState {
    public static final byte ACTIVE = 0;
    public static final byte COLLAPSING = 1;
    public static final byte GROUP_WAITING = 0;
    public static final byte GROUP_READY = 1;
    public static final byte GROUP_ACTIVE = 2;
    public static final byte GROUP_RETURNING = 3;
    public static final byte GROUP_CANCELLED = 4;

    public final IntMap<Network> networks = new IntMap<>();
    public final IntMap<UnitBinding> bindings = new IntMap<>();
    public final IntMap<CombatGroup> groups = new IntMap<>();
    public final IntMap<ProductionRequest> requests = new IntMap<>();
    public int nextNetworkId = 1;
    public int nextGroupId = 1;
    public int nextRequestId = 1;
    public float damageResetRemaining = 5f * 60f * 60f;
    boolean restoreLegacyDefense;
    public boolean restoring;
    public boolean worldChanging;

    public void clear() {
        networks.clear();
        bindings.clear();
        groups.clear();
        requests.clear();
        nextNetworkId = 1;
        nextGroupId = 1;
        nextRequestId = 1;
        damageResetRemaining = 5f * 60f * 60f;
        restoreLegacyDefense = false;
    }

    public static final class Network {
        public final int id;
        public Team team;
        public int coreUnitId;
        public byte status = ACTIVE;
        public final IntSet nodeIds = new IntSet();
        public final LongMap<Integer> grid = new LongMap<>();
        final IntMap<DefenseRequest> defenseRequests = new IntMap<>();
        final IntMap<NodeLoss> nodeLosses = new IntMap<>();
        SynapticNetworkExpansion.Coverage coverage;
        public float lastDamagePressure;
        public float growthElapsed;
        public int recoveryTargetNodeCount;

        public Network(int id, Team team, int coreUnitId) {
            this.id = id;
            this.team = team;
            this.coreUnitId = coreUnitId;
        }
    }

    static final class DefenseRequest {
        float remainingTicks;
        float sustainedTicks;
        float peakPressure;
    }

    public static final class NodeLoss {
        public final int id;
        public final int frontId;
        public final int gridQ;
        public final int gridR;
        public final float x;
        public final float y;

        NodeLoss(int id, int frontId, int gridQ, int gridR, float x, float y) {
            this.id = id;
            this.frontId = frontId;
            this.gridQ = gridQ;
            this.gridR = gridR;
            this.x = x;
            this.y = y;
        }
    }

    public static final class UnitBinding {
        public static final byte PRODUCED = 0;
        public static final byte RECRUITED = 1;
        public static final byte PROBE = 2;
        public static final byte SUPPORT = 3;

        public final int unitId;
        public int networkId;
        public int teamId;
        public String typeName;
        public byte source;
        public int groupId;
        public int factoryId = -1;
        public int requestId;
        public boolean factoryExit;
        public boolean retreating;
        public int defenseAttackNodeId = -1;

        public UnitBinding(int unitId, int networkId, int teamId, String typeName, byte source) {
            this.unitId = unitId;
            this.networkId = networkId;
            this.teamId = teamId;
            this.typeName = typeName;
            this.source = source;
        }
    }

    public static final class CombatGroup {
        public final int id;
        public int networkId;
        public String presetId;
        public int aiMode;
        public byte status = GROUP_WAITING;
        public final IntSet memberIds = new IntSet();
        public int targetTile = -1;
        public float anchorX;
        public float anchorY;
        public float remainingTicks;
        public float createdTick;
        public boolean patrolSlot;
        public boolean retreating;
        public float nextTargetRetry;
        public int defenseNodeId = -1;
        public int lossTargetNodeId = -1;

        public CombatGroup(int id, int networkId, String presetId, int aiMode) {
            this.id = id;
            this.networkId = networkId;
            this.presetId = presetId;
            this.aiMode = aiMode;
        }

        boolean canDefend() {
            return lossTargetNodeId < 0 && patrolSlot && !memberIds.isEmpty()
                    && (status == GROUP_READY || status == GROUP_ACTIVE);
        }
    }

    public static final class ProductionRequest {
        public final int id;
        public int networkId;
        public int groupId;
        public String presetId;
        public String typeName;
        public int remaining;
        public int factoryId = -1;
        public int inFlight;
        public float remainingTicks;
        public int priority;
        public String reason = "NO_FACTORY";
        public boolean cancelled;
        public final Seq<Integer> producedUnitIds = new Seq<>();

        public ProductionRequest(int id, int networkId, int groupId, String presetId, String typeName, int remaining) {
            this.id = id;
            this.networkId = networkId;
            this.groupId = groupId;
            this.presetId = presetId;
            this.typeName = typeName;
            this.remaining = remaining;
        }

        public UnitType type() {
            return typeName == null || mindustry.Vars.content == null ? null : mindustry.Vars.content.unit(typeName);
        }
    }
}
