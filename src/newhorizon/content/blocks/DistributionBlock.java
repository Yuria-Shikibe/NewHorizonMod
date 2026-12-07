package newhorizon.content.blocks;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import arc.util.Eachable;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.content.Items;
import mindustry.entities.units.BuildPlan;
import mindustry.type.Category;
import mindustry.world.Block;
import mindustry.world.blocks.distribution.Conveyor;
import mindustry.world.blocks.distribution.OverflowDuct;
import mindustry.world.blocks.distribution.OverflowGate;
import mindustry.world.blocks.distribution.Router;
import mindustry.world.blocks.liquid.LiquidJunction;
import mindustry.world.blocks.liquid.LiquidRouter;
import mindustry.world.blocks.sandbox.ItemSource;
import mindustry.world.meta.BuildVisibility;
import newhorizon.NewHorizon;
import newhorizon.content.NHContent;
import newhorizon.content.NHItems;
import newhorizon.expand.block.distribution.delivery.CargoDeliveryDeposit;
import newhorizon.expand.block.distribution.delivery.CargoDeliveryNode;
import newhorizon.expand.block.distribution.delivery.CargoDeliveryPlatform;
import newhorizon.expand.block.distribution.item.AdaptConveyor;
import newhorizon.expand.block.distribution.item.AdaptStackConveyor;
import newhorizon.expand.block.distribution.item.logistics.*;
import newhorizon.expand.block.distribution.liquid.AdaptConduit;
import newhorizon.expand.block.distribution.liquid.AdaptLiquidBridge;
import newhorizon.expand.block.distribution.liquid.AdaptLiquidDirectionalUnloader;
import newhorizon.expand.block.distribution.platform.FloatArmoredConveyor;
import newhorizon.expand.block.distribution.platform.FloatMultiJunction;
import newhorizon.expand.block.distribution.platform.FloatMultiRouter;

import static mindustry.Vars.content;
import static mindustry.type.ItemStack.with;

public class DistributionBlock {
    public static Block
            multiRouter, multiJunction, multiArmorConveyor,

            conveyor, conduit, stackRail, steadyStackRail, lightStackLoader, heavyStackLoader,

            logisticsRouter, logisticsJunction,
            logisticsDirectionalRouter, logisticsDirectionalMerger,
            logisticsDirectionalOverflowGate, logisticsDirectionalUnderflowGate,
            logisticsOmniOverflowGate, logisticsOmniUnderflowGate,
            logisticsOmniSorter, logisticsOmniBlocker,
            conveyorBridge, conveyorBridgeExtend, conveyorUnloader, conveyorUnloaderFast, omniUnloader, rapidUnloader,
            conduitJunction, conduitRouter, liquidBridge, liquidBridgeExtend, liquidUnloader,
            cargoDeliveryPlatform, cargoDeliveryNode, cargoDeliveryDeposit,
            reinForcedItemSource;

