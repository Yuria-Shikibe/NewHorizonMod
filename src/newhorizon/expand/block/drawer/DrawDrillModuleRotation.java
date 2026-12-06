package newhorizon.expand.block.drawer;

import mindustry.gen.Building;
import newhorizon.expand.block.production.drill.DrillModule;

public class DrawDrillModuleRotation extends DrawRotation {
    @Override
    public void draw(Building build) {
        if (build instanceof DrillModule.DrillModuleBuild module && module.drillBuild != null) {
            super.draw(build);
        }
    }
}
