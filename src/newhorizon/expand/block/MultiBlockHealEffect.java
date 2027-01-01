package newhorizon.expand.block;

import arc.func.Cons;
import arc.graphics.g2d.Draw;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.gen.Building;
import mindustry.world.Block;

import static mindustry.Vars.world;

public class MultiBlockHealEffect{
    private static boolean installed;

    private MultiBlockHealEffect(){
    }

    public static void install(){
        if(installed) return;
        installed = true;

        Cons<Effect.EffectContainer> old = Fx.healBlockFull.renderer;
        Fx.healBlockFull.renderer = e -> {
            if(e.data instanceof Block block && block instanceof BasicMultiBlock){
                Building build = world.buildWorld(e.x, e.y);
                if(build != null && build.block == block){
                    Draw.mixcol(e.color, 1f);
                    Draw.alpha(e.fout());
                    Draw.rect(block.fullIcon, e.x, e.y, build.drawrot());
                    Draw.reset();
                    return;
                }
            }
            old.get(e);
        };
    }
}
