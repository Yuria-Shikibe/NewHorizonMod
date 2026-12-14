package newhorizon.content;

import arc.graphics.Color;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.ai.UnitCommand;
import mindustry.content.StatusEffects;
import mindustry.gen.EntityMapping;
import mindustry.type.StatusEffect;
import mindustry.type.UnitType;
import newhorizon.NewHorizon;
import newhorizon.content.units.*;
import newhorizon.content.weapons.AirWeapons;
import newhorizon.content.weapons.NHWeapons;
import newhorizon.expand.units.AdaptedTimedKillUnit;
import newhorizon.expand.units.probe.ProbeProductionCommandAI;

public class NHUnitTypes {
    public static final Color OColor = Color.valueOf("565666");

    public static final byte
            ANCIENT_GROUND = 10, ANCIENT_AIR = 11,
            OTHERS = Byte.MIN_VALUE,
            GROUND_LINE_1 = 0, AIR_LINE_1 = 1, AIR_LINE_2 = 2, ENERGY_LINE_1 = 3, NAVY_LINE_1 = 6;

    public static UnitCommand probeProductionCommand = new UnitCommand(
            "new-horizon-probe-production",
            "production",
            unit -> new ProbeProductionCommandAI()
    );
    public static Seq<StatusEffect> statuses;

    static {
        EntityMapping.nameMap.put(NewHorizon.name("air-raid-missile"), AdaptedTimedKillUnit::new);
    }

    public static void load() {
        NHWeapons.load();
        AirWeapons.load();

        CoreUnitTypes.load();
        GroundUnitTypes.load();
        AirUnitTypes.load();

        NavyUnitTypes.load();
        AncientUnitTypes.load();
    }

    public static void immunise(UnitType type) {
        if (statuses == null) {
            statuses = Vars.content.statusEffects().copy();
            statuses.retainAll(s -> s.disarm || s.damage > 0 || s.healthMultiplier * s.reloadMultiplier * s.buildSpeedMultiplier * s.speedMultiplier < 1);
            statuses.add(NHStatusEffects.scannerDown);
            statuses.remove(StatusEffects.overclock);
            statuses.remove(StatusEffects.overdrive);
            statuses.remove(NHStatusEffects.stronghold);
            statuses.remove(NHStatusEffects.quantization);
            statuses.add(StatusEffects.wet);
            statuses.add(StatusEffects.unmoving);
        }

        type.immunities.addAll(statuses);
    }
}
