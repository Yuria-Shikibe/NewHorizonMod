package newhorizon.expand.block.drawer;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;

public class DrawPistonsFlipped extends DrawBlock {
    public String suffix = "-piston-";
    public final float[] angles = {90f, 270f, 135f, 45f, 225f, 315f};
    public final float[] flipX = {1f, 1f, 1f, -1f, 1f, -1f};
    public final float[] flipY = {1f, -1f, 1f, 1f, -1f, -1f};
    public final boolean[] usePiston1 = {true, true, false, false, false, false};
    public TextureRegion piston1, piston2;

    @Override
    public void draw(Building build) {
        float len = Mathf.absin(build.totalProgress(), 12f, 3f);
        float rot = build.rotdeg();
        for (int i = 0; i < angles.length; i++) {
            TextureRegion region = usePiston1[i] ? piston1 : piston2;
            Tmp.v1.trns(angles[i] + rot, len);
            Draw.rect(region, build.x + Tmp.v1.x, build.y + Tmp.v1.y, flipX[i] * region.width / 4f, flipY[i] * region.height / 4f, rot);
        }
    }

    @Override
    public void load(Block block) {
        piston1 = Core.atlas.find(block.name + suffix + "1");
        piston2 = Core.atlas.find(block.name + suffix + "2");
    }
}
