package newhorizon.expand.units.advanced;

import arc.struct.IntMap;
import arc.util.Log;
import mindustry.game.Team;
import mindustry.io.SaveFileReader;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.ArrayList;

public final class SynapticNetworkSaveData implements SaveFileReader.CustomChunk {
    private static final short VERSION = 5;
    private static final int MAX_RECORDS = 100000;
    private static final int MAX_CHUNK_BYTES = 64 * 1024 * 1024;
    private final SynapticNetworkState state;

    public SynapticNetworkSaveData(SynapticNetworkState state) {
        this.state = state;
    }

    @Override
    public boolean writeNet() {
        return false;
    }

    @Override
    public void write(DataOutput out) throws IOException {
        out.writeShort(VERSION);
        out.writeInt(state.nextNetworkId);
        out.writeInt(state.nextGroupId);
        out.writeInt(state.nextRequestId);
        out.writeFloat(state.damageResetRemaining);
        out.writeInt(state.networks.size);
        for (IntMap.Entry<SynapticNetworkState.Network> entry : state.networks) {
            SynapticNetworkState.Network network = entry.value;
            out.writeInt(network.id);
            out.writeByte(network.team == null ? -1 : network.team.id);
            out.writeInt(network.coreUnitId);
            out.writeByte(network.status);
            out.writeFloat(network.growthElapsed);
            out.writeInt(network.recoveryTargetNodeCount);
            out.writeInt(network.nodeLosses.size);
            for (IntMap.Entry<SynapticNetworkState.NodeLoss> loss : network.nodeLosses) {
                out.writeInt(loss.value.id);
                out.writeInt(loss.value.frontId);
                out.writeInt(loss.value.gridQ);
                out.writeInt(loss.value.gridR);
                out.writeFloat(loss.value.x);
                out.writeFloat(loss.value.y);
            }
        }
        out.writeInt(state.bindings.size);
        for (IntMap.Entry<SynapticNetworkState.UnitBinding> entry : state.bindings) {
            SynapticNetworkState.UnitBinding binding = entry.value;
            out.writeInt(binding.unitId);
            out.writeInt(binding.networkId);
            out.writeInt(binding.teamId);
            out.writeUTF(binding.typeName == null ? "" : binding.typeName);
            out.writeByte(binding.source);
            out.writeInt(binding.groupId);
            out.writeInt(binding.factoryId);
            out.writeInt(binding.requestId);
            out.writeBoolean(binding.factoryExit);
            out.writeBoolean(binding.retreating);
            out.writeInt(binding.defenseAttackNodeId);
        }
        out.writeInt(state.groups.size);
        for (IntMap.Entry<SynapticNetworkState.CombatGroup> entry : state.groups) writeGroup(out, entry.value);
        out.writeInt(state.requests.size);
        for (IntMap.Entry<SynapticNetworkState.ProductionRequest> entry : state.requests) writeRequest(out, entry.value);
        writeDefenseRequests(out);
    }

    @Override
    public void read(DataInput in) throws IOException {
        readData(in);
    }

