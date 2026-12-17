package miuki.su.ui.click.frame.impl.quickactions;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.impl.quickactions.QuickActionsFrame;

public class QuickActionsHeaderCloseCallback
implements GuiClickListener {
    final QuickActionsFrame u;

    @Override
    public void onPrimaryClick() {
        QuickActionsFrame.Y(this.u, 3);
    }

    public QuickActionsHeaderCloseCallback(QuickActionsFrame sz_02) {
        this.u = sz_02;
    }
}
