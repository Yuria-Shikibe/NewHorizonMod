package newhorizon.content;

import newhorizon.content.units.NavyUnitTypes;
import newhorizon.content.units.AncientUnitTypes;

import arc.Core;
import arc.Events;
import arc.struct.ObjectMap;
import arc.struct.ObjectSet;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.content.SectorPresets;
import mindustry.content.TechTree.TechNode;
import mindustry.content.UnitTypes;
import mindustry.ctype.UnlockableContent;
import mindustry.game.EventType;
import mindustry.game.Objectives.Objective;
import mindustry.game.Objectives.Research;
import mindustry.game.Objectives.SectorComplete;
import mindustry.type.ItemStack;
import mindustry.type.SectorPreset;
import mindustry.type.StatusEffect;
import mindustry.type.UnitType;
import mindustry.world.Block;
import newhorizon.NewHorizon;
import newhorizon.content.blocks.*;
import newhorizon.content.units.AirUnitTypes;
import newhorizon.content.units.GroundUnitTypes;
import newhorizon.expand.units.unitType.NHUnitType;

import static mindustry.content.TechTree.*;

public class NHTechTree {
    public static final ObjectMap<UnitType, ItemStack[]> unitBuildCost = new ObjectMap<>();
    private static final ObjectSet<UnlockableContent> addedProductionContents = new ObjectSet<>();
    private static final int defaultResearchCostMultiplier = 5;
    private static final String progressionResetKey = "new-horizon-primary-base-tech-reset";

    public static Seq<ProductionNode>
            itemProductionTree = new Seq<>(),
            liquidProductionTree = new Seq<>(),
            particleStreamProductionTree = new Seq<>(),
            blockTechTree = new Seq<>();
    public static TechNode root;
    private static final ObjectMap<UnlockableContent, Boolean> temporaryAlwaysUnlocked = new ObjectMap<>();
    private static boolean progressionEventsRegistered;
    private static boolean temporaryModTechActive;