    private boolean readData(DataInput in) throws IOException {
        state.clear();
        short version = in.readShort();
        if (version < 1 || version > VERSION) {
            state.restoring = true;
            Log.warn("[New Horizon] Disabled synaptic network restore for unsupported save version @.", version);
            return false;
        }
        state.nextNetworkId = positive(in.readInt(), 1);
        state.nextGroupId = positive(in.readInt(), 1);
        state.nextRequestId = positive(in.readInt(), 1);
        state.damageResetRemaining = finite(in.readFloat(), 5f * 60f * 60f);

        int networks = count(in.readInt(), "network");
        for (int i = 0; i < networks; i++) {
            int id = in.readInt();
            Team team = Team.get(in.readByte());
            int coreId = in.readInt();
            byte status = in.readByte();
            float growthElapsed = version >= 2 ? finite(in.readFloat(), 0f) : 0f;
            int recoveryTarget = 0;
            ArrayList<SynapticNetworkState.NodeLoss> savedLosses = new ArrayList<>();
            if (version >= 5) {
                recoveryTarget = Math.max(0, in.readInt());
                int losses = count(in.readInt(), "node loss");
                for (int lossIndex = 0; lossIndex < losses; lossIndex++) {
                    int lostNodeId = in.readInt();
                    int frontId = in.readInt();
                    int gridQ = in.readInt();
                    int gridR = in.readInt();
                    float x = in.readFloat();
                    float y = in.readFloat();
                    if (lostNodeId >= 0 && frontId >= 0 && frontId < 6 && Float.isFinite(x) && Float.isFinite(y)) {
                        savedLosses.add(new SynapticNetworkState.NodeLoss(lostNodeId, frontId, gridQ, gridR, x, y));
                    }
                }
            }
            if (id <= 0 || team == null || status != SynapticNetworkState.ACTIVE) continue;
            SynapticNetworkState.Network network = new SynapticNetworkState.Network(id, team, coreId);
            network.growthElapsed = growthElapsed;
            network.recoveryTargetNodeCount = recoveryTarget;
            for (SynapticNetworkState.NodeLoss loss : savedLosses) network.nodeLosses.put(loss.id, loss);
            state.networks.put(id, network);
        }

        int bindings = count(in.readInt(), "binding");
        for (int i = 0; i < bindings; i++) {
            int unitId = in.readInt();
            int networkId = in.readInt();
            int teamId = in.readInt();
            String typeName = in.readUTF();
            byte source = in.readByte();
            SynapticNetworkState.UnitBinding binding = new SynapticNetworkState.UnitBinding(unitId, networkId, teamId, typeName, source);
            binding.groupId = in.readInt();
            binding.factoryId = in.readInt();
            binding.requestId = in.readInt();
            binding.factoryExit = in.readBoolean();
            binding.retreating = in.readBoolean();
            if (version >= 3) binding.defenseAttackNodeId = in.readInt();
            if (unitId >= 0 && (networkId > 0 || source == SynapticNetworkState.UnitBinding.PRODUCED)) {
                state.bindings.put(unitId, binding);
            }
        }

        int groups = count(in.readInt(), "group");
        for (int i = 0; i < groups; i++) {
            SynapticNetworkState.CombatGroup group = readGroup(in, version);
            if (group != null) state.groups.put(group.id, group);
        }

        int requests = count(in.readInt(), "request");
        for (int i = 0; i < requests; i++) {
            SynapticNetworkState.ProductionRequest request = readRequest(in);
            if (request != null) state.requests.put(request.id, request);
        }
        if (version >= 4) readDefenseRequests(in);
        else state.restoreLegacyDefense = true;
        state.restoring = true;
        Log.info("[New Horizon] Loaded synaptic network state with @ network(s), @ binding(s), @ group(s), and @ production request(s).",
                networks, bindings, groups, requests);
        return true;
    }

    @Override
    public void read(DataInput in, int length) throws IOException {
        state.clear();
        state.restoring = true;
        if (length < 0) {
            Log.warn("[New Horizon] Ignored synaptic network chunk with invalid length @.", length);
            return;
        }
        if (length > MAX_CHUNK_BYTES) {
            skipFully(in, length);
            Log.warn("[New Horizon] Ignored oversized synaptic network chunk of @ bytes.", length);
            return;
        }

        byte[] bytes = new byte[length];
        in.readFully(bytes);
        try (DataInputStream chunk = new DataInputStream(new ByteArrayInputStream(bytes))) {
            if (readData(chunk) && chunk.available() != 0) {
                throw new IOException("Trailing bytes in synaptic network chunk: " + chunk.available());
            }
        } catch (IOException | RuntimeException error) {
            state.clear();
            state.restoring = true;
            Log.err("[New Horizon] Ignored invalid synaptic network save data.", error);
        }
    }

    private void skipFully(DataInput in, int length) throws IOException {
        int remaining = length;
        while (remaining > 0) {
            int skipped = in.skipBytes(remaining);
            if (skipped > 0) {
                remaining -= skipped;
            } else {
                in.readByte();
                remaining--;
            }
        }
    }

    private void writeDefenseRequests(DataOutput out) throws IOException {
        int total = 0;
        for (SynapticNetworkState.Network network : state.networks.values()) total += network.defenseRequests.size;
        out.writeInt(total);
        for (SynapticNetworkState.Network network : state.networks.values()) {
            for (IntMap.Entry<SynapticNetworkState.DefenseRequest> entry : network.defenseRequests) {
                out.writeInt(network.id);
                out.writeInt(entry.key);
                out.writeFloat(entry.value.remainingTicks);
                out.writeFloat(entry.value.sustainedTicks);
                out.writeFloat(entry.value.peakPressure);
            }
        }
    }

    private void readDefenseRequests(DataInput in) throws IOException {
        int total = count(in.readInt(), "defense request");
        for (int i = 0; i < total; i++) {
            SynapticNetworkState.Network network = state.networks.get(in.readInt());
            int nodeId = in.readInt();
            SynapticNetworkState.DefenseRequest request = new SynapticNetworkState.DefenseRequest();
            request.remainingTicks = finite(in.readFloat(), 0f);
            request.sustainedTicks = finite(in.readFloat(), 0f);
            request.peakPressure = finite(in.readFloat(), 0f);
            if (network != null && nodeId >= 0 && request.remainingTicks > 0f) {
                network.defenseRequests.put(nodeId, request);
            }
        }
    }

