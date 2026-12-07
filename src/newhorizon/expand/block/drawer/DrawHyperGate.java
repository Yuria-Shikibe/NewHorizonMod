package newhorizon.expand.block.drawer;

import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.util.Tmp;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.world.Block;
import mindustry.world.draw.DrawBlock;
import newhorizon.expand.block.special.HyperReactor;

public class DrawHyperGate extends DrawBlock {
    public TextureRegion gateRegion;
    public TextureRegion[] gateRegions = new TextureRegion[8];

    @Override
    public void load(Block block) {
        gateRegion = Core.atlas.find(block.name + "-gate");

        for (int index = 0; index < 4; index++) {
            for (int sign = 0; sign < 2; sign++) {
                TextureRegion region = new TextureRegion(gateRegion);
                region.flip(sign == 1, sign == 1);
                gateRegions[index * 2 + sign] = region;
            }
        }
    }

    @Override
    public void draw(Building build) {
        HyperReactor reactor = (HyperReactor) build.block;
        float warmup = build.warmup();

        for (int i = 0; i < 4; i++) {
            for (int j : Mathf.signs) {
                Tmp.v1.trns(90 * i + 45, -(1 - j) * reactor.size * Vars.tilesize * Draw.scl * Mathf.sqrt2);
                Tmp.v2.trns(90 * i - 45, -reactor.gateSize * j * warmup).add(Tmp.v1);
                Draw.rect(gateRegions[i * 2 + (j < 0 ? 1 : 0)], build.x + Tmp.v2.x, build.y + Tmp.v2.y, i * 90);
            }
        }
    }
}
