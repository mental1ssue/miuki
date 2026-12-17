package miuki.su.ui.click.frame;

import miuki.su.module.none.ClientSettings;
import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.ClickGuiQuickActionsComponent;
import miuki.su.ui.click.frame.impl.VisibleModuleListFrame;

public class ClickGuiQuickActionsVisibleModulesClickHandler
implements GuiClickListener {
    final ClickGuiQuickActionsComponent v;

    @Override
    public void onPrimaryClick() {
        ClientSettings.showFrame(VisibleModuleListFrame.class);
    }

    public ClickGuiQuickActionsVisibleModulesClickHandler(ClickGuiQuickActionsComponent clickGuiQuickActionsComponent) {
        this.v = clickGuiQuickActionsComponent;
    }
}