    public static void load() {
        multiRouter = new FloatMultiRouter("multi-router") {{
            size = 1;
            health = 560;
            speed = 2f;

            requirements(Category.distribution, with(NHItems.multipleSteel, 5, NHItems.juniorProcessor, 2));
        }};

        multiJunction = new FloatMultiJunction("multi-junction") {{
            size = 1;
            health = 560;
            speed = 12f;
            capacity = 12;

            requirements(Category.distribution, with(NHItems.multipleSteel, 5, NHItems.juniorProcessor, 2));
        }};
        multiArmorConveyor = new FloatArmoredConveyor("multi-armor-conveyor") {{
            requirements(Category.distribution, with(NHItems.zeta, 2, NHItems.multipleSteel, 2, Items.thorium, 1));
            speed = 0.12f;
            displayedSpeed = 18f;
            health = 800;
            armor = 5;
            junctionReplacement = multiJunction;
        }};
        conveyor = new AdaptConveyor("hard-light-rail") {{
            requirements(Category.distribution, with(
                    NHItems.hardLight, 1
            ));
            buildVisibility = BuildVisibility.shown;

            health = 300;
            speed = 0.115f;
            displayedSpeed = 15f;

            placeableLiquid = true;
            drawTeamOverlay = false;
        }};

        stackRail = new AdaptStackConveyor("stack-rail") {{
            requirements(Category.distribution, with(NHItems.hardLight, 1, NHItems.presstanium, 1, NHItems.juniorProcessor, 1));
            health = 300;
            speed = 6f / 60f;
            canOverdrive = false;
            placeableLiquid = true;
        }};

        steadyStackRail = new AdaptStackConveyor("steady-stack-rail") {{
            requirements(Category.distribution, with(NHItems.hardLight, 10, NHItems.multipleSteel, 1, NHItems.seniorProcessor, 1));
            health = 600;
            speed = 18f / 60f;
            canOverdrive = false;
            placeableLiquid = true;
        }};

        lightStackLoader = new AdaptStackConveyor("light-stack-loader") {{
            requirements(Category.distribution, with(NHItems.hardLight, 5, NHItems.presstanium, 10, NHItems.juniorProcessor, 10));
            health = 300;
            speed = 6f / 60f;
            itemCapacity = 15;
            onlyCarry = false;
            canOverdrive = false;
            placeableLiquid = true;
        }};

        heavyStackLoader = new AdaptStackConveyor("heavy-stack-loader") {{
            requirements(Category.distribution, with(NHItems.hardLight, 10, NHItems.multipleSteel, 10, NHItems.seniorProcessor, 10));
            health = 600;
            speed = 6f / 60f;
            itemCapacity = 60;
            onlyCarry = false;
            canOverdrive = false;
            placeableLiquid = true;
        }};

        conveyorBridge = new AdaptItemBridge("logistics-bridge") {{
            requirements(Category.distribution, with(NHItems.hardLight, 5, Items.silicon, 4));
            buildVisibility = BuildVisibility.shown;

            hasPower = false;
            range = 6;
            health = 300;

            placeableLiquid = true;
        }};

        conveyorBridgeExtend = new AdaptItemBridge("logistics-extend-bridge") {{
            requirements(Category.distribution, with(NHItems.hardLight, 10, NHItems.multipleSteel, 5));
            buildVisibility = BuildVisibility.shown;

            hasPower = false;
            range = 12;
            health = 600;

            placeableLiquid = true;
        }};

        logisticsRouter = new Router("logistics-router") {{
            requirements(Category.distribution, with(
                    NHItems.hardLight, 1
            ));

            buildVisibility = BuildVisibility.shown;

            health = 300;
            speed = 3;

            placeableLiquid = true;
            squareSprite = false;
        }};

        logisticsJunction = new AdaptJunction("logistics-junction") {{
            requirements(Category.distribution, with(
                    NHItems.hardLight, 1
            ));
            buildVisibility = BuildVisibility.shown;

            health = 300;
            speed = 3;
            capacity = 1;

            placeableLiquid = true;
        }};

        logisticsDirectionalRouter = new AdaptDirectionalRouter("logistics-directional-router") {{
            requirements(Category.distribution, with(
                    NHItems.hardLight, 1
            ));
            buildVisibility = BuildVisibility.shown;

            health = 300;
            speed = 4f;

            placeableLiquid = true;
        }};

        logisticsDirectionalMerger = new AdaptDirectionalMerger("logistics-directional-merger") {{
            requirements(Category.distribution, with(
                    NHItems.hardLight, 1
            ));
            buildVisibility = BuildVisibility.shown;

            health = 300;
            speed = 4f;

            placeableLiquid = true;
        }};

        logisticsDirectionalOverflowGate = new OverflowDuct("logistics-directional-overflow-gate") {
            {
                requirements(Category.distribution, with(
                        NHItems.hardLight, 1
                ));
                buildVisibility = BuildVisibility.shown;

                health = 300;
                speed = 4f;

                placeableLiquid = true;
            }

            @Override
            public void load() {
                super.load();
                region = Core.atlas.find(NewHorizon.name("logistics-base"));
            }
        };

        logisticsDirectionalUnderflowGate = new OverflowDuct("logistics-directional-underflow-gate") {
            {
                requirements(Category.distribution, with(
                        NHItems.hardLight, 1
                ));
                buildVisibility = BuildVisibility.shown;

                health = 300;
                speed = 4f;

                invert = true;
                placeableLiquid = true;
            }
            @Override
            public void load() {
                super.load();
                region = Core.atlas.find(NewHorizon.name("logistics-base"));
            }
        };

        logisticsOmniOverflowGate = new OverflowGate("logistics-omni-overflow-gate") {{
            requirements(Category.distribution, with(
                    NHItems.hardLight, 1
            ));
            buildVisibility = BuildVisibility.shown;

            placeableLiquid = true;
            health = 300;
        }};

        logisticsOmniUnderflowGate = new OverflowGate("logistics-omni-underflow-gate") {{
            requirements(Category.distribution, with(
                    NHItems.hardLight, 1
            ));
            buildVisibility = BuildVisibility.shown;
            invert = true;

            placeableLiquid = true;
            health = 300;
        }};

        logisticsOmniSorter = new AdaptSorter("logistics-omni-sorter") {{
            requirements(Category.distribution, with(
                    NHItems.hardLight, 1
            ));
            buildVisibility = BuildVisibility.shown;

            invert = false;
            placeableLiquid = true;
            health = 300;
        }};

        logisticsOmniBlocker = new AdaptSorter("logistics-omni-blocker") {{
            requirements(Category.distribution, with(
                    NHItems.hardLight, 1
            ));
            buildVisibility = BuildVisibility.shown;

            invert = true;
            placeableLiquid = true;
            health = 300;
        }};

        conveyorUnloader = new AdaptDirectionalUnloader("logistics-unloader") {{
            requirements(Category.distribution, with(
                    NHItems.hardLight, 10
            ));
            buildVisibility = BuildVisibility.shown;

            health = 300;
            speed = 4f;
            hasPower = true;
            conductivePower = true;
            placeableLiquid = true;
        }};

        conveyorUnloaderFast = new AdaptDirectionalUnloader("logistics-fast-unloader") {{
            requirements(Category.distribution, with(
                    NHItems.hardLight, 10,
                    NHItems.multipleSteel, 4
            ));
            buildVisibility = BuildVisibility.shown;

            health = 300;
            speed = 1f;
            hasPower = true;
            conductivePower = true;
            placeableLiquid = true;
        }};

        omniUnloader = new AdaptUnloader("omni-unloader") {{
            requirements(Category.distribution, BuildVisibility.shown, with(
                    NHItems.presstanium, 10,
                    NHItems.juniorProcessor, 4
            ));

            health = 300;
            speed = 1f;

            placeableLiquid = true;
        }};

        rapidUnloader = new AdaptUnloader("rapid-unloader") {{
            requirements(Category.distribution, BuildVisibility.shown, with(
                    NHItems.multipleSteel, 10,
                    NHItems.juniorProcessor, 4
            ));

            health = 300;
            speed = 0.5f;

            placeableLiquid = true;
        }};

        conduit = new AdaptConduit("conduit") {{
            requirements(Category.liquid, with(NHItems.hardLight, 1, Items.silicon, 1));
            health = 300;
            liquidCapacity = 150f;
            liquidPressure = 1.2f;

            leaks = false;
            placeableLiquid = true;
        }};

        conduitJunction = new LiquidJunction("logistics-liquid-junction") {{
            requirements(Category.liquid, with(NHItems.hardLight, 1, Items.silicon, 4));
            placeableLiquid = true;
            solid = false;
            underBullets = true;
            health = 300;
        }};

        conduitRouter = new LiquidRouter("logistics-liquid-router") {{
            requirements(Category.liquid, with(NHItems.hardLight, 1, Items.silicon, 4));
            placeableLiquid = true;
            solid = false;
            underBullets = true;
            health = 300;
            liquidCapacity = 250f;
        }};

        liquidBridge = new AdaptLiquidBridge("logistics-liquid-bridge") {{
            requirements(Category.liquid, with(NHItems.hardLight, 5, Items.silicon, 4));
            buildVisibility = BuildVisibility.shown;
            hasPower = false;
            range = 6;
            health = 300;
            liquidCapacity = 250f;

            placeableLiquid = true;
        }};

        liquidBridgeExtend = new AdaptLiquidBridge("logistics-extend-liquid-bridge") {{
            requirements(Category.liquid, with(NHItems.hardLight, 10, NHItems.multipleSteel, 5));
            buildVisibility = BuildVisibility.shown;
            hasPower = false;
            range = 12;
            health = 600;
            liquidCapacity = 250f;

            placeableLiquid = true;
        }};

        ((AdaptConduit) conduit).junctionReplacement = conduitJunction;
        ((AdaptConduit) conduit).bridgeReplacement = liquidBridge;

        liquidUnloader = new AdaptLiquidDirectionalUnloader("logistics-liquid-unloader") {{
            requirements(Category.liquid, with(
                    NHItems.hardLight, 5
            ));
            buildVisibility = BuildVisibility.shown;

            hasPower = true;
            conductivePower = true;
            placeableLiquid = true;
            canOverdrive = false;
            health = 300;
            liquidCapacity = 250f;
        }};

        cargoDeliveryPlatform = new CargoDeliveryPlatform("cargo-delivery-platform") {{
            requirements(Category.distribution, with(
                    NHItems.multipleSteel, 40,
                    NHItems.seniorProcessor, 30,
                    NHItems.hardLight, 40,
                    NHItems.setonAlloy, 20
            ));

            itemsPerDelivery = 50;
            liquidPerDelivery = 200f;
            packagesPerDispatch = 2;
        }};

        cargoDeliveryNode = new CargoDeliveryNode("cargo-delivery-node") {{
            requirements(Category.distribution, with(
                    NHItems.multipleSteel, 20,
                    NHItems.juniorProcessor, 20,
                    NHItems.hardLight, 30
            ));
        }};

        cargoDeliveryDeposit = new CargoDeliveryDeposit("cargo-delivery-deposit") {{
            requirements(Category.distribution, with(
                    NHItems.multipleSteel, 20,
                    NHItems.juniorProcessor, 20,
                    NHItems.hardLight, 20
            ));
            liquidCapacity = 600f;
        }};

        ((Conveyor) conveyor).junctionReplacement = logisticsJunction;
        ((Conveyor) conveyor).bridgeReplacement = conveyorBridge;
        reinForcedItemSource = new ItemSource("reinforced-item-source") {
            {
                size = 1;
                health = 800;
                armor = 10;
                buildVisibility = BuildVisibility.sandboxOnly;

                buildType = () -> new ItemSourceBuild() {
                    @Override
                    public boolean canPickup() {
                        return false;
                    }

                    @Override
                    public void draw() {
                        if (this.block.variants != 0 && this.block.variantRegions != null) {
                            Draw.rect(
                                    this.block.variantRegions[Mathf.randomSeed(this.tile.pos(), 0, Math.max(0, this.block.variantRegions.length - 1))],
                                    this.x, this.y, this.drawrot()
                            );
                        } else {
                            Draw.rect(this.block.region, this.x, this.y, this.drawrot());
                        }

                        this.drawTeamTop();

                        if (outputItem == null) {
                            Draw.rect(NHContent.crossRegion, x, y);
                        } else {
                            Draw.color(outputItem.color);
                            Draw.rect(NHContent.sourceCenter, x, y);
                            Draw.color();
                        }
                    }

                    @Override
                    public void write(Writes write) {
                        write.str(outputItem == null ? "null-item" : outputItem.name);
                    }

                    @Override
                    public void read(Reads read, byte revision) {
                        outputItem = content.item(read.str());
                    }
                };
            }

            @Override
            public void drawPlanConfig(BuildPlan plan, Eachable<BuildPlan> list) {
                drawPlanConfigCenter(plan, plan.config, NewHorizon.name("source-center"), true);
            }
        };

    }
}