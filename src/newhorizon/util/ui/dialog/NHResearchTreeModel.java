package newhorizon.util.ui.dialog;

import arc.Core;
import arc.struct.ObjectMap;
import arc.struct.ObjectSet;
import arc.struct.Seq;
import mindustry.content.TechTree.TechNode;
import mindustry.ctype.UnlockableContent;
import mindustry.type.*;
import mindustry.world.Block;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.consumers.Consume;
import mindustry.world.consumers.ConsumeItems;
import mindustry.world.consumers.ConsumeLiquid;
import mindustry.world.consumers.ConsumeLiquids;
import newhorizon.content.NHItems;
import newhorizon.content.blocks.CraftingBlock;
import newhorizon.expand.block.production.factory.MultiBlockCrafter;
import newhorizon.expand.block.production.factory.RecipeGenericCrafter;
import newhorizon.expand.block.special.JumpGate;
import newhorizon.expand.logic.ThreatLevel;

public final class NHResearchTreeModel {
    public static final String MATERIALS = NHTechDisplayData.MATERIALS;
    public static final String FLUIDS = NHTechDisplayData.FLUIDS;
    public static final String MINING = NHTechDisplayData.MINING;
    public static final String LOGISTICS = NHTechDisplayData.LOGISTICS;
    public static final String POWER = NHTechDisplayData.POWER;
    public static final String FABRICATION = NHTechDisplayData.FABRICATION;
    public static final String COMBAT = NHTechDisplayData.COMBAT;
    public static final String SYSTEMS = NHTechDisplayData.SYSTEMS;
    public static final String MAPS = NHTechDisplayData.MAPS;

    private NHResearchTreeModel() {
    }

    public static Model build(TechNode root) {
        Model model = new Model();
        if (root == null) return model;

        NHTechDisplayData.ensureLoaded();

        ObjectMap<UnlockableContent, Integer> depths = new ObjectMap<>();
        root.each(node -> {
            if (node.content != null) depths.put(node.content, node.depth);
        });

        root.each(node -> {
            if (node == root || node.content == null) return;

            Block parent = nearestBlock(node.parent);
            Assignment assignment = classify(node.content, parent, node.depth, depths);
            NHTechDisplayData.Group displayGroup = NHTechDisplayData.group(node.content);
            if (displayGroup != null) {
                assignment = new Assignment(displayGroup.category, displayGroup.key, assignment.threat);
                model.addGroup(new Group(displayGroup.key, displayGroup.category,
                        Core.bundle.get(displayGroup.titleKey), displayGroup.icon, displayGroup.order));
            } else {
                model.addGroup(groupFor(node.content, parent, assignment));
            }
            model.assign(node.content, assignment);
        });

        return model;
    }

    private static Block nearestBlock(TechNode node) {
        while (node != null) {
            if (node.content instanceof Block block) return block;
            node = node.parent;
        }
        return null;
    }

    private static Assignment classify(UnlockableContent content, Block parent, int depth,
                                       ObjectMap<UnlockableContent, Integer> depths) {
        if (content instanceof UnitType unit) {
            return new Assignment(COMBAT, unitGroup(parent), unitThreat(parent, unit, depths));
        }
        if (!(content instanceof Block block)) return fallback(content, depth, depths);
        if (block == CraftingBlock.eutecticPurifierGraphite || block == CraftingBlock.eutecticPurifierSilicon) {
            return new Assignment(FABRICATION, "factory-" + NHItems.silicar.name, blockThreat(block, depths));
        }
        if (block == CraftingBlock.processorCompactor) {
            return new Assignment(FABRICATION, "factory-" + NHItems.seniorProcessor.name, blockThreat(block, depths));
        }
        String category;
        String group;
        switch (block.category) {
            case turret, defense, units -> {
                category = COMBAT;
                group = block.category == mindustry.type.Category.turret ? "combat-turrets"
                        : block.category == mindustry.type.Category.units ? "combat-unit-production" : "combat-defense";
            }
            case distribution -> {
                category = LOGISTICS;
                group = logisticsGroup(block);
            }
            case power -> { category = POWER; group = "power"; }
            case liquid -> {
                category = FLUIDS;
                group = liquidLogisticsGroup(block);
            }
            case crafting, production -> {
                if (isMiningBlock(block)) {
                    category = MINING;
                    group = "mining";
                } else {
                    UnlockableContent output = firstOutput(block);
                    if (output instanceof Liquid) {
                        category = FLUIDS;
                        group = "fluid-factory-" + output.name;
                    } else if (output != null) {
                        category = FABRICATION;
                        group = "factory-" + output.name;
                    } else {
                        category = FABRICATION;
                        group = "fabrication";
                    }
                }
            }
            default -> { category = SYSTEMS; group = "systems"; }
        }
        return new Assignment(category, group, blockThreat(block, depths));
    }

