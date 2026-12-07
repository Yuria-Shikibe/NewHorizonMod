package newhorizon.util.ui.dialog;

import arc.Core;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.type.UnitType;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;
import newhorizon.expand.net.NHCall;
import newhorizon.expand.units.advanced.AncientAdvancedAttackFramework;
import newhorizon.expand.units.probe.ProbeProductionPlan;
import newhorizon.expand.units.unitEntity.ProbeEntity;

public final class ProbeProductionDialog {
    private static boolean open;

    private ProbeProductionDialog() {
    }

    public static void show(ProbeEntity factory) {
        if (open || Vars.headless || Vars.player == null || Vars.ui == null
                || factory == null || !factory.isValid() || factory.team != Vars.player.team()) return;

        open = true;
        Core.app.post(() -> {
            if (!factory.isValid()) {
                open = false;
                return;
            }

            BaseDialog dialog = new BaseDialog("@mod.ui.probe-production-title");
            dialog.addCloseButton();
            dialog.hidden(() -> open = false);

            if (AncientAdvancedAttackFramework.isNetworkBound(factory)) {
                dialog.cont.add("@mod.ui.probe-network-managed").pad(20f);
            } else {
                var options = ProbeProductionPlan.options(factory);
                if (options.isEmpty()) {
                    dialog.cont.add("@mod.ui.probe-production-empty").pad(20f);
                } else {
                    dialog.cont.pane(Styles.noBarPane, table -> buildOptions(dialog, factory, options, table))
                            .width(Math.min(Core.graphics.getWidth() * 0.8f, 520f))
                            .height(Math.min(options.size * 54f, Core.graphics.getHeight() * 0.7f));
                }
            }

            dialog.show();
        });
    }

    private static void buildOptions(BaseDialog dialog, ProbeEntity factory, Seq<UnitType> options, Table table) {
        table.top();
        for (UnitType type : options) {
            table.button(button -> {
                if (type.uiIcon != null) button.image(type.uiIcon).size(36f).padRight(8f);
                button.add(type.localizedName).left();
            }, Styles.cleart, () -> {
                boolean selected = NHCall.selectProbeProduction(factory, type);
                if (!selected && !Vars.net.client()) {
                    Vars.ui.showInfoToast(Core.bundle.get("mod.ui.probe-production-denied"), 2f);
                }
                dialog.hide();
            }).growX().height(50f).pad(2f).row();
        }
    }
}
