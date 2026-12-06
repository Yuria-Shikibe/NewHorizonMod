package newhorizon.util.ui.dialog;

import mindustry.ui.dialogs.BaseDialog;

public class NHLongMessageDialog extends BaseDialog {
    public NHLongMessageDialog(String message) {
        super("@message");
        addCloseButton();
        cont.margin(6f);
        cont.pane(t -> t.add(message).expandX().fillY()).grow();
    }
}