    private static Group groupFor(UnlockableContent content, Block parent, Assignment assignment) {
        String key = assignment.groupKey;
        String asset = null;
        if (key.equals("mining")) asset = "mine-tungsten-node";
        else if (key.startsWith("logistics-")) {
            asset = key;
        }
        else if (key.equals("power")) asset = "power-production-node";
        else if (key.startsWith("liquid-logistics-")) {
            asset = key;
        }
        else if (key.startsWith("unit-gate-")) {
            asset = key.substring("unit-gate-".length()) + "-jump-gate";
        } else if (key.startsWith("fluid-factory-")) {
            asset = content instanceof Block ? "liquid-logistics-" + resourceTier((Block) content, new ObjectMap<>()) : "liquid-logistics-2";
        } else if (key.startsWith("factory-")) {
            asset = processAsset(key.substring("factory-".length()));
        }
        return new Group(key, assignment.category, groupTitle(key, content), asset, 1000);
    }

    private static String logisticsGroup(Block block) {
        if (hasMultipleSteel(block)) return "logistics-3";
        String prefix = block.name.contains("extend") ? "logistics-extend-" : "logistics-";
        return prefix + resourceTier(block, new ObjectMap<>());
    }

    private static String liquidLogisticsGroup(Block block) {
        if (hasMultipleSteel(block)) return "liquid-logistics-3";
        String prefix = block.name.contains("extend") ? "liquid-logistics-extend-" : "liquid-logistics-";
        return prefix + resourceTier(block, new ObjectMap<>());
    }

    private static boolean hasMultipleSteel(Block block) {
        if (block.requirements == null) return false;
        for (ItemStack stack : block.requirements) {
            if (stack.item == NHItems.multipleSteel) return true;
        }
        return false;
    }

    private static String groupTitle(String key, UnlockableContent content) {
        if (key.equals("materials")) return Core.bundle.get("nh.research.group.materials");
        if (key.equals("liquids")) return Core.bundle.get("nh.research.group.liquids");
        if (key.equals("mining")) return Core.bundle.get("nh.research.group.mining");
        if (key.equals("power")) return Core.bundle.get("nh.research.group.power");
        if (key.equals("fabrication")) return Core.bundle.get("nh.research.group.fabrication");
        if (key.equals("combat-turrets")) return Core.bundle.get("nh.research.group.combat-turrets");
        if (key.equals("combat-defense")) return Core.bundle.get("nh.research.group.combat-defense");
        if (key.equals("combat-unit-production")) return Core.bundle.get("nh.research.group.combat-unit-production");
        if (key.equals("systems")) return Core.bundle.get("nh.research.group.systems");
        if (key.equals("maps")) return Core.bundle.get("nh.research.group.maps");
        if (key.startsWith("logistics-extend-")) {
            return Core.bundle.format("nh.research.group.logistics-extension", key.substring("logistics-extend-".length()));
        }
        if (key.startsWith("logistics-")) {
            return Core.bundle.format("nh.research.group.logistics", key.substring("logistics-".length()));
        }
        if (key.startsWith("liquid-logistics-extend-")) {
            return Core.bundle.format("nh.research.group.liquid-logistics-extension", key.substring("liquid-logistics-extend-".length()));
        }
        if (key.startsWith("liquid-logistics-")) {
            return Core.bundle.format("nh.research.group.liquid-logistics", key.substring("liquid-logistics-".length()));
        }
        if (key.startsWith("unit-gate-")) {
            String tier = key.substring("unit-gate-".length());
            return Core.bundle.get("nh.research.group.unit-gate." + tier, Core.bundle.format("nh.research.group.unit-gate", tier));
        }
        if (key.startsWith("fluid-factory-")) {
            UnlockableContent output = content instanceof Block ? firstOutput((Block) content) : null;
            String name = output == null ? key.substring("fluid-factory-".length()) : output.localizedName;
            return Core.bundle.format("nh.research.group.liquid-factory", name);
        }
        if (key.startsWith("factory-")) {
            UnlockableContent output = content instanceof Block ? firstOutput((Block) content) : null;
            String name = output == null ? key.substring("factory-".length()) : output.localizedName;
            return Core.bundle.format("nh.research.group.factory", name);
        }
        return content == null ? key : content.localizedName;
    }
    private static String processAsset(String name) {
        return switch (name) {
            case "processor-junior" -> "process-processor-junior-node";
            case "processor-senior" -> "process-processor-senior-node";
            case "processor-hyper" -> "process-processor-hyper-node";
            case "presstanium" -> "process-presstanium-node";
            case "multiple-steel" -> "process-multiple-steel-node";
            case "seton-alloy" -> "process-seton-alloy-node";
            case "nodex-plate" -> "process-nodex-plate-node";
            case "hadronicomp" -> "process-hadronicomp-node";
            case "dark-energy" -> "process-dark-energy-node";
            case "irayrond-panel" -> "process-irayrond-panel-node";
            case "ancimembrane" -> "process-ancimembrane-node";
            case "metal-oxhydrigen" -> "process-metal-oxhydrigen-node";
            case "phase-fabric" -> "process-phase-fabric-node";
            case "surge-alloy" -> "process-surge-alloy-node";
            case "thermo-core-positive" -> "process-thermo-core-positive-node";
            case "thermo-core-negative" -> "process-thermo-core-negative-node";
            case "fusion-core-energy" -> "process-fusion-core-energy-node";
            case "zeta" -> "process-zeta-node";
            default -> null;
        };
    }