    public static void load() {
        unitBuildCost.each((u, is) -> {
            if (u instanceof NHUnitType) {
                ((NHUnitType) u).setRequirements(is);
            }
        });

        itemProductionTree = buildItemProductionTree();
        liquidProductionTree = buildLiquidProductionTree();
        particleStreamProductionTree = buildParticleStreamProductionTree();
        blockTechTree = buildBlockTechTree();
        addedProductionContents.clear();

        root = nodeRoot("new-horizon", NHPlanets.midantha, () -> {
            context().planet = NHPlanets.midantha;

            for (ProductionNode node : itemProductionTree) {
                addProductionNode(node);
            }

            for (ProductionNode node : liquidProductionTree) {
                addProductionNode(node);
            }

            for (ProductionNode node : particleStreamProductionTree) {
                addProductionNode(node);
            }

            for (ProductionNode node : blockTechTree) {
                addBlockTechNode(node);
            }
        });

        applyMapResearchRequirements();

        addSerpuloTechTree();
        addErekirTechTree();
        registerProgressionEvents();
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
                PowerBlock.neutralizationGenerator,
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

    private static void registerProgressionEvents() {
        if (progressionEventsRegistered) return;
        progressionEventsRegistered = true;

        Events.on(EventType.ContentInitEvent.class, event -> syncProgressionState());
        Events.on(EventType.WorldLoadBeginEvent.class, event -> clearTemporaryModTech());
        Events.on(EventType.WorldLoadEvent.class, event -> syncTemporaryModTech());
        Events.on(EventType.ResetEvent.class, event -> clearTemporaryModTech());
        Events.on(EventType.GameOverEvent.class, event -> clearTemporaryModTech());
        Events.on(EventType.SectorLoseEvent.class, event -> {
            if (NHSectorPresents.primaryBase != null
                    && event.sector == NHSectorPresents.primaryBase.sector) {
                clearTemporaryModTech();
                    }
        });
        Events.run(EventType.Trigger.update, NHTechTree::checkCampaignReset);
        Events.on(EventType.SectorCaptureEvent.class, event -> {
            if (event.initialCapture && NHSectorPresents.primaryBase != null
                    && event.sector == NHSectorPresents.primaryBase.sector) {
                clearTemporaryModTech();
                resetModTechProgress();
                NHSectorPresents.launchLandingPointFromPrimaryBase();
                    }
        });
    }

    private static void syncProgressionState() {
        if (NHSectorPresents.primaryBase == null || NHSectorPresents.primaryBase.sector == null) return;

        NHSectorPresents.primaryBase.sector.loadInfo();
        if (NHSectorPresents.primaryBase.sector.info.wasCaptured) {
            if (Core.settings.getBool(progressionResetKey, false)) {
                enableModTechProgression();
            } else {
                resetModTechProgress();
            }
            NHSectorPresents.lockPrimaryBase();
        } else {
            NHSectorPresents.unlockPrimaryBase();
        }
    }

    private static void checkCampaignReset() {
        if (NHSectorPresents.primaryBase == null || NHSectorPresents.primaryBase.sector == null) return;

        // WorldLoadEvent is not guaranteed to run after the campaign sector has
        // been assigned. Re-check the actual running sector every tick so entering
        // Primary Base always activates the temporary NH unlock state.
        syncTemporaryModTech();

        if (!NHSectorPresents.primaryBase.sector.info.wasCaptured
                && Core.settings.getBool(progressionResetKey, false)) {
            // A cleared campaign only needs its entry sector restored. Full NH access is
            // granted temporarily when that sector is actually being played.
            NHSectorPresents.unlockPrimaryBase();
            Core.settings.put(progressionResetKey, false);
                }
    }

    private static void syncTemporaryModTech() {
        if (Vars.state == null || !Vars.state.isGame() || !Vars.state.isCampaign()
                || NHSectorPresents.primaryBase == null || NHSectorPresents.primaryBase.sector == null
                || Vars.state.rules.sector != NHSectorPresents.primaryBase.sector
                || NHSectorPresents.primaryBase.sector.info.wasCaptured) {
            clearTemporaryModTech();
            return;
                }

        enableTemporaryModTech();
    }

    private static void enableTemporaryModTech() {
        if (temporaryModTechActive) return;

        temporaryAlwaysUnlocked.clear();
        Vars.content.each(content -> {
            if (!(content instanceof UnlockableContent unlockable)
                    || content.minfo.mod != NewHorizon.MOD
                    || content instanceof SectorPreset) return;

            temporaryAlwaysUnlocked.put(unlockable, unlockable.alwaysUnlocked);
            unlockable.alwaysUnlocked = true;
        });
        temporaryModTechActive = true;
    }

    private static void clearTemporaryModTech() {
        if (!temporaryModTechActive) return;

        temporaryAlwaysUnlocked.each((content, value) -> content.alwaysUnlocked = value);
        temporaryAlwaysUnlocked.clear();
        temporaryModTechActive = false;
    }

    private static void enableModTechProgression() {
        root.each(node -> {
            if (isResettableModTechNode(node)) {
                node.content.alwaysUnlocked = false;
            }
        });
        unlockLandingPoint();
    }

    private static void resetModTechProgress() {
        root.each(node -> {
            if (!isResettableModTechNode(node)) return;

            node.content.alwaysUnlocked = false;
            node.content.clearUnlock();
            node.reset();

            if (Vars.state != null && Vars.state.rules != null) {
                Vars.state.rules.researched.remove(node.content);
            }
        });
        clearPrimaryBaseCoreResources();
        unlockLandingPoint();
        Core.settings.put(progressionResetKey, true);
        Core.settings.manualSave();
    }

    private static void unlockLandingPoint() {
        if (NHSectorPresents.landingPoint != null) {
            NHSectorPresents.landingPoint.quietUnlock();
        }
    }

    private static void clearPrimaryBaseCoreResources() {
        if (NHSectorPresents.primaryBase == null || NHSectorPresents.primaryBase.sector == null) return;

        var sector = NHSectorPresents.primaryBase.sector;
        if (Vars.state != null && Vars.state.rules != null && Vars.state.rules.sector == sector) {
            Vars.state.rules.defaultTeam.cores().each(core -> core.items.clear());
        }

        sector.info.items.clear();
        sector.saveInfo();
    }

    private static boolean isModTechNode(TechNode node) {
        return node != root && node.content != null && node.content.minfo.mod == NewHorizon.MOD;
    }

    private static boolean isResettableModTechNode(TechNode node) {
        return isModTechNode(node) && node.content != SpecialBlock.coreConflux;
    }

    private static void addProductionNode(ProductionNode productionNode) {
        if (addedProductionContents.contains(productionNode.content)) return;

        addedProductionContents.add(productionNode.content);

        nodeProduce(productionNode.content, () -> {
            for (ProductionNode child : productionNode.children) {
                addProductionNode(child);
            }
        });
    }

    private static void addBlockTechNode(ProductionNode techNode) {
        if (techNode.content == null || addedProductionContents.contains(techNode.content)) return;

        addedProductionContents.add(techNode.content);

        node(techNode.content, getResearchRequirements(techNode), techNode.objectives, () -> {
            for (ProductionNode child : techNode.children) {
                addBlockTechNode(child);
            }
        });
    }

    private static ItemStack[] getResearchRequirements(ProductionNode techNode) {
        if (techNode.requirements != null) return techNode.requirements;

        if (techNode.content instanceof UnitType) {
            ItemStack[] requirements = unitBuildCost.get((UnitType) techNode.content);
            return requirements == null ? ItemStack.empty : requirements;
        }

        if (!(techNode.content instanceof Block)) return ItemStack.empty;

        Block block = (Block) techNode.content;
        if (block.requirements == null || block.requirements.length == 0) return ItemStack.empty;

        ItemStack[] result = new ItemStack[block.requirements.length];

        for (int i = 0; i < block.requirements.length; i++) {
            ItemStack stack = block.requirements[i];
            result[i] = new ItemStack(stack.item, stack.amount * defaultResearchCostMultiplier);
        }

        return result;
    }

    public static final class ProductionNode {
        public final UnlockableContent content;
        public final Seq<ProductionNode> children;
        public final ItemStack[] requirements;
        public final Seq<Objective> objectives;

        private ProductionNode(UnlockableContent content, ItemStack[] requirements, Seq<Objective> objectives, ProductionNode... children) {
            this.content = content;
            this.requirements = requirements;
            this.objectives = objectives;
            this.children = Seq.with(children);
        }

        public static ProductionNode node(UnlockableContent content, ProductionNode... children) {
            return new ProductionNode(content, null, new Seq<>(), children);
        }

        public static ProductionNode node(UnlockableContent content, ItemStack[] requirements, ProductionNode... children) {
            return new ProductionNode(content, requirements, new Seq<>(), children);
        }

        public static ProductionNode node(UnlockableContent content, Seq<Objective> objectives, ProductionNode... children) {
            return new ProductionNode(content, null, objectives, children);
        }
    }

    private static Seq<ProductionNode> buildBlockTechTree() {
        return Seq.with(
                ProductionNode.node(SpecialBlock.coreConflux,
                        ProductionNode.node(NHSectorPresents.landingPoint, Seq.with(new SectorComplete(NHSectorPresents.primaryBase)),
                                ProductionNode.node(NHSectorPresents.relicAccess,
                                        ProductionNode.node(NHSectorPresents.edgeZone,
                                                Seq.with(new SectorComplete(NHSectorPresents.relicAccess)),
                                                ProductionNode.node(NHSectorPresents.crossBranch,
                                                        Seq.with(new SectorComplete(NHSectorPresents.edgeZone)),
                                                        ProductionNode.node(NHSectorPresents.interferedArray,
                                                                Seq.with(new SectorComplete(NHSectorPresents.crossBranch))),
                                                        ProductionNode.node(NHSectorPresents.hollow,
                                                                Seq.with(new SectorComplete(NHSectorPresents.crossBranch)))
                                                )
                                        ),
                                        ProductionNode.node(NHSectorPresents.streamStation,
                                                Seq.with(new SectorComplete(NHSectorPresents.relicAccess)))
                                )
                        ),
                        ProductionNode.node(SpecialBlock.coreArray,
                                ProductionNode.node(SpecialBlock.coreNexus,
                                        ProductionNode.node(SpecialBlock.coreCluster)
                                )
                        ),
                        ProductionNode.node(PowerBlock.photonPanel, ItemStack.with(NHItems.silicar, 30),
                                ProductionNode.node(PowerBlock.fluxNodeMK1,
                                        ProductionNode.node(PowerBlock.fluxNodeMK2),
                                        ProductionNode.node(PowerBlock.fluxNodeLargeMK1,
                                                ProductionNode.node(PowerBlock.fluxNodeLargeMK2)
                                        )
                                ),
                                ProductionNode.node(PowerBlock.neutralizationGenerator,
                                        ProductionNode.node(PowerBlock.hydrazineGenerator,
                                                ProductionNode.node(PowerBlock.fissionReactor,
                                                        ProductionNode.node(PowerBlock.fusionReactor,
                                                                ProductionNode.node(PowerBlock.hyperReactor)
                                                        )
                                                )
                                        )
                                ),
                                ProductionNode.node(PowerBlock.gravityTrapSmall,
                                        ProductionNode.node(PowerBlock.gravityTrap)
                                ),
                                ProductionNode.node(PowerBlock.armorBattery,
                                        ProductionNode.node(PowerBlock.armorBatteryLarge,
                                                ProductionNode.node(PowerBlock.armorBatteryHuge)
                                        )
                                )
                        ),
                        ProductionNode.node(ProductionBlock.interlockingDrill, ItemStack.with(NHItems.silicar, 30),
                                ProductionNode.node(ProductionBlock.sandCracker),
                                ProductionNode.node(ProductionBlock.largeWaterExtractor),
                                ProductionNode.node(ProductionBlock.decoherenceReverser),
                                ProductionNode.node(ProductionBlock.scanCollector,
                                        ProductionNode.node(ProductionBlock.advancedScanCollector),
                                        ProductionNode.node(ProductionBlock.resonanceMiningFacility,
                                                ProductionNode.node(ProductionBlock.beamMiningFacility,
                                                    ProductionNode.node(ProductionBlock.implosionMiningFacility),
                                                    ProductionNode.node(ProductionBlock.liquidRadiator)
                                                )
                                        ),
                                        ProductionNode.node(ProductionBlock.airRadiator)
                                ),
                                ProductionNode.node(CraftingBlock.recrystallizer),
                                ProductionNode.node(ProductionBlock.oilRefiner)
                        ),
                        ProductionNode.node(CraftingBlock.silicarCrusher, ItemStack.with(NHItems.silicar, 30),
                                ProductionNode.node(CraftingBlock.eutecticPurifierGraphite),
                                ProductionNode.node(CraftingBlock.eutecticPurifierSilicon),
                                ProductionNode.node(CraftingBlock.stampingFacility,
                                        ProductionNode.node(CraftingBlock.heavyStampingFacility),
                                        ProductionNode.node(CraftingBlock.multipleRollingMill,
                                                ProductionNode.node(CraftingBlock.mixedRollingMill,
                                                        ProductionNode.node(CraftingBlock.heavyRollingMill)
                                                ),
                                                ProductionNode.node(CraftingBlock.denseFactory,
                                                        ProductionNode.node(CraftingBlock.tandemFactory),
                                                        ProductionNode.node(CraftingBlock.nodexFactory,
                                                                ProductionNode.node(CraftingBlock.hadronCompositeBuilder),
                                                                ProductionNode.node(CraftingBlock.darkEnergyTrap)
                                                        )
                                                ),
                                                ProductionNode.node(CraftingBlock.irayrondFactory,
                                                        ProductionNode.node(CraftingBlock.largeIrayrondFactory),
                                                        ProductionNode.node(CraftingBlock.ancimembraneConcentrator,
                                                                ProductionNode.node(CraftingBlock.hyperProcessor)
                                                        )
                                                )
                                        ),
                                        ProductionNode.node(CraftingBlock.crystallizer,
                                                ProductionNode.node(CraftingBlock.metalOxhydrigenRestructuror)
                                        )
                                ),
                                ProductionNode.node(CraftingBlock.processorManuFactory,
                                        ProductionNode.node(CraftingBlock.processorPrinter),
                                        ProductionNode.node(CraftingBlock.processorEtchingFacility,
                                                ProductionNode.node(CraftingBlock.processorCompactor)
                                        )
                                ),
                                ProductionNode.node(CraftingBlock.plasticator,
                                        ProductionNode.node(CraftingBlock.alloySmelter,
                                                ProductionNode.node(CraftingBlock.surgeSynthesizer)
                                        )
                                ),
                                ProductionNode.node(CraftingBlock.crucibleFoundry,
                                        ProductionNode.node(CraftingBlock.castingFoundry),
                                        ProductionNode.node(CraftingBlock.thoriumTransmuter,
                                                ProductionNode.node(CraftingBlock.fabricRestructuror,
                                                        ProductionNode.node(CraftingBlock.fabricSynthesizer)
                                                ),
                                                ProductionNode.node(CraftingBlock.fusionCoreEnergyFactory,
                                                        ProductionNode.node(CraftingBlock.zetaFactory,
                                                                ProductionNode.node(CraftingBlock.positivePhaseDecayer),
                                                                ProductionNode.node(CraftingBlock.negativePhaseDecayer)
                                                        )
                                                )
                                        )
                                ),
                                ProductionNode.node(CraftingBlock.rectificatior,
                                        ProductionNode.node(CraftingBlock.phaseRectificatior)
                                ),
                                ProductionNode.node(CraftingBlock.subCooler,
                                        ProductionNode.node(CraftingBlock.hyperCooler)
                                ),
                                ProductionNode.node(CraftingBlock.photocatalystFactory,
                                        ProductionNode.node(CraftingBlock.irdryonFluidFactory,
                                                ProductionNode.node(CraftingBlock.irdryonPhaseAscender)
                                        )
                                ),
                                ProductionNode.node(CraftingBlock.particleActivator,
                                        ProductionNode.node(CraftingBlock.plasmaActivator),
                                        ProductionNode.node(CraftingBlock.xenSeparator),
                                        ProductionNode.node(PowerBlock.xenExtractor)
                                ),
                                ProductionNode.node(CraftingBlock.reverseCollapseFacility)
                        ),
                        ProductionNode.node(DistributionBlock.conveyor,
                                ProductionNode.node(DistributionBlock.logisticsRouter,
                                        ProductionNode.node(DistributionBlock.logisticsJunction),
                                        ProductionNode.node(DistributionBlock.logisticsDirectionalRouter,
                                                ProductionNode.node(DistributionBlock.logisticsDirectionalMerger),
                                                ProductionNode.node(DistributionBlock.logisticsDirectionalOverflowGate,
                                                        ProductionNode.node(DistributionBlock.logisticsDirectionalUnderflowGate)
                                                )
                                        ),
                                        ProductionNode.node(DistributionBlock.logisticsOmniOverflowGate,
                                                ProductionNode.node(DistributionBlock.logisticsOmniUnderflowGate),
                                                ProductionNode.node(DistributionBlock.logisticsOmniSorter,
                                                        ProductionNode.node(DistributionBlock.logisticsOmniBlocker)
                                                )
                                        )
                                ),
                                ProductionNode.node(DistributionBlock.conveyorBridge,
                                        ProductionNode.node(DistributionBlock.conveyorBridgeExtend)
                                ),
                                ProductionNode.node(DistributionBlock.conveyorUnloader,
                                        ProductionNode.node(DistributionBlock.conveyorUnloaderFast)
                                ),
                                ProductionNode.node(DistributionBlock.omniUnloader,
                                        ProductionNode.node(DistributionBlock.rapidUnloader)
                                ),
                                ProductionNode.node(DistributionBlock.stackRail,
                                        ProductionNode.node(DistributionBlock.steadyStackRail),
                                        ProductionNode.node(DistributionBlock.lightStackLoader,
                                                ProductionNode.node(DistributionBlock.heavyStackLoader)
                                        )
                                ),
                                ProductionNode.node(DistributionBlock.multiRouter,
                                        ProductionNode.node(DistributionBlock.multiJunction,
                                                ProductionNode.node(DistributionBlock.multiArmorConveyor)
                                        )
                                )
                        ),
                        ProductionNode.node(DistributionBlock.conduit,
                                ProductionNode.node(DistributionBlock.conduitJunction),
                                ProductionNode.node(DistributionBlock.conduitRouter),
                                ProductionNode.node(DistributionBlock.liquidBridge,
                                        ProductionNode.node(DistributionBlock.liquidBridgeExtend)
                                ),
                                ProductionNode.node(DistributionBlock.liquidUnloader),
                                ProductionNode.node(LiquidBlock.streamExtractor,
                                        ProductionNode.node(LiquidBlock.streamReceiver),
                                        ProductionNode.node(LiquidBlock.streamRepeater,
                                                ProductionNode.node(LiquidBlock.streamRedirector),
                                                ProductionNode.node(LiquidBlock.streamSplitter)
                                        )
                                ),
                                ProductionNode.node(LiquidBlock.turboPumpSmall,
                                        ProductionNode.node(LiquidBlock.turboPump)
                                ),
                        ProductionNode.node(LiquidBlock.standardLiquidStorage,
                                        ProductionNode.node(LiquidBlock.heavyLiquidStorage)
                                )
                        ),
                        ProductionNode.node(DefenseBlock.insulatedWall,
                                ProductionNode.node(DefenseBlock.heavyDefenceWall,
                                        ProductionNode.node(DefenseBlock.heavyDefenceWallLarge),
                                        ProductionNode.node(DefenseBlock.heavyDefenceDoor,
                                                ProductionNode.node(DefenseBlock.heavyDefenceDoorLarge)
                                        ),
                                        ProductionNode.node(DefenseBlock.setonWall,
                                                ProductionNode.node(DefenseBlock.setonWallLarge,
                                                        ProductionNode.node(DefenseBlock.chargeWall,
                                                                ProductionNode.node(DefenseBlock.chargeWallLarge)
                                                        )
                                                )
                                        )
                                ),
                                ProductionNode.node(DefenseBlock.fireExtinguisher,
                                        ProductionNode.node(DefenseBlock.blaster)
                                )
                        ),
                        ProductionNode.node(DefenseBlock.titaniumWall,
                                ProductionNode.node(DefenseBlock.presstaniumWall,
                                        ProductionNode.node(DefenseBlock.refactoringMultiWall,
                                                ProductionNode.node(DefenseBlock.setonPhasedWall,
                                                        ProductionNode.node(DefenseBlock.shapedWall,
                                                                ProductionNode.node(DefenseBlock.ancientLaserWall)
                                                        )
                                                )
                                        )
                                ),
                                ProductionNode.node(DefenseBlock.standardRegenProjector,
                                        ProductionNode.node(DefenseBlock.heavyRegenProjector)
                                ),
                                ProductionNode.node(DefenseBlock.standardForceProjector,
                                        ProductionNode.node(DefenseBlock.largeShieldGenerator,
                                                ProductionNode.node(DefenseBlock.riftShield),
                                                ProductionNode.node(DefenseBlock.plasmaMembrane)
                                        )
                                )
                        ),
                        ProductionNode.node(TurretBlock.thermo,
                                ProductionNode.node(TurretBlock.beam,
                                        ProductionNode.node(TurretBlock.argmot,
                                                ProductionNode.node(TurretBlock.gravity,
                                                        ProductionNode.node(TurretBlock.antiBulletTurret,
                                                                ProductionNode.node(TurretBlock.webber)
                                                        )
                                                ),
                                                ProductionNode.node(TurretBlock.concentration,
                                                        ProductionNode.node(TurretBlock.atomSeparator),
                                                        ProductionNode.node(TurretBlock.prism)
                                                ),
                                                ProductionNode.node(TurretBlock.railGun,
                                                        ProductionNode.node(TurretBlock.electro)
                                                )
                                        )
                                ),
                                ProductionNode.node(TurretBlock.pulse,
                                        ProductionNode.node(TurretBlock.slavio,
                                                ProductionNode.node(TurretBlock.vortex)
                                        ),
                                        ProductionNode.node(TurretBlock.multipleLauncher,
                                                ProductionNode.node(TurretBlock.bombard),
                                                ProductionNode.node(TurretBlock.hive),
                                                ProductionNode.node(DefenseBlock.bombLauncher,
                                                        ProductionNode.node(DefenseBlock.airRaider)
                                                )
                                        ),
                                        ProductionNode.node(TurretBlock.synchro,
                                                ProductionNode.node(TurretBlock.bloodStar,
                                                        ProductionNode.node(TurretBlock.executor,
                                                                ProductionNode.node(TurretBlock.endOfEra,
                                                                        ProductionNode.node(TurretBlock.eternity)
                                                                )
                                                        )
                                                )
                                        )
                                ),
                                ProductionNode.node(DefenseBlock.laserWall)
                        ),
                        ProductionNode.node(TurretBlock.interferon,
                                ProductionNode.node(TurretBlock.antibody),
                                ProductionNode.node(TurretBlock.dendrite)
                        ),
                        ProductionNode.node(SpecialBlock.standardStorage,
                                ProductionNode.node(SpecialBlock.heavyStorage,
                                        ProductionNode.node(SpecialBlock.remoteStorage,
                                                ProductionNode.node(SpecialBlock.accumulatingStorage)
                                        )
                                ),
                                ProductionNode.node(SpecialBlock.juniorModuleBeacon,
                                        ProductionNode.node(SpecialBlock.seniorModuleBeacon)
                                )
                        ),
                        ProductionNode.node(LogicBlock.iconDisplay,
                                ProductionNode.node(LogicBlock.iconDisplaySmall),
                                ProductionNode.node(LogicBlock.characterDisplay,
                                        ProductionNode.node(LogicBlock.characterDisplaySmall)
                                )
                        ),
                        ProductionNode.node(UnitBlock.jumpGateBasic,
                                ProductionNode.node(UnitBlock.jumpGatePrimary,
                                        ProductionNode.node(UnitBlock.jumpGateStandard,
                                                ProductionNode.node(UnitBlock.jumpGateHyper)
                                        )
                                )
                        ),
                        ProductionNode.node(GroundUnitTypes.origin,
                                ProductionNode.node(GroundUnitTypes.thynomo,
                                        ProductionNode.node(GroundUnitTypes.aliotiat,
                                                ProductionNode.node(GroundUnitTypes.tarlidor,
                                                        ProductionNode.node(GroundUnitTypes.annihilation,
                                                                ProductionNode.node(GroundUnitTypes.sin)
                                                        )
                                                )
                                        )
                                )
                        ),
                        ProductionNode.node(AirUnitTypes.sharp,
                                ProductionNode.node(AirUnitTypes.branch,
                                        ProductionNode.node(AirUnitTypes.warper,
                                                ProductionNode.node(AirUnitTypes.striker,
                                                        ProductionNode.node(AirUnitTypes.longinus,
                                                                ProductionNode.node(AirUnitTypes.hurricane)
                                                        )
                                                ),
                                                ProductionNode.node(AirUnitTypes.naxos,
                                                        ProductionNode.node(AirUnitTypes.destruction)
                                                )
                                        )
                                )
                        ),
                        ProductionNode.node(NavyUnitTypes.relay,
                                ProductionNode.node(NavyUnitTypes.ghost,
                                        ProductionNode.node(NavyUnitTypes.zarkov,
                                                ProductionNode.node(NavyUnitTypes.declining)
                                        )
                                )
                        ),
                        ProductionNode.node(AncientUnitTypes.histone,
                                ProductionNode.node(AncientUnitTypes.restrictionEnzyme,
                                        ProductionNode.node(AncientUnitTypes.lymph,
                                                ProductionNode.node(AncientUnitTypes.laugra)
                                        ),
                                        ProductionNode.node(AncientUnitTypes.macrophage,
                                                ProductionNode.node(AirUnitTypes.guardian),
                                                ProductionNode.node(AncientUnitTypes.pester)
                                        )
                                )
                        ),
                        ProductionNode.node(AirUnitTypes.assaulter,
                                ProductionNode.node(AirUnitTypes.apparition,
                                        ProductionNode.node(AirUnitTypes.anvil,
                                                ProductionNode.node(AirUnitTypes.collapser)
                                        )
                                )
                        ),
                        ProductionNode.node(AirUnitTypes.rhino,
                                ProductionNode.node(AirUnitTypes.gather,
                                        ProductionNode.node(AirUnitTypes.saviour)
                                )
                        ),

                        ProductionNode.node(UnitBlock.hyperspaceWarper)
                )
        );
    }

    private static Seq<ProductionNode> buildItemProductionTree() {
        return Seq.with(
                ProductionNode.node(NHItems.silicar,
                        ProductionNode.node(NHItems.hardLight),
                        ProductionNode.node(NHItems.graphite,
                                ProductionNode.node(NHItems.presstanium,
                                        ProductionNode.node(NHItems.multipleSteel,
                                                ProductionNode.node(NHItems.setonAlloy,
                                                        ProductionNode.node(NHItems.nodexPlate,
                                                                ProductionNode.node(NHItems.hadronicomp),
                                                                ProductionNode.node(NHItems.darkEnergy)
                                                        )
                                                ),
                                                ProductionNode.node(NHItems.irayrondPanel,
                                                        ProductionNode.node(NHItems.ancimembrane,
                                                                ProductionNode.node(NHItems.hyperProcessor)
                                                        )
                                                )
                                        ),
                                        ProductionNode.node(NHItems.metalOxhydrigen)
                                )
                        ),
                        ProductionNode.node(Items.titanium,
                                ProductionNode.node(NHItems.plastanium,
                                        ProductionNode.node(NHItems.surgeAlloy)
                                )
                        ),
                        ProductionNode.node(NHItems.silicon,
                                ProductionNode.node(NHItems.juniorProcessor,
                                        ProductionNode.node(NHItems.seniorProcessor)
                                )
                        ),
                        ProductionNode.node(Items.tungsten,
                                ProductionNode.node(Items.carbide),
                                ProductionNode.node(Items.thorium,
                                        ProductionNode.node(Items.fissileMatter,
                                                ProductionNode.node(NHItems.thermoCoreNegative)
                                        ),
                                        ProductionNode.node(NHItems.fusionEnergy,
                                                ProductionNode.node(NHItems.thermoCorePositive)
                                        ),
                                        ProductionNode.node(Items.phaseFabric,
                                                ProductionNode.node(NHItems.zeta)
                                        )
                                )
                        )
                )
        );
    }

    private static Seq<ProductionNode> buildLiquidProductionTree() {
        return Seq.with(
                ProductionNode.node(NHLiquids.ammonia,
                        ProductionNode.node(NHLiquids.hydrazine,
                                ProductionNode.node(NHLiquids.irdryonFluid)
                        ),
                        ProductionNode.node(NHLiquids.xenFluid,
                                ProductionNode.node(NHLiquids.neutron),
                                ProductionNode.node(NHLiquids.proton)
                        ),
                        ProductionNode.node(NHLiquids.quantumLiquid,
                                ProductionNode.node(NHLiquids.antiMatter)
                        ),
                        ProductionNode.node(NHLiquids.cryofluid)
                )
        );
    }

    private static Seq<ProductionNode> buildParticleStreamProductionTree() {
        return Seq.with(
                ProductionNode.node(NHParticleStreams.particle,
                        ProductionNode.node(NHParticleStreams.zetaPositive,
                                ProductionNode.node(NHParticleStreams.zetaNegative)
                        )
                )
        );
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