    private void writeGroup(DataOutput out, SynapticNetworkState.CombatGroup group) throws IOException {
        out.writeInt(group.id);
        out.writeInt(group.networkId);
        out.writeUTF(group.presetId == null ? "" : group.presetId);
        out.writeInt(group.aiMode);
        out.writeByte(group.status);
        out.writeInt(group.memberIds.size);
        for (int id : intArray(group.memberIds)) out.writeInt(id);
        out.writeInt(group.targetTile);
        out.writeFloat(group.anchorX);
        out.writeFloat(group.anchorY);
        out.writeFloat(group.remainingTicks);
        out.writeFloat(group.createdTick);
        out.writeBoolean(group.patrolSlot);
        out.writeBoolean(group.retreating);
        out.writeFloat(group.nextTargetRetry);
        out.writeInt(group.defenseNodeId);
        out.writeInt(group.lossTargetNodeId);
    }

    private SynapticNetworkState.CombatGroup readGroup(DataInput in, short version) throws IOException {
        int id = in.readInt();
        int networkId = in.readInt();
        String presetId = readPresetId(in);
        int aiMode = in.readInt();
        byte status = in.readByte();
        int memberCount = count(in.readInt(), "group member");
        int[] members = new int[memberCount];
        for (int i = 0; i < memberCount; i++) members[i] = in.readInt();
        SynapticNetworkState.CombatGroup group = new SynapticNetworkState.CombatGroup(id, networkId, presetId, aiMode);
        group.status = status;
        for (int member : members) if (member >= 0) group.memberIds.add(member);
        group.targetTile = in.readInt();
        group.anchorX = finite(in.readFloat(), 0f);
        group.anchorY = finite(in.readFloat(), 0f);
        group.remainingTicks = finite(in.readFloat(), 0f);
        group.createdTick = finite(in.readFloat(), 0f);
        group.patrolSlot = in.readBoolean();
        group.retreating = in.readBoolean();
        group.nextTargetRetry = finite(in.readFloat(), 0f);
        if (version >= 2) group.defenseNodeId = in.readInt();
        if (version >= 5) group.lossTargetNodeId = in.readInt();
        return id > 0 && networkId > 0 && status >= SynapticNetworkState.GROUP_WAITING
                && status <= SynapticNetworkState.GROUP_CANCELLED ? group : null;
    }

    private void writeRequest(DataOutput out, SynapticNetworkState.ProductionRequest request) throws IOException {
        out.writeInt(request.id);
        out.writeInt(request.networkId);
        out.writeInt(request.groupId);
        out.writeUTF(request.presetId == null ? "" : request.presetId);
        out.writeUTF(request.typeName == null ? "" : request.typeName);
        out.writeInt(request.remaining);
        out.writeInt(request.factoryId);
        out.writeInt(request.inFlight);
        out.writeFloat(request.remainingTicks);
        out.writeInt(request.priority);
        out.writeUTF(request.reason == null ? "" : request.reason);
        out.writeBoolean(request.cancelled);
        out.writeInt(request.producedUnitIds.size);
        for (int id : request.producedUnitIds) out.writeInt(id);
    }

    private SynapticNetworkState.ProductionRequest readRequest(DataInput in) throws IOException {
        int id = in.readInt();
        int networkId = in.readInt();
        int groupId = in.readInt();
        String presetId = readPresetId(in);
        String typeName = in.readUTF();
        int remaining = Math.max(0, in.readInt());
        SynapticNetworkState.ProductionRequest request = new SynapticNetworkState.ProductionRequest(id, networkId, groupId, presetId, typeName, remaining);
        request.factoryId = in.readInt();
        request.inFlight = Math.max(0, in.readInt());
        request.remainingTicks = finite(in.readFloat(), 0f);
        request.priority = in.readInt();
        request.reason = in.readUTF();
        request.cancelled = in.readBoolean();
        int produced = count(in.readInt(), "produced unit");
        for (int i = 0; i < produced; i++) request.producedUnitIds.add(in.readInt());
        return id > 0 && networkId > 0 ? request : null;
    }

    private static String readPresetId(DataInput in) throws IOException {
        String id = in.readUTF();
        return "histone-patrol".equals(id) ? "histone-1" : id;
    }

    private int count(int count, String kind) throws IOException {
        if (count < 0 || count > MAX_RECORDS) throw new IOException("Invalid synaptic " + kind + " count: " + count);
        return count;
    }

    private int[] intArray(arc.struct.IntSet values) {
        int[] result = new int[values.size];
        int[] index = {0};
        values.each(value -> result[index[0]++] = value);
        return result;
    }

    private int positive(int value, int fallback) {
        return value > 0 ? value : fallback;
    }

    private float finite(float value, float fallback) {
        return Float.isFinite(value) ? Math.max(0f, value) : fallback;
    }
}