    private static Assignment fallback(UnlockableContent content, int depth,
                                       ObjectMap<UnlockableContent, Integer> depths) {
        if (content instanceof SectorPreset) return new Assignment(MAPS, "maps", 0);
        if (content instanceof Item item) return new Assignment(MATERIALS, "materials", itemThreat(item, depth));
        if (content instanceof Liquid) return new Assignment(FLUIDS, "liquids", liquidThreat(depth));
        if (content instanceof UnitType) return new Assignment(COMBAT, "combat-unit-production", 0);
        if (content instanceof Block block) return new Assignment(SYSTEMS, "systems", blockThreat(block, depths));
        return new Assignment(SYSTEMS, "systems", 0);
    }

    private static String unitGroup(Block parent) {
        if (parent == null) return "combat-unit-production";
        String name = parent.name;
        if (name.contains("basic")) return "unit-gate-basic";
        if (name.contains("primary")) return "unit-gate-primary";
        if (name.contains("standard")) return "unit-gate-standard";
        if (name.contains("hyper")) return "unit-gate-hyper";
        return "combat-unit-production";
    }

    private static boolean isMiningBlock(Block block) {
        String type = block.getClass().getName();
        String name = block.name;
        return type.contains("Drill") || type.contains("OreCollector") || type.contains("Radiator")
                || name.contains("drill") || name.contains("collector") || name.contains("extractor")
                || name.contains("mining") || name.contains("radiator");
    }

    private static UnlockableContent firstOutput(Block block) {
        if (block instanceof RecipeGenericCrafter crafter) {
            for (newhorizon.expand.type.Recipe recipe : crafter.recipes) {
                if (!recipe.outputItem.isEmpty()) return recipe.outputItem.first().item;
                if (!recipe.outputLiquid.isEmpty()) return recipe.outputLiquid.first().liquid;
            }
        }
        if (block instanceof MultiBlockCrafter crafter) {
            if (crafter.outputItems != null && crafter.outputItems.length > 0) return crafter.outputItems[0].item;
            if (crafter.outputItem != null) return crafter.outputItem.item;
            if (crafter.outputLiquids != null && crafter.outputLiquids.length > 0) return crafter.outputLiquids[0].liquid;
            if (crafter.outputLiquid != null) return crafter.outputLiquid.liquid;
        }
        if (block instanceof GenericCrafter crafter) {
            if (crafter.outputItems != null && crafter.outputItems.length > 0) return crafter.outputItems[0].item;
            if (crafter.outputItem != null) return crafter.outputItem.item;
            if (crafter.outputLiquids != null && crafter.outputLiquids.length > 0) return crafter.outputLiquids[0].liquid;
            if (crafter.outputLiquid != null) return crafter.outputLiquid.liquid;
        }
        return null;
    }

    private static int resourceTier(Block block, ObjectMap<UnlockableContent, Integer> depths) {
        int maxThreat = 0;
        if (block.requirements != null) {
            for (ItemStack stack : block.requirements) {
                maxThreat = Math.max(maxThreat, itemThreat(stack.item, depth(depths, stack.item)));
            }
        }
        if (block.consumers != null) {
            for (Consume consume : block.consumers) {
                if (consume instanceof ConsumeItems) {
                    ItemStack[] stacks = ((ConsumeItems) consume).items;
                    if (stacks != null) for (ItemStack stack : stacks) {
                        maxThreat = Math.max(maxThreat, itemThreat(stack.item, depth(depths, stack.item)));
                    }
                } else if (consume instanceof ConsumeLiquid) {
                    Liquid liquid = ((ConsumeLiquid) consume).liquid;
                    maxThreat = Math.max(maxThreat, liquidThreat(depth(depths, liquid)));
                } else if (consume instanceof ConsumeLiquids) {
                    LiquidStack[] stacks = ((ConsumeLiquids) consume).liquids;
                    if (stacks != null) for (LiquidStack stack : stacks) {
                        maxThreat = Math.max(maxThreat, liquidThreat(depth(depths, stack.liquid)));
                    }
                }
            }
        }
        if (block instanceof RecipeGenericCrafter crafter) {
            for (newhorizon.expand.type.Recipe recipe : crafter.recipes) {
                for (ItemStack stack : recipe.inputItem) {
                    maxThreat = Math.max(maxThreat, itemThreat(stack.item, depth(depths, stack.item)));
                }
                for (LiquidStack stack : recipe.inputLiquid) {
                    maxThreat = Math.max(maxThreat, liquidThreat(depth(depths, stack.liquid)));
                }
            }
        }
        if (maxThreat >= 9) return 3;
        if (maxThreat >= 4) return 2;
        return 1;
    }

