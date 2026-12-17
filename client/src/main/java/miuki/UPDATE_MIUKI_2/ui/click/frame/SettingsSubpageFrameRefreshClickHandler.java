package miuki.su.ui.click.frame;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.SettingsSubpageFrame;

public class SettingsSubpageFrameRefreshClickHandler
implements GuiClickListener {
    final SettingsSubpageFrame C;

    public SettingsSubpageFrameRefreshClickHandler(SettingsSubpageFrame settingsSubpageFrame) {
        this.C = settingsSubpageFrame;
    }

    @Override
    public void onPrimaryClick() {
        this.C.w();
    }
}
