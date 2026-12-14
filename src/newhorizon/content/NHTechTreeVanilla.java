package newhorizon.content;

import arc.struct.Seq;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.content.SectorPresets;
import mindustry.content.TechTree.*;
import mindustry.ctype.UnlockableContent;
import mindustry.game.Objectives.Objective;
import mindustry.game.Objectives.Research;
import mindustry.game.Objectives.SectorComplete;
import mindustry.type.ItemStack;
import mindustry.type.SectorPreset;
import mindustry.type.StatusEffect;
import mindustry.world.Block;
import newhorizon.content.blocks.*;
import newhorizon.content.units.AirUnitTypes;
import newhorizon.content.units.AncientUnitTypes;
import newhorizon.content.units.GroundUnitTypes;
import newhorizon.content.units.NavyUnitTypes;

import static mindustry.content.TechTree.*;

/**
 * Vanilla-style registration for the New Horizon tech tree.
 */
public class NHTechTreeVanilla {
    private static final int defaultResearchCostMultiplier = 5;

    public static TechNode root;

    public static void load() {
        root = nodeRoot("new-horizon", NHPlanets.midantha, () -> {
            context().planet = NHPlanets.midantha;

            nodeProduce(NHItems.silicar, () -> {
                nodeProduce(NHItems.hardLight, () -> {});
                nodeProduce(NHItems.graphite, () -> {
                    nodeProduce(NHItems.presstanium, () -> {
                        nodeProduce(NHItems.multipleSteel, () -> {
                            nodeProduce(NHItems.setonAlloy, () -> {
                                nodeProduce(NHItems.nodexPlate, () -> {
                                    nodeProduce(NHItems.hadronicomp, () -> {});
                                    nodeProduce(NHItems.darkEnergy, () -> {});
                                });
                            });
                            nodeProduce(NHItems.irayrondPanel, () -> {
                                nodeProduce(NHItems.ancimembrane, () -> {
                                    nodeProduce(NHItems.hyperProcessor, () -> {});
                                });
                            });
                        });
                        nodeProduce(NHItems.metalOxhydrigen, () -> {});
                    });
                    nodeProduce(Items.titanium, () -> {
                        nodeProduce(NHItems.plastanium, () -> {
                            nodeProduce(NHItems.surgeAlloy, () -> {});
                        });
                    });
                    nodeProduce(NHItems.silicon, () -> {
                        nodeProduce(NHItems.juniorProcessor, () -> {
                            nodeProduce(NHItems.seniorProcessor, () -> {});
                        });
                    });
                    nodeProduce(Items.tungsten, () -> {
                        nodeProduce(Items.carbide, () -> {});
                        nodeProduce(Items.thorium, () -> {
                            nodeProduce(Items.fissileMatter, () -> {
                                nodeProduce(NHItems.thermoCoreNegative, () -> {});
                            });
                            nodeProduce(NHItems.fusionEnergy, () -> {
                                nodeProduce(NHItems.thermoCorePositive, () -> {});
                            });
                            nodeProduce(Items.phaseFabric, () -> {
                                nodeProduce(NHItems.zeta, () -> {});
                            });
                        });
                    });
                });
            });

            nodeProduce(NHLiquids.ammonia, () -> {
                nodeProduce(NHLiquids.hydrazine, () -> {
                    nodeProduce(NHLiquids.irdryonFluid, () -> {});
                });
                nodeProduce(NHLiquids.xenFluid, () -> {
                    nodeProduce(NHLiquids.neutron, () -> {});
                    nodeProduce(NHLiquids.proton, () -> {});
                });
                nodeProduce(NHLiquids.quantumLiquid, () -> {
                    nodeProduce(NHLiquids.antiMatter, () -> {});
                });
                nodeProduce(NHLiquids.cryofluid, () -> {});
            });

            nodeProduce(NHParticleStreams.particle, () -> {
                nodeProduce(NHParticleStreams.zetaPositive, () -> {
                    nodeProduce(NHParticleStreams.zetaNegative, () -> {});
                });
            });

            node(SpecialBlock.coreConflux, req(SpecialBlock.coreConflux), () -> {
                node(SpecialBlock.coreArray, req(SpecialBlock.coreArray), () -> {
                    node(SpecialBlock.coreNexus, req(SpecialBlock.coreNexus), () -> {
                        node(SpecialBlock.coreCluster, req(SpecialBlock.coreCluster), () -> {});
                    });
                });
            });

            node(NHSectorPresents.landingPoint, ItemStack.empty, Seq.with(new SectorComplete(NHSectorPresents.primaryBase)), () -> {
                node(NHSectorPresents.relicAccess, ItemStack.empty, () -> {
                    node(NHSectorPresents.edgeZone, ItemStack.empty, Seq.with(new SectorComplete(NHSectorPresents.relicAccess)), () -> {
                        node(NHSectorPresents.crossBranch, ItemStack.empty, Seq.with(new SectorComplete(NHSectorPresents.edgeZone)), () -> {
                            node(NHSectorPresents.interferedArray, ItemStack.empty, Seq.with(new SectorComplete(NHSectorPresents.crossBranch)), () -> {});
                            node(NHSectorPresents.hollow, ItemStack.empty, Seq.with(new SectorComplete(NHSectorPresents.crossBranch)), () -> {});
                        });
                    });
                    node(NHSectorPresents.streamStation, ItemStack.empty, Seq.with(new SectorComplete(NHSectorPresents.relicAccess)), () -> {});
                });
            });

            node(PowerBlock.photonPanel, ItemStack.with(NHItems.silicar, 30), () -> {
                node(PowerBlock.fluxNodeMK1, req(PowerBlock.fluxNodeMK1), () -> {
                    node(PowerBlock.fluxNodeMK2, req(PowerBlock.fluxNodeMK2), () -> {});
                    node(PowerBlock.fluxNodeLargeMK1, req(PowerBlock.fluxNodeLargeMK1), () -> {
                        node(PowerBlock.fluxNodeLargeMK2, req(PowerBlock.fluxNodeLargeMK2), () -> {});
                    });
                });
                node(PowerBlock.neutralizationGenerator, req(PowerBlock.neutralizationGenerator), () -> {
                    node(PowerBlock.hydrazineGenerator, req(PowerBlock.hydrazineGenerator), () -> {
                        node(PowerBlock.fissionReactor, req(PowerBlock.fissionReactor), () -> {
                            node(PowerBlock.fusionReactor, req(PowerBlock.fusionReactor), () -> {
                                node(PowerBlock.hyperReactor, req(PowerBlock.hyperReactor), () -> {});
                            });
                        });
                    });
                });
                node(PowerBlock.gravityTrapSmall, req(PowerBlock.gravityTrapSmall), () -> {
                    node(PowerBlock.gravityTrap, req(PowerBlock.gravityTrap), () -> {});
                });
                node(PowerBlock.armorBattery, req(PowerBlock.armorBattery), () -> {
                    node(PowerBlock.armorBatteryLarge, req(PowerBlock.armorBatteryLarge), () -> {
                        node(PowerBlock.armorBatteryHuge, req(PowerBlock.armorBatteryHuge), () -> {});
                    });
                });
            });

            node(ProductionBlock.interlockingDrill, ItemStack.with(NHItems.silicar, 30), () -> {
                node(ProductionBlock.sandCracker, req(ProductionBlock.sandCracker), () -> {});
                node(ProductionBlock.largeWaterExtractor, req(ProductionBlock.largeWaterExtractor), () -> {});
                node(ProductionBlock.decoherenceReverser, req(ProductionBlock.decoherenceReverser), () -> {});
                node(ProductionBlock.scanCollector, req(ProductionBlock.scanCollector), () -> {
                    node(ProductionBlock.advancedScanCollector, req(ProductionBlock.advancedScanCollector), () -> {});
                    node(ProductionBlock.resonanceMiningFacility, req(ProductionBlock.resonanceMiningFacility), () -> {
                        node(ProductionBlock.beamMiningFacility, req(ProductionBlock.beamMiningFacility), () -> {
                            node(ProductionBlock.implosionMiningFacility, req(ProductionBlock.implosionMiningFacility), () -> {});
                            node(ProductionBlock.liquidRadiator, req(ProductionBlock.liquidRadiator), () -> {});
                        });
                    });
                    node(ProductionBlock.airRadiator, req(ProductionBlock.airRadiator), () -> {});
                });
                node(CraftingBlock.recrystallizer, req(CraftingBlock.recrystallizer), () -> {});
                node(ProductionBlock.oilRefiner, req(ProductionBlock.oilRefiner), () -> {});
            });

            node(CraftingBlock.silicarCrusher, ItemStack.with(NHItems.silicar, 30), () -> {
                node(CraftingBlock.eutecticPurifierGraphite, req(CraftingBlock.eutecticPurifierGraphite), () -> {});
                node(CraftingBlock.eutecticPurifierSilicon, req(CraftingBlock.eutecticPurifierSilicon), () -> {});
                node(CraftingBlock.stampingFacility, req(CraftingBlock.stampingFacility), () -> {
                    node(CraftingBlock.heavyStampingFacility, req(CraftingBlock.heavyStampingFacility), () -> {});
                    node(CraftingBlock.multipleRollingMill, req(CraftingBlock.multipleRollingMill), () -> {
                        node(CraftingBlock.mixedRollingMill, req(CraftingBlock.mixedRollingMill), () -> {
                            node(CraftingBlock.heavyRollingMill, req(CraftingBlock.heavyRollingMill), () -> {});
                        });
                        node(CraftingBlock.denseFactory, req(CraftingBlock.denseFactory), () -> {
                            node(CraftingBlock.tandemFactory, req(CraftingBlock.tandemFactory), () -> {});
                            node(CraftingBlock.nodexFactory, req(CraftingBlock.nodexFactory), () -> {
                                node(CraftingBlock.hadronCompositeBuilder, req(CraftingBlock.hadronCompositeBuilder), () -> {});
                                node(CraftingBlock.darkEnergyTrap, req(CraftingBlock.darkEnergyTrap), () -> {});
                            });
                        });
                        node(CraftingBlock.irayrondFactory, req(CraftingBlock.irayrondFactory), () -> {
                            node(CraftingBlock.largeIrayrondFactory, req(CraftingBlock.largeIrayrondFactory), () -> {});
                            node(CraftingBlock.ancimembraneConcentrator, req(CraftingBlock.ancimembraneConcentrator), () -> {
                                node(CraftingBlock.hyperProcessor, req(CraftingBlock.hyperProcessor), () -> {});
                            });
                        });
                    });
                    node(CraftingBlock.crystallizer, req(CraftingBlock.crystallizer), () -> {
                        node(CraftingBlock.metalOxhydrigenRestructuror, req(CraftingBlock.metalOxhydrigenRestructuror), () -> {});
                    });
                });
                node(CraftingBlock.processorManuFactory, req(CraftingBlock.processorManuFactory), () -> {
                    node(CraftingBlock.processorPrinter, req(CraftingBlock.processorPrinter), () -> {});
                    node(CraftingBlock.processorEtchingFacility, req(CraftingBlock.processorEtchingFacility), () -> {
                        node(CraftingBlock.processorCompactor, req(CraftingBlock.processorCompactor), () -> {});
                    });
                });
                node(CraftingBlock.plasticator, req(CraftingBlock.plasticator), () -> {
                    node(CraftingBlock.alloySmelter, req(CraftingBlock.alloySmelter), () -> {
                        node(CraftingBlock.surgeSynthesizer, req(CraftingBlock.surgeSynthesizer), () -> {});
                    });
                });
                node(CraftingBlock.crucibleFoundry, req(CraftingBlock.crucibleFoundry), () -> {
                    node(CraftingBlock.castingFoundry, req(CraftingBlock.castingFoundry), () -> {});
                    node(CraftingBlock.thoriumTransmuter, req(CraftingBlock.thoriumTransmuter), () -> {
                        node(CraftingBlock.fabricRestructuror, req(CraftingBlock.fabricRestructuror), () -> {
                            node(CraftingBlock.fabricSynthesizer, req(CraftingBlock.fabricSynthesizer), () -> {});
                        });
                        node(CraftingBlock.fusionCoreEnergyFactory, req(CraftingBlock.fusionCoreEnergyFactory), () -> {
                            node(CraftingBlock.zetaFactory, req(CraftingBlock.zetaFactory), () -> {
                                node(CraftingBlock.positivePhaseDecayer, req(CraftingBlock.positivePhaseDecayer), () -> {});
                                node(CraftingBlock.negativePhaseDecayer, req(CraftingBlock.negativePhaseDecayer), () -> {});
                            });
                        });
                    });
                });
                node(CraftingBlock.rectificatior, req(CraftingBlock.rectificatior), () -> {
                    node(CraftingBlock.phaseRectificatior, req(CraftingBlock.phaseRectificatior), () -> {});
                });
                node(CraftingBlock.subCooler, req(CraftingBlock.subCooler), () -> {
                    node(CraftingBlock.hyperCooler, req(CraftingBlock.hyperCooler), () -> {});
                });
                node(CraftingBlock.photocatalystFactory, req(CraftingBlock.photocatalystFactory), () -> {
                    node(CraftingBlock.irdryonFluidFactory, req(CraftingBlock.irdryonFluidFactory), () -> {
                        node(CraftingBlock.irdryonPhaseAscender, req(CraftingBlock.irdryonPhaseAscender), () -> {});
                    });
                });
                node(CraftingBlock.particleActivator, req(CraftingBlock.particleActivator), () -> {
                    node(CraftingBlock.plasmaActivator, req(CraftingBlock.plasmaActivator), () -> {});
                    node(CraftingBlock.xenSeparator, req(CraftingBlock.xenSeparator), () -> {});
                    node(PowerBlock.xenExtractor, req(PowerBlock.xenExtractor), () -> {});
                });
                node(CraftingBlock.reverseCollapseFacility, req(CraftingBlock.reverseCollapseFacility), () -> {});
            });

            node(DistributionBlock.conveyor, req(DistributionBlock.conveyor), () -> {
                node(DistributionBlock.logisticsRouter, req(DistributionBlock.logisticsRouter), () -> {
                    node(DistributionBlock.logisticsJunction, req(DistributionBlock.logisticsJunction), () -> {});
                    node(DistributionBlock.logisticsDirectionalRouter, req(DistributionBlock.logisticsDirectionalRouter), () -> {
                        node(DistributionBlock.logisticsDirectionalMerger, req(DistributionBlock.logisticsDirectionalMerger), () -> {});
                        node(DistributionBlock.logisticsDirectionalOverflowGate, req(DistributionBlock.logisticsDirectionalOverflowGate), () -> {
                            node(DistributionBlock.logisticsDirectionalUnderflowGate, req(DistributionBlock.logisticsDirectionalUnderflowGate), () -> {});
                        });
                    });
                    node(DistributionBlock.logisticsOmniOverflowGate, req(DistributionBlock.logisticsOmniOverflowGate), () -> {
                        node(DistributionBlock.logisticsOmniUnderflowGate, req(DistributionBlock.logisticsOmniUnderflowGate), () -> {});
                        node(DistributionBlock.logisticsOmniSorter, req(DistributionBlock.logisticsOmniSorter), () -> {
                            node(DistributionBlock.logisticsOmniBlocker, req(DistributionBlock.logisticsOmniBlocker), () -> {});
                        });
                    });
                });
                node(DistributionBlock.conveyorBridge, req(DistributionBlock.conveyorBridge), () -> {
                    node(DistributionBlock.conveyorBridgeExtend, req(DistributionBlock.conveyorBridgeExtend), () -> {});
                });
                node(DistributionBlock.conveyorUnloader, req(DistributionBlock.conveyorUnloader), () -> {
                    node(DistributionBlock.conveyorUnloaderFast, req(DistributionBlock.conveyorUnloaderFast), () -> {});
                });
                node(DistributionBlock.omniUnloader, req(DistributionBlock.omniUnloader), () -> {
                    node(DistributionBlock.rapidUnloader, req(DistributionBlock.rapidUnloader), () -> {});
                });
                node(DistributionBlock.stackRail, req(DistributionBlock.stackRail), () -> {
                    node(DistributionBlock.steadyStackRail, req(DistributionBlock.steadyStackRail), () -> {});
                    node(DistributionBlock.lightStackLoader, req(DistributionBlock.lightStackLoader), () -> {
                        node(DistributionBlock.heavyStackLoader, req(DistributionBlock.heavyStackLoader), () -> {});
                    });
                });
                node(DistributionBlock.multiRouter, req(DistributionBlock.multiRouter), () -> {
                    node(DistributionBlock.multiJunction, req(DistributionBlock.multiJunction), () -> {
                        node(DistributionBlock.multiArmorConveyor, req(DistributionBlock.multiArmorConveyor), () -> {});
                    });
                });
            });

            node(DistributionBlock.conduit, req(DistributionBlock.conduit), () -> {
                node(DistributionBlock.conduitJunction, req(DistributionBlock.conduitJunction), () -> {});
                node(DistributionBlock.conduitRouter, req(DistributionBlock.conduitRouter), () -> {});
                node(DistributionBlock.liquidBridge, req(DistributionBlock.liquidBridge), () -> {
                    node(DistributionBlock.liquidBridgeExtend, req(DistributionBlock.liquidBridgeExtend), () -> {});
                });
                node(DistributionBlock.liquidUnloader, req(DistributionBlock.liquidUnloader), () -> {});
                node(LiquidBlock.streamExtractor, req(LiquidBlock.streamExtractor), () -> {
                    node(LiquidBlock.streamReceiver, req(LiquidBlock.streamReceiver), () -> {});
                    node(LiquidBlock.streamRepeater, req(LiquidBlock.streamRepeater), () -> {
                        node(LiquidBlock.streamRedirector, req(LiquidBlock.streamRedirector), () -> {});
                        node(LiquidBlock.streamSplitter, req(LiquidBlock.streamSplitter), () -> {});
                    });
                });
                node(LiquidBlock.turboPumpSmall, req(LiquidBlock.turboPumpSmall), () -> {
                    node(LiquidBlock.turboPump, req(LiquidBlock.turboPump), () -> {});
                });
                node(LiquidBlock.standardLiquidStorage, req(LiquidBlock.standardLiquidStorage), () -> {
                    node(LiquidBlock.heavyLiquidStorage, req(LiquidBlock.heavyLiquidStorage), () -> {});
                });
            });

            node(DefenseBlock.insulatedWall, req(DefenseBlock.insulatedWall), () -> {
                node(DefenseBlock.heavyDefenceWall, req(DefenseBlock.heavyDefenceWall), () -> {
                    node(DefenseBlock.heavyDefenceWallLarge, req(DefenseBlock.heavyDefenceWallLarge), () -> {});
                    node(DefenseBlock.heavyDefenceDoor, req(DefenseBlock.heavyDefenceDoor), () -> {
                        node(DefenseBlock.heavyDefenceDoorLarge, req(DefenseBlock.heavyDefenceDoorLarge), () -> {});
                    });
                    node(DefenseBlock.setonWall, req(DefenseBlock.setonWall), () -> {
                        node(DefenseBlock.setonWallLarge, req(DefenseBlock.setonWallLarge), () -> {
                            node(DefenseBlock.chargeWall, req(DefenseBlock.chargeWall), () -> {
                                node(DefenseBlock.chargeWallLarge, req(DefenseBlock.chargeWallLarge), () -> {});
                            });
                        });
                    });
                });
                node(DefenseBlock.fireExtinguisher, req(DefenseBlock.fireExtinguisher), () -> {
                    node(DefenseBlock.blaster, req(DefenseBlock.blaster), () -> {});
                });
            });

            node(DefenseBlock.titaniumWall, req(DefenseBlock.titaniumWall), () -> {
                node(DefenseBlock.presstaniumWall, req(DefenseBlock.presstaniumWall), () -> {
                    node(DefenseBlock.refactoringMultiWall, req(DefenseBlock.refactoringMultiWall), () -> {
                        node(DefenseBlock.setonPhasedWall, req(DefenseBlock.setonPhasedWall), () -> {
                            node(DefenseBlock.shapedWall, req(DefenseBlock.shapedWall), () -> {
                                node(DefenseBlock.ancientLaserWall, req(DefenseBlock.ancientLaserWall), () -> {});
                            });
                        });
                    });
                });
                node(DefenseBlock.standardRegenProjector, req(DefenseBlock.standardRegenProjector), () -> {
                    node(DefenseBlock.heavyRegenProjector, req(DefenseBlock.heavyRegenProjector), () -> {});
                });
                node(DefenseBlock.standardForceProjector, req(DefenseBlock.standardForceProjector), () -> {
                    node(DefenseBlock.largeShieldGenerator, req(DefenseBlock.largeShieldGenerator), () -> {
                        node(DefenseBlock.riftShield, req(DefenseBlock.riftShield), () -> {});
                        node(DefenseBlock.plasmaMembrane, req(DefenseBlock.plasmaMembrane), () -> {});
                    });
                });
            });

            node(TurretBlock.thermo, req(TurretBlock.thermo), () -> {
                node(TurretBlock.beam, req(TurretBlock.beam), () -> {
                    node(TurretBlock.argmot, req(TurretBlock.argmot), () -> {
                        node(TurretBlock.gravity, req(TurretBlock.gravity), () -> {
                            node(TurretBlock.antiBulletTurret, req(TurretBlock.antiBulletTurret), () -> {
                                node(TurretBlock.webber, req(TurretBlock.webber), () -> {});
                            });
                        });
                        node(TurretBlock.concentration, req(TurretBlock.concentration), () -> {
                            node(TurretBlock.atomSeparator, req(TurretBlock.atomSeparator), () -> {});
                            node(TurretBlock.prism, req(TurretBlock.prism), () -> {});
                        });
                        node(TurretBlock.railGun, req(TurretBlock.railGun), () -> {
                            node(TurretBlock.electro, req(TurretBlock.electro), () -> {});
                        });
                    });
                });
                node(TurretBlock.pulse, req(TurretBlock.pulse), () -> {
                    node(TurretBlock.slavio, req(TurretBlock.slavio), () -> {
                        node(TurretBlock.vortex, req(TurretBlock.vortex), () -> {});
                    });
                    node(TurretBlock.multipleLauncher, req(TurretBlock.multipleLauncher), () -> {
                        node(TurretBlock.bombard, req(TurretBlock.bombard), () -> {});
                        node(TurretBlock.hive, req(TurretBlock.hive), () -> {});
                        node(DefenseBlock.bombLauncher, req(DefenseBlock.bombLauncher), () -> {
                            node(DefenseBlock.airRaider, req(DefenseBlock.airRaider), () -> {});
                        });
                    });
                    node(TurretBlock.synchro, req(TurretBlock.synchro), () -> {
                        node(TurretBlock.bloodStar, req(TurretBlock.bloodStar), () -> {
                            node(TurretBlock.executor, req(TurretBlock.executor), () -> {
                                node(TurretBlock.endOfEra, req(TurretBlock.endOfEra), () -> {
                                    node(TurretBlock.eternity, req(TurretBlock.eternity), () -> {});
                                });
                            });
                        });
                    });
                });
                node(DefenseBlock.laserWall, req(DefenseBlock.laserWall), () -> {});
            });

            node(TurretBlock.interferon, req(TurretBlock.interferon), () -> {
                node(TurretBlock.antibody, req(TurretBlock.antibody), () -> {});
                node(TurretBlock.dendrite, req(TurretBlock.dendrite), () -> {});
            });

            node(SpecialBlock.standardStorage, req(SpecialBlock.standardStorage), () -> {
                node(SpecialBlock.heavyStorage, req(SpecialBlock.heavyStorage), () -> {
                    node(SpecialBlock.remoteStorage, req(SpecialBlock.remoteStorage), () -> {
                        node(SpecialBlock.accumulatingStorage, req(SpecialBlock.accumulatingStorage), () -> {});
                    });
                });
                node(SpecialBlock.juniorModuleBeacon, req(SpecialBlock.juniorModuleBeacon), () -> {
                    node(SpecialBlock.seniorModuleBeacon, req(SpecialBlock.seniorModuleBeacon), () -> {});
                });
            });

            node(LogicBlock.iconDisplay, req(LogicBlock.iconDisplay), () -> {
                node(LogicBlock.iconDisplaySmall, req(LogicBlock.iconDisplaySmall), () -> {});
                node(LogicBlock.characterDisplay, req(LogicBlock.characterDisplay), () -> {
                    node(LogicBlock.characterDisplaySmall, req(LogicBlock.characterDisplaySmall), () -> {});
                });
            });

            node(UnitBlock.jumpGateBasic, req(UnitBlock.jumpGateBasic), () -> {
                node(UnitBlock.jumpGatePrimary, req(UnitBlock.jumpGatePrimary), () -> {
                    node(UnitBlock.jumpGateStandard, req(UnitBlock.jumpGateStandard), () -> {
                        node(UnitBlock.jumpGateHyper, req(UnitBlock.jumpGateHyper), () -> {});
                    });
                });
            });

            node(GroundUnitTypes.origin, ItemStack.empty, () -> {
                node(GroundUnitTypes.thynomo, ItemStack.empty, () -> {
                    node(GroundUnitTypes.aliotiat, ItemStack.empty, () -> {
                        node(GroundUnitTypes.tarlidor, ItemStack.empty, () -> {
                            node(GroundUnitTypes.annihilation, ItemStack.empty, () -> {
                                node(GroundUnitTypes.sin, ItemStack.empty, () -> {});
                            });
                        });
                    });
                });
            });

            node(AirUnitTypes.sharp, ItemStack.empty, () -> {
                node(AirUnitTypes.branch, ItemStack.empty, () -> {
                    node(AirUnitTypes.warper, ItemStack.empty, () -> {
                        node(AirUnitTypes.striker, ItemStack.empty, () -> {
                            node(AirUnitTypes.longinus, ItemStack.empty, () -> {
                                node(AirUnitTypes.hurricane, ItemStack.empty, () -> {});
                            });
                        });
                        node(AirUnitTypes.naxos, ItemStack.empty, () -> {
                            node(AirUnitTypes.destruction, ItemStack.empty, () -> {});
                        });
                    });
                });
            });

            node(NavyUnitTypes.relay, ItemStack.empty, () -> {
                node(NavyUnitTypes.ghost, ItemStack.empty, () -> {
                    node(NavyUnitTypes.zarkov, ItemStack.empty, () -> {
                        node(NavyUnitTypes.declining, ItemStack.empty, () -> {});
                    });
                });
            });

            node(AncientUnitTypes.histone, ItemStack.empty, () -> {
                node(AncientUnitTypes.restrictionEnzyme, ItemStack.empty, () -> {
                    node(AncientUnitTypes.lymph, ItemStack.empty, () -> {
                        node(AncientUnitTypes.laugra, ItemStack.empty, () -> {});
                    });
                    node(AncientUnitTypes.macrophage, ItemStack.empty, () -> {
                        node(AirUnitTypes.guardian, ItemStack.empty, () -> {});
                        node(AncientUnitTypes.pester, ItemStack.empty, () -> {});
                    });
                });
            });

            node(AirUnitTypes.assaulter, ItemStack.empty, () -> {
                node(AirUnitTypes.apparition, ItemStack.empty, () -> {
                    node(AirUnitTypes.anvil, ItemStack.empty, () -> {
                        node(AirUnitTypes.collapser, ItemStack.empty, () -> {});
                    });
                });
            });

            node(AirUnitTypes.rhino, ItemStack.empty, () -> {
                node(AirUnitTypes.gather, ItemStack.empty, () -> {
                    node(AirUnitTypes.saviour, ItemStack.empty, () -> {});
                });
            });

            node(UnitBlock.hyperspaceWarper, req(UnitBlock.hyperspaceWarper), () -> {});
        });

        NHPlanets.midantha.techTree = root;

        applyMapResearchRequirements();
        addSerpuloTechTree();
        addErekirTechTree();
    }

