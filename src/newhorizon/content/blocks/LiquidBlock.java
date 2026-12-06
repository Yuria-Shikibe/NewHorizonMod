package newhorizon.content.blocks;

import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.content.Items;
import mindustry.type.Category;
import mindustry.world.Block;
import mindustry.world.blocks.liquid.LiquidRouter;
import mindustry.world.blocks.sandbox.LiquidSource;
import mindustry.world.meta.BuildVisibility;
import newhorizon.content.NHItems;
import newhorizon.expand.block.liquid.AdaptPump;
import newhorizon.expand.block.stream.*;

import static mindustry.Vars.content;
import static mindustry.type.ItemStack.with;

public class LiquidBlock {
    public static Block
            streamSource, streamExtractor, streamReceiver, streamRepeater, streamRedirector, streamSplitter,
            turboPumpSmall, turboPump, standardLiquidStorage, heavyLiquidStorage,
            reinForcedLiquidSource;

    public static void load() {
        streamSource = new StreamSource("stream-source") {{
            requirements(Category.liquid, BuildVisibility.shown, with());
            buildVisibility = BuildVisibility.sandboxOnly;
        }};

        streamExtractor = new StreamExtractor("stream-extractor") {{
            requirements(Category.liquid, BuildVisibility.shown, with(
                    NHItems.silicar, 10,
                    Items.titanium, 5
            ));

            rotateDraw = true;
        }};

        streamReceiver = new StreamReceiver("stream-receiver") {{
            requirements(Category.liquid, BuildVisibility.shown, with(
                    NHItems.silicar, 10,
                    Items.titanium, 5
            ));
        }};

        streamRepeater = new StreamRepeater("stream-repeater") {{
            requirements(Category.liquid, BuildVisibility.shown, with(
                    NHItems.silicar, 10,
                    Items.titanium, 5
            ));

            rotateDraw = true;
        }};

        streamRedirector = new StreamRedirector("stream-redirector") {{
            requirements(Category.liquid, BuildVisibility.shown, with(
                    NHItems.silicar, 10,
                    Items.titanium, 5
            ));

            rotateDraw = true;
        }};

        streamSplitter = new StreamSplitter("stream-splitter") {{
            requirements(Category.liquid, BuildVisibility.shown, with(
                    NHItems.silicar, 10,
                    Items.titanium, 5
            ));

            rotateDraw = true;
        }};

        turboPumpSmall = new AdaptPump("turbo-pump-small") {{
            requirements(Category.liquid, with(Items.silicon, 10));
            consumePower(0.1f);

            pumpAmount = 0.20f;
            conductivePower = true;
            liquidCapacity = 40f;
            hasPower = true;
            size = 1;

            enableDrawStatus = false;
            placeableLiquid = true;
        }};

        turboPump = new AdaptPump("turbo-pump") {{
            requirements(Category.liquid, with(Items.titanium, 40, Items.tungsten, 30));
            consumePower(0.5f);

            pumpAmount = 0.25f;
            conductivePower = true;
            liquidCapacity = 120f;
            hasPower = true;
            size = 2;
            placeableLiquid = true;
        }};

        standardLiquidStorage = new LiquidRouter("standard-liquid-storage") {{
            requirements(Category.liquid, with(NHItems.metalOxhydrigen, 10, NHItems.presstanium, 15));
            health = 3200;
            size = 2;
            underBullets = true;
            liquidCapacity = 2000;
            armor = 20f;
            placeableLiquid = true;
        }};

        heavyLiquidStorage = new LiquidRouter("heavy-liquid-storage") {{
            requirements(Category.liquid, with(NHItems.metalOxhydrigen, 40, NHItems.presstanium, 60));
            health = 3200;
            size = 3;
            underBullets = true;
            liquidCapacity = 6000;
            armor = 20f;
            placeableLiquid = true;
        }};
        reinForcedLiquidSource = new LiquidSource("reinforced-liquid-source") {{
            size = 1;
            health = 800;
            armor = 10;
            buildVisibility = BuildVisibility.sandboxOnly;

            category = Category.liquid;

            buildType = () -> new LiquidSourceBuild() {
                @Override
                public boolean canPickup() {
                    return false;
                }

                @Override
                public void write(Writes write) {
                    write.str(source == null ? "null-liquid" : source.name);
                }

                @Override
                public void read(Reads read, byte revision) {
                    source = content.liquid(read.str());
                }
            };
        }};

    }
}
