package newhorizon;

import arc.Events;
import mindustry.Vars;
import mindustry.game.EventType;
import mindustry.net.Net;
import newhorizon.expand.block.distribution.delivery.CargoDeliveryBuild;
import newhorizon.expand.block.distribution.delivery.CargoDeliveryGraph;
import newhorizon.expand.net.packet.*;

public class NHRegister {
    static {
        Net.registerPacket(LongInfoMessageCallPacket::new);
        Net.registerPacket(ActiveAbilityTriggerPacket::new);
        Net.registerPacket(RaidScalePacket::new);
        Net.registerPacket(RaidScaleRequestPacket::new);
        Net.registerPacket(RaidAlertPacket::new);
        Net.registerPacket(RaidBulletPacket::new);
        Net.registerPacket(RaidSyncRequestPacket::new);
        Net.registerPacket(RaidClearPacket::new);
        Net.registerPacket(InterventionScalePacket::new);
        Net.registerPacket(InterventionScaleRequestPacket::new);
        Net.registerPacket(InterventionAlertPacket::new);
        Net.registerPacket(InterventionSyncRequestPacket::new);
        Net.registerPacket(InterventionClearPacket::new);
        Net.registerPacket(WeatherEventAlertPacket::new);
        Net.registerPacket(WeatherEventSyncPacket::new);
        Net.registerPacket(WeatherEventSyncRequestPacket::new);
        Net.registerPacket(ProbeProductionRequestPacket::new);
    }

    public static void load() {
        Events.on(EventType.ResetEvent.class, e -> NHGroups.clear());
        Events.on(EventType.WorldLoadBeginEvent.class, e -> NHGroups.worldReset());
        Events.on(EventType.BlockBuildEndEvent.class, e -> {
            if (e.tile != null && e.tile.build != null && CargoDeliveryGraph.isParticipant(e.tile.build)) {
                CargoDeliveryGraph.markDirty();
            }
        });
        Events.on(EventType.BlockDestroyEvent.class, e -> {
            if (e.tile != null && e.tile.build != null && CargoDeliveryGraph.isParticipant(e.tile.build)) {
                CargoDeliveryGraph.unregister(e.tile.build);
            }
        });
        Events.on(EventType.BuildTeamChangeEvent.class, e -> {
            if (e.build instanceof CargoDeliveryBuild cargo) {
                cargo.unlinkAll();
                CargoDeliveryGraph.unregister(cargo);
                CargoDeliveryGraph.register(cargo);
            } else if (e.build != null && CargoDeliveryGraph.isParticipant(e.build)) {
                CargoDeliveryGraph.markDirty();
            }
        });

        Events.run(EventType.Trigger.draw, () -> {
            NHVars.renderer.draw();
            NHGroups.draw();
            if (!Vars.headless) NHVars.vortexRenderer.draw();
        });

        Events.on(EventType.WorldLoadEvent.class, e -> {
            NHGroups.worldInit();
            if (!Vars.headless) {
                NHVars.renderer.statusRenderer.clear();
                NHGroups.worldReset();
                newhorizon.expand.entities.VortexEvent.clear();
            }
        });
    }
}
