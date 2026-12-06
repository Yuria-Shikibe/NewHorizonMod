package newhorizon.expand.block.drawer;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.util.Eachable;
import mindustry.entities.units.BuildPlan;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.blocks.production.GenericCrafter;
import mindustry.world.draw.DrawBlock;

/**
 * Draws non-output sides for crafters using 4 side textures: block.name + "-0..3".
 */
public class DrawLiquidSide4 extends DrawBlock {
    public TextureRegion[] liquidSideRegions;
    protected int cachedOutputMask = -1;

    @Override
    public void draw(Building build) {
        GenericCrafter crafter = (GenericCrafter) build.block;
        drawSides(crafter, build.x, build.y, build.rotation);
    }

    @Override
    public void drawPlan(Block block, BuildPlan plan, Eachable<BuildPlan> list) {
        GenericCrafter crafter = (GenericCrafter) block;
        drawSides(crafter, plan.drawx(), plan.drawy(), plan.rotation);
    }

    @Override
    public void load(Block block) {
        var crafter = expectCrafter(block);
        cachedOutputMask = -1;
        if (crafter.outputLiquids == null) return;

        liquidSideRegions = new TextureRegion[4];
        for (int side = 0; side < 4; side++) {
            liquidSideRegions[side] = Core.atlas.find(block.name + "-side-" + side);
        }
    }

    protected void drawSides(GenericCrafter crafter, float x, float y, int rotation) {
        if (crafter.outputLiquids == null || liquidSideRegions == null) return;

        int outputMask = outputMask(crafter);
        int offset = rotation == 1 || rotation == 3 ? 1 : 3;
        for (int side = 0; side < 4; side++) {
            if ((outputMask & (1 << side)) != 0) continue;
            int worldSide = (side + rotation + offset) % 4;
            Draw.rect(liquidSideRegions[worldSide], x, y);
        }
    }

    protected int outputMask(GenericCrafter crafter) {
        if (cachedOutputMask >= 0) return cachedOutputMask;

        int mask = 0b1111;
        if (crafter.liquidOutputDirections != null) {
            mask = 0;
            for (int i = 0; i < crafter.outputLiquids.length; i++) {
                int side = i < crafter.liquidOutputDirections.length ? crafter.liquidOutputDirections[i] : -1;
                if (side == -1) {
                    mask = 0b1111;
                    break;
                }
                if (side >= 0 && side < 4) {
                    mask |= 1 << side;
                }
            }
        }

        cachedOutputMask = mask;
        return mask;
    }
}
