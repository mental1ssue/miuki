package miuki.su.ui.click.frame.impl.hud;

import miuki.su.module.none.ClientSettings;
import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.impl.hud.HudModuleListPanel;
import miuki.su.ui.click.frame.impl.hud.HudModuleOverviewFrame;
import miuki.su.ui.click.frame.impl.hud.HudModuleSelectorFrame;

class HudModuleOverviewOpenSelectorClickHandler
implements GuiClickListener {
    @Override
    public void onPrimaryClick() {
        ClientSettings.getFrame(HudModuleListPanel.class).refreshModules();
        ClientSettings.showFrame(HudModuleSelectorFrame.class);
        HudModuleSelectorFrame.overviewVisible = false;
        ClientSettings.getFrame(HudModuleOverviewFrame.class).setVisible(false);
    }
}
