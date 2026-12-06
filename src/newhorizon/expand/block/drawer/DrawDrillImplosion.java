package newhorizon.expand.block.drawer;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Interp;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.gen.Building;
import mindustry.world.draw.DrawBlock;
import newhorizon.expand.block.production.drill.AdaptDrill;

public class DrawDrillImplosion extends DrawBlock {
    public int particles = 32;
    public float particleLength = 13.5f;
    public float particleWidth = 6f;
    public float particleLife = 25f;
    public float pulseSpeed = 1.2f;
    public float colorLerp = 0.2f;
    public float teamLerp = 0.4f;
    public float glowRadius = 15f;

    @Override
    public void draw(Building build) {
        if (!(build instanceof AdaptDrill.AdaptDrillBuild drill)
                || drill.dominantItem == null
                || drill.warmup <= 0.001f) return;

        float base = Time.time / particleLife;
        Tmp.c1.set(drill.dominantItem.color).lerp(Color.white, colorLerp).a(drill.warmup);
        Draw.color(Tmp.c1);
        Lines.stroke(1.2f);

        for (int i = 0; i < particles; i++) {
            rand.setSeed(build.id + i);
            float fin = (rand.random(1f) + base) % 1f;
            float angle = rand.random(360f);
            float len = particleLength * Interp.pow2.apply(1f - fin);
            Lines.lineAngle(
                    build.x + Angles.trnsx(angle, len),
                    build.y + Angles.trnsy(angle, len),
                    angle, particleWidth * fin
            );
        }

        float pulse = Mathf.sinDeg(Time.time * pulseSpeed);
        Tmp.c1.set(build.team.color).lerp(Color.white, teamLerp).a(drill.warmup / 1.1f);
        Draw.color(Tmp.c1);
        Fill.circle(build.x, build.y, 3f + pulse);
        Lines.stroke(1.3f);
        Lines.circle(build.x, build.y, 6f + pulse);
        Fill.light(build.x, build.y, Lines.circleVertices(glowRadius), glowRadius, Color.clear, Tmp.c1);

        Lines.stroke(1f);
        Draw.reset();
    }
}
