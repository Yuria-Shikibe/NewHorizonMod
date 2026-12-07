package newhorizon.expand.block.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.gen.Building;
import mindustry.world.draw.DrawBlock;
import newhorizon.expand.block.special.HyperReactor;
import newhorizon.util.graphic.DrawFunc;

import static mindustry.Vars.tilesize;

public class DrawHyperFx extends DrawBlock {
    @Override
    public void draw(Building build) {
        HyperReactor reactor = (HyperReactor) build.block;
        HyperReactor.HyperGeneratorBuild b = (HyperReactor.HyperGeneratorBuild) build;
        float warmup = b.warmup();

        if (warmup > HyperReactor.minWarmup) {
            Color drawColor = Tmp.c1.set(reactor.effectColor).lerp(Color.white, Mathf.absin(Time.time * 1.3f, 1f, 0.08f));

            float drawSin = (1 + Mathf.absin(b.progress, reactor.effectSinScl * 2f, reactor.effectSinMag * 1.1f)) * warmup;
            float drawSin2 = (1 + Mathf.absin(b.progress, reactor.effectSinScl, reactor.effectSinMag)) * warmup;
            float drawSin3 = (1 + Mathf.absin(b.progress + reactor.effectSinScl / 2, reactor.effectSinScl, reactor.effectSinMag)) * warmup;

            Draw.z(Layer.effect - 1f);
            Draw.color(drawColor);

            Fill.circle(build.x, build.y, reactor.effectCircleSize * drawSin);
            for (int i : Mathf.signs) {
                Drawf.tri(build.x, build.y, reactor.triWidth * warmup, reactor.triLength * drawSin2, (i + 1) * 90 + b.progress);
                Drawf.tri(build.x, build.y, reactor.triWidth * warmup * 0.8f, reactor.triLength * drawSin3 * 0.8f, (i + 1) * 90 - b.progress * 1.1f + 90);
            }

            Lines.stroke(warmup * reactor.triWidth * 0.55f);
            DrawFunc.circlePercentFlip(build.x, build.y, reactor.size * tilesize * 0.85f * (1 + Mathf.absin(b.progress * 2f, 24f, 0.125f)) * warmup, b.progress * 0.85f, 30f);

            Lines.stroke(warmup * reactor.triWidth * 0.35f);
            DrawFunc.circlePercentFlip(build.x, build.y, reactor.size * tilesize * 1.1f * (1 + Mathf.absin(b.progress * 1.25f, 24f, 0.125f)) * warmup, b.progress * 0.95f + 5f, 45f);

            Draw.reset();
        }

        Drawf.light(build.tile, (float) reactor.size * tilesize * 4 * warmup, reactor.effectColor, 0.95f);
    }
}