    private static ItemStack[] req(Block block) {
        if (block.requirements == null || block.requirements.length == 0) return ItemStack.empty;

        ItemStack[] result = new ItemStack[block.requirements.length];

        for (int i = 0; i < block.requirements.length; i++) {
            ItemStack stack = block.requirements[i];
            result[i] = new ItemStack(stack.item, stack.amount * defaultResearchCostMultiplier);
        }

        return result;
    }

    private static void addSerpuloTechTree() {
        addTechNode(SectorPresets.nuclearComplex, NHSectorPresents.frozenPeaks);
        addTechNode(Blocks.combustionGenerator, PowerBlock.photothermalGenerator);
        addTechNode(Blocks.thermalGenerator, PowerBlock.geologicalPhotothermalGenerator);
        addTechNode(Blocks.separator, ProductionBlock.tungstenReconstructor);
        addTechNode(Blocks.siliconSmelter, CraftingBlock.recrystallizer);
        addTechNode(Blocks.sporePress, CraftingBlock.chemicalDissociationChamber);
    }

    private static void addErekirTechTree() {
        addTechNode(Blocks.turbineCondenser, PowerBlock.vectorCondenser);
        addTechNode(Blocks.siliconArcFurnace, ProductionBlock.titaniumReconstructor);
        addTechNode(Blocks.siliconArcFurnace, CraftingBlock.recrystallizer);
        addTechNode(Blocks.pyrolysisGenerator, PowerBlock.differentialReactor);
        addTechNode(Blocks.oxidationChamber, ProductionBlock.compoundHydrator);
    }

