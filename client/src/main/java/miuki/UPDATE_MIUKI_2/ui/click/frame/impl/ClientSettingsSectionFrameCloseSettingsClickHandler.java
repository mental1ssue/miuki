package miuki.su.ui.click.frame.impl;

import miuki.su.module.none.ClientSettings;
import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.impl.ClientSettingsFrame;
import miuki.su.ui.click.frame.impl.ClientSettingsSectionFrame;

class ClientSettingsSectionFrameCloseSettingsClickHandler
implements GuiClickListener {
    final ClientSettingsSectionFrame J;

    ClientSettingsSectionFrameCloseSettingsClickHandler(ClientSettingsSectionFrame clientSettingsSectionFrame) {
        this.J = clientSettingsSectionFrame;
    }

    @Override
    public void onPrimaryClick() {
        ClientSettings.setFrameVisibility(ClientSettingsFrame.class, false);
        this.J.t(false, false);
    }
}
