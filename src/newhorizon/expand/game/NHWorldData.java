package newhorizon.expand.game;

import mindustry.io.SaveVersion;
import newhorizon.expand.units.advanced.SynapticNetworkSaveData;
import newhorizon.expand.units.advanced.SynapticNetworkState;

public class NHWorldData {
    public static short CURRENT_VER = 5;

    public EventSaveData eventSaveData = new EventSaveData();
    public WorldData worldData = new WorldData(eventSaveData);
    public TeamPayloadData teamPayloadData = new TeamPayloadData();
    public SynapticNetworkState synapticNetworkState = new SynapticNetworkState();
    public SynapticNetworkSaveData synapticNetworkSaveData = new SynapticNetworkSaveData(synapticNetworkState);

    public NHWorldData() {
        SaveVersion.addCustomChunk("nh-world-data", worldData);
        SaveVersion.addCustomChunk("nh-team-payload-data", teamPayloadData);
        SaveVersion.addCustomChunk("nh-synaptic-network-data", synapticNetworkSaveData);
    }
}