    private static int blockThreat(Block block, ObjectMap<UnlockableContent, Integer> depths) {
        int result = 0;
        if (block.requirements != null) {
            for (ItemStack stack : block.requirements) {
                result = Math.max(result, itemThreat(stack.item, depth(depths, stack.item)));
            }
        }
        if (block.consumers != null) {
            for (Consume consume : block.consumers) {
                if (consume instanceof ConsumeItems) {
                    ItemStack[] stacks = ((ConsumeItems) consume).items;
                    if (stacks != null) for (ItemStack stack : stacks) {
                        result = Math.max(result, itemThreat(stack.item, depth(depths, stack.item)));
                    }
                } else if (consume instanceof ConsumeLiquid) {
                    result = Math.max(result, liquidThreat(depth(depths, ((ConsumeLiquid) consume).liquid)));
                } else if (consume instanceof ConsumeLiquids) {
                    LiquidStack[] stacks = ((ConsumeLiquids) consume).liquids;
                    if (stacks != null) for (LiquidStack stack : stacks) {
                        result = Math.max(result, liquidThreat(depth(depths, stack.liquid)));
                    }
                }
            }
        }
        if (block instanceof RecipeGenericCrafter crafter) {
            for (newhorizon.expand.type.Recipe recipe : crafter.recipes) {
                for (ItemStack stack : recipe.inputItem) {
                    result = Math.max(result, itemThreat(stack.item, depth(depths, stack.item)));
                }
                for (LiquidStack stack : recipe.inputLiquid) {
                    result = Math.max(result, liquidThreat(depth(depths, stack.liquid)));
                }
            }
        }
        return result;
    }

    private static int unitThreat(Block parent, UnitType unit, ObjectMap<UnlockableContent, Integer> depths) {
        int result = parent == null ? 0 : blockThreat(parent, depths);
        if (parent instanceof JumpGate gate) {
            for (JumpGate.UnitRecipe recipe : gate.recipeList) {
                if (recipe.unitType != unit || recipe.recipe == null) continue;
                for (ItemStack stack : recipe.recipe.inputItem) {
                    result = Math.max(result, itemThreat(stack.item, depth(depths, stack.item)));
                }
                for (LiquidStack stack : recipe.recipe.inputLiquid) {
                    result = Math.max(result, liquidThreat(depth(depths, stack.liquid)));
                }
            }
        }
        return result;
    }

    private static int itemThreat(Item item, int depth) {
        return Math.max(ThreatLevel.getItemThreat(item), Math.max(0, depth));
    }

    private static int liquidThreat(int depth) {
        return Math.max(0, depth) + 1;
    }

    private static int depth(ObjectMap<UnlockableContent, Integer> depths, UnlockableContent content) {
        return depths.get(content, 0);
    }

    public static final class Model {
        public final ObjectMap<UnlockableContent, Assignment> assignments = new ObjectMap<>();
        public final Seq<Group> groups = new Seq<>();
        private final ObjectSet<String> groupKeys = new ObjectSet<>();

        private void assign(UnlockableContent content, Assignment assignment) {
            assignments.put(content, assignment);
        }

        private void addGroup(Group group) {
            if (group != null && groupKeys.add(group.key)) groups.add(group);
        }

        public Assignment assignment(UnlockableContent content) {
            return assignments.get(content);
        }
    }

    public static final class Assignment {
        public final String category;
        public final String groupKey;
        public final int threat;

        private Assignment(String category, String groupKey, int threat) {
            this.category = category;
            this.groupKey = groupKey;
            this.threat = threat;
        }
    }

    public static final class Group {
        public final String key;
        public final String category;
        public final String title;
        public final String asset;
        public final int order;

        private Group(String key, String category, String title, String asset) {
            this(key, category, title, asset, 1000);
        }

        private Group(String key, String category, String title, String asset, int order) {
            this.key = key;
            this.category = category;
            this.title = title;
            this.asset = asset;
            this.order = order;
        }
    }
}
