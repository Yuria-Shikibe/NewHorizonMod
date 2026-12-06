package newhorizon.expand.block.drawer;

import mindustry.gen.Building;
import mindustry.graphics.Drawf;
import newhorizon.util.graphic.DrawFunc;

public class DrawRotatorCycle extends DrawRotator {
    public float cycleTime = 60f;
    public float smooth = 0.15f;

    public DrawRotatorCycle(float rotateSpeed, String suffix) {
        super(rotateSpeed, suffix);
    }

    public DrawRotatorCycle(float rotateSpeed, String suffix, float cycleTime, float smooth) {
        super(rotateSpeed, suffix);
        this.cycleTime = cycleTime;
        this.smooth = smooth;
    }

    @Override
    public void draw(Building build) {
        float period = Math.max(cycleTime, 0.0001f);
        Drawf.spinSprite(rotator, build.x + x, build.y + y,
                DrawFunc.rotator_90(DrawFunc.cycle(build.totalProgress() * rotateSpeed, 0f, period), smooth));
    }
}
