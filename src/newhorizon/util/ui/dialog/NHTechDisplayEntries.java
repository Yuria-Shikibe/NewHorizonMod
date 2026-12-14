package newhorizon.util.ui.dialog;

import newhorizon.content.NHItems;
import newhorizon.content.NHLiquids;
import newhorizon.content.NHSectorPresents;
import newhorizon.content.blocks.*;
import newhorizon.content.units.AirUnitTypes;
import newhorizon.content.units.AncientUnitTypes;
import newhorizon.content.units.GroundUnitTypes;
import newhorizon.content.units.NavyUnitTypes;

import static newhorizon.util.ui.dialog.NHTechDisplayData.*;

/**
 * Data-only file for advanced research tree groups.
 * Add or override entries here without touching content definitions or vanilla TechNodes.
 */
public final class NHTechDisplayEntries {
    private NHTechDisplayEntries() {
    }

    public static void load() {
        group("materials", MATERIALS, "nh.research.group.materials", null, 0);
        group("liquids", FLUIDS, "nh.research.group.liquids", null, 10);
        group("mining", MINING, "nh.research.group.mining", "mine-tungsten-node", 20);
        group("power", POWER, "nh.research.group.power", "power-production-node", 30);
        group("fabrication", FABRICATION, "nh.research.group.fabrication", null, 40);
        group("combat-turrets", COMBAT, "nh.research.group.combat-turrets", null, 50);
        group("combat-defense", COMBAT, "nh.research.group.combat-defense", null, 60);
        group("combat-unit-production", COMBAT, "nh.research.group.combat-unit-production", null, 70);
        group("systems", SYSTEMS, "nh.research.group.systems", null, 80);
        group("maps", MAPS, "nh.research.group.maps", null, 90);

        assign(NHItems.silicar, "materials");
        assign(NHItems.hardLight, "materials");
        assign(NHItems.graphite, "materials");
        assign(NHItems.presstanium, "materials");

        assign(NHLiquids.ammonia, "liquids");
        assign(NHLiquids.hydrazine, "liquids");
        assign(NHLiquids.xenFluid, "liquids");

        assign(ProductionBlock.interlockingDrill, "mining");
        assign(ProductionBlock.sandCracker, "mining");
        assign(ProductionBlock.largeWaterExtractor, "mining");
        assign(ProductionBlock.scanCollector, "mining");

        assign(PowerBlock.photonPanel, "power");
        assign(PowerBlock.fluxNodeMK1, "power");
        assign(PowerBlock.neutralizationGenerator, "power");
        assign(PowerBlock.gravityTrapSmall, "power");
        assign(PowerBlock.armorBattery, "power");

        assign(CraftingBlock.silicarCrusher, "fabrication");
        assign(CraftingBlock.stampingFacility, "fabrication");
        assign(CraftingBlock.processorManuFactory, "fabrication");

        assign(TurretBlock.thermo, "combat-turrets");
        assign(TurretBlock.beam, "combat-turrets");
        assign(TurretBlock.pulse, "combat-turrets");
        assign(TurretBlock.synchro, "combat-turrets");
        assign(TurretBlock.interferon, "combat-turrets");

        assign(DefenseBlock.insulatedWall, "combat-defense");
        assign(DefenseBlock.titaniumWall, "combat-defense");
        assign(DefenseBlock.standardRegenProjector, "combat-defense");
        assign(DefenseBlock.standardForceProjector, "combat-defense");

        assign(GroundUnitTypes.origin, "combat-unit-production");
        assign(AirUnitTypes.sharp, "combat-unit-production");
        assign(NavyUnitTypes.relay, "combat-unit-production");
        assign(AncientUnitTypes.histone, "combat-unit-production");

        assign(SpecialBlock.coreConflux, "systems");
        assign(SpecialBlock.coreArray, "systems");
        assign(SpecialBlock.standardStorage, "systems");
        assign(LogicBlock.iconDisplay, "systems");
        assign(UnitBlock.jumpGateBasic, "systems");

        assign(NHSectorPresents.landingPoint, "maps");
        assign(NHSectorPresents.relicAccess, "maps");
        assign(NHSectorPresents.edgeZone, "maps");
    }
}