    private static void addTechNode(UnlockableContent parentContent, UnlockableContent childContent) {
        TechNode parent = all.find(node -> node.content == parentContent);
        if (parent == null || parent.children.contains(node -> node.content == childContent)) return;

        new TechNode(parent, childContent, childContent.researchRequirements());
    }

    private static void applyMapResearchRequirements() {
        bindMap(NHSectorPresents.landingPoint,
                CraftingBlock.stampingFacility,
                CraftingBlock.processorManuFactory,
                CraftingBlock.recrystallizer,
                TurretBlock.thermo,
                TurretBlock.beam,
                CraftingBlock.particleActivator,
                SpecialBlock.standardStorage,
                DefenseBlock.standardRegenProjector,
                PowerBlock.armorBattery,
                DistributionBlock.omniUnloader,
                DefenseBlock.presstaniumWall,
                LogicBlock.characterDisplaySmall,
                LogicBlock.characterDisplay,
                LogicBlock.iconDisplaySmall,
                LogicBlock.iconDisplay,
                LiquidBlock.standardLiquidStorage
        );
        addResearch(LogicBlock.characterDisplay, LogicBlock.characterDisplaySmall);
        addResearch(LogicBlock.iconDisplay, LogicBlock.iconDisplaySmall);

        bindMap(NHSectorPresents.relicAccess,
                ProductionBlock.resonanceMiningFacility,
                ProductionBlock.airRadiator,
                CraftingBlock.crystallizer,
                CraftingBlock.rectificatior,
                CraftingBlock.subCooler,
                TurretBlock.synchro,
                TurretBlock.argmot,
                TurretBlock.gravity,
                GroundUnitTypes.thynomo,
                PowerBlock.fluxNodeLargeMK1,
                LiquidBlock.turboPump,
                PowerBlock.gravityTrapSmall,
                DefenseBlock.fireExtinguisher,
                LiquidBlock.streamExtractor,
                LiquidBlock.streamReceiver,
                LiquidBlock.streamRepeater,
                LiquidBlock.streamRedirector,
                LiquidBlock.streamSplitter
        );
        addResearch(CraftingBlock.crystallizer, NHLiquids.ammonia);

        bindMap(NHSectorPresents.streamStation,
                NavyUnitTypes.relay,
                ProductionBlock.decoherenceReverser
        );
        addResearch(NavyUnitTypes.relay, UnitBlock.jumpGateBasic);

        bindMap(NHSectorPresents.edgeZone,
                CraftingBlock.plasticator,
                CraftingBlock.photocatalystFactory,
                PowerBlock.hydrazineGenerator,
                PowerBlock.xenExtractor,
                CraftingBlock.xenSeparator,
                TurretBlock.multipleLauncher,
                DistributionBlock.lightStackLoader,
                DistributionBlock.stackRail,
                UnitBlock.jumpGatePrimary,
                GroundUnitTypes.aliotiat
        );
        addResearch(PowerBlock.hydrazineGenerator, NHLiquids.hydrazine);
        addResearch(PowerBlock.hydrazineGenerator, CraftingBlock.photocatalystFactory);
        addResearch(GroundUnitTypes.aliotiat, UnitBlock.jumpGatePrimary);

        bindMap(NHSectorPresents.crossBranch,
                CraftingBlock.crucibleFoundry,
                CraftingBlock.multipleRollingMill,
                SpecialBlock.heavyStorage,
                LiquidBlock.heavyLiquidStorage,
                ProductionBlock.largeWaterExtractor,
                AirUnitTypes.warper
        );
        addResearch(AirUnitTypes.warper, AirUnitTypes.branch);
        addResearch(AirUnitTypes.warper, UnitBlock.jumpGatePrimary);

        bindMap(NHSectorPresents.interferedArray,
                TurretBlock.interferon,
                AncientUnitTypes.histone
        );
        addResearch(AncientUnitTypes.histone, UnitBlock.jumpGateBasic);

        bindMap(NHSectorPresents.hollow,
                CraftingBlock.heavyStampingFacility,
                CraftingBlock.processorPrinter,
                CraftingBlock.hyperCooler,
                ProductionBlock.liquidRadiator,
                DefenseBlock.standardForceProjector,
                DefenseBlock.refactoringMultiWall,
                SpecialBlock.coreArray,
                CraftingBlock.eutecticPurifierGraphite,
                CraftingBlock.eutecticPurifierSilicon
        );
        addResearch(CraftingBlock.heavyStampingFacility, NHLiquids.neutron);
        addResearch(CraftingBlock.processorPrinter, NHLiquids.quantumLiquid);
        addResearch(CraftingBlock.hyperCooler, NHLiquids.hydrazine);
        addResearch(CraftingBlock.hyperCooler, NHLiquids.xenFluid);
    }

