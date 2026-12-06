package newhorizon.expand.units.unitEntity;

import arc.util.Log;
import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.math.geom.Vec2;
import mindustry.Vars;
import mindustry.gen.Groups;
import mindustry.gen.Unit;
import mindustry.gen.UnitEntity;
import newhorizon.expand.entities.EntityRegister;
import newhorizon.expand.units.advanced.AncientAdvancedAttackFramework;
import newhorizon.expand.units.advanced.SynapticNetworkRenderer;

public class SynapticClusterEntity extends UnitEntity {
    private static final short DATA_VERSION = 2;

    public int networkId;
    public int coreUnitId = -1;
    public int gridQ;
    public int gridR;
    public float recentDamage;
    public int bridgeSourceId = -1;

    @Override
    public int classId() {
        return EntityRegister.getID(SynapticClusterEntity.class);
    }

    public boolean isCore() {
        return id() == coreUnitId;
    }

    public SynapticClusterEntity bridgeSource() {
        if (bridgeSourceId < 0 || bridgeSourceId == id() || networkId <= 0 || isCore()) return null;
        Unit unit = Groups.unit.getByID(bridgeSourceId);
        return unit instanceof SynapticClusterEntity source && source.isValid() && source.team == team
                && source.networkId == networkId && source.coreUnitId == coreUnitId ? source : null;
    }

    @Override
    public float mass() {
        return Float.MAX_VALUE;
    }

    @Override
    public void move(float x, float y) {
        vel.setZero();
    }

    @Override
    public void moveAt(Vec2 movement) {
        vel.setZero();
    }

    @Override
    public void moveAt(Vec2 movement, float acceleration) {
        vel.setZero();
    }

    @Override
    public void approach(Vec2 movement) {
        vel.setZero();
    }

    @Override
    public void impulse(Vec2 amount) {
        vel.setZero();
    }

    @Override
    public void add() {
        if (isAdded()) return;
        vel.setZero();
        super.add();
        AncientAdvancedAttackFramework.onNodeAdded(this);
    }

    @Override
    public float clipSize() {
        float reach = 2f * AncientAdvancedAttackFramework.NODE_SPACING_TILES * Vars.tilesize;
        SynapticClusterEntity source = bridgeSource();
        if (source != null) reach = Math.max(reach, dst(source));
        return Math.max(super.clipSize(), 2f * (reach + hitSize));
    }

    @Override
    public void remove() {
        if (isAdded()) {
            AncientAdvancedAttackFramework.onNodeRemoved(this);
            SynapticNetworkRenderer.remove(this);
        }
        super.remove();
    }

    @Override
    public void killed() {
        if (isAdded()) AncientAdvancedAttackFramework.onNodeDestroyed(this);
        super.killed();
    }

    @Override
    public void rawDamage(float amount) {
        float before = Math.max(0f, health);
        super.rawDamage(amount);
        if (!Vars.net.client()) {
            float loss = Math.max(0f, before - Math.max(0f, health));
            if (loss > 0f) {
                recentDamage += loss;
                AncientAdvancedAttackFramework.onNodeDamaged(this, loss);
            }
        }
    }

    @Override
    public void read(Reads read) {
        super.read(read);
        readNodeState(read);
    }

    @Override
    public void write(Writes write) {
        super.write(write);
        writeNodeState(write);
    }

    @Override
    public void readSync(Reads read) {
        SynapticNetworkRenderer.remove(this);
        super.readSync(read);
        readNodeState(read);
        SynapticNetworkRenderer.index(this);
    }

    @Override
    public void writeSync(Writes write) {
        super.writeSync(write);
        writeNodeState(write);
    }

    private void readNodeState(Reads read) {
        short version = read.s();
        int savedNetworkId = read.i();
        int savedCoreUnitId = read.i();
        int savedGridQ = read.i();
        int savedGridR = read.i();
        float savedDamage = read.f();
        int savedBridgeSourceId = version == 2 ? read.i() : -1;
        if (version < 1 || version > DATA_VERSION) {
            networkId = 0;
            coreUnitId = -1;
            gridQ = gridR = 0;
            recentDamage = 0f;
            bridgeSourceId = -1;
            Log.warn("[New Horizon] Unsupported synaptic cluster entity data version: @", version);
            return;
        }
        networkId = savedNetworkId;
        coreUnitId = savedCoreUnitId;
        gridQ = savedGridQ;
        gridR = savedGridR;
        recentDamage = Float.isFinite(savedDamage) ? Math.max(0f, savedDamage) : 0f;
        bridgeSourceId = savedBridgeSourceId;
    }

    private void writeNodeState(Writes write) {
        write.s(DATA_VERSION);
        write.i(networkId);
        write.i(coreUnitId);
        write.i(gridQ);
        write.i(gridR);
        write.f(recentDamage);
        write.i(bridgeSourceId);
    }
}
