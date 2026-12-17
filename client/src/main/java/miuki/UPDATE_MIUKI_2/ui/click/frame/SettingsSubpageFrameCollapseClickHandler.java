package miuki.su.ui.click.frame;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.SettingsSubpageFrame;

public class SettingsSubpageFrameCollapseClickHandler
implements GuiClickListener {
    final SettingsSubpageFrame y;

    @Override
    public void onPrimaryClick() {
        this.y.p();
    }

    public SettingsSubpageFrameCollapseClickHandler(SettingsSubpageFrame settingsSubpageFrame) {
        this.y = settingsSubpageFrame;
    }
}
