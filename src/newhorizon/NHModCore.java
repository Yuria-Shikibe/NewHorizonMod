package newhorizon;

import arc.ApplicationListener;
import mindustry.Vars;
import newhorizon.expand.game.DefaultIntervention;
import newhorizon.expand.game.DefaultRaid;
import newhorizon.expand.game.DefaultSpecialEvent;
import newhorizon.expand.game.SignalEvent;
import newhorizon.expand.units.advanced.AncientAdvancedAttackFramework;
import newhorizon.expand.units.probe.ProbeColonyManager;

import static newhorizon.NHVars.cutscene;
import static newhorizon.NHVars.renderer;

public class NHModCore implements ApplicationListener {
    public NHModCore() {
    }

    @Override
    public void update() {
        if (Vars.state.isPlaying()) {
            cutscene.update();
            DefaultRaid.update();
            DefaultIntervention.update();
            DefaultSpecialEvent.update();
            SignalEvent.updateAll();
            AncientAdvancedAttackFramework.update();
            ProbeColonyManager.update();
            NHGroups.update();
            if (!Vars.headless) {
                renderer.statusRenderer.update();
                NHVars.vortexRenderer.update();
                NHSetting.update();
            }
        }
    }

    @Override
    public void dispose() {
        ApplicationListener.super.dispose();
    }

    @Override
    public void init() {
        ApplicationListener.super.init();
    }
}