    private static void bindMap(SectorPreset sector, UnlockableContent... contents) {
        if (sector == null) return;
        for (UnlockableContent content : contents) addObjective(content, new SectorComplete(sector));
    }

    private static void addResearch(UnlockableContent content, UnlockableContent prerequisite) {
        if (content == null || prerequisite == null) return;
        addObjective(content, new Research(prerequisite));
    }

    private static void addObjective(UnlockableContent content, Objective objective) {
        if (content == null || objective == null) return;
        TechNode node = all.find(candidate -> candidate.content == content && candidate.rootNode == root);
        if (node == null || node.objectives.contains(existing -> sameObjective(existing, objective))) return;
        node.objectives.add(objective);
    }

    private static boolean sameObjective(Objective first, Objective second) {
        if (first instanceof SectorComplete left && second instanceof SectorComplete right) {
            return left.preset == right.preset;
        }
        if (first instanceof Research left && second instanceof Research right) {
            return left.content == right.content;
        }
        return false;
    }

    @SuppressWarnings("all")
    public static class TechTreeNodeContent extends StatusEffect {
        public Seq<UnlockableContent> unlockables;

        public TechTreeNodeContent(String name) {
            super(name);
        }

        @Override
        public void onUnlock() {
            unlockables.each(UnlockableContent::quietUnlock);
        }
    }
}
