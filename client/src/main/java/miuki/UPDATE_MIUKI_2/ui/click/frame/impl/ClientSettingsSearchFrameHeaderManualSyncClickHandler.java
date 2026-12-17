package miuki.su.ui.click.frame.impl;

import miuki.su.MiukiClient;
import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.impl.ClientSettingsSearchFrameHeader;

class ClientSettingsSearchFrameHeaderManualSyncClickHandler
implements GuiClickListener {
    final ClientSettingsSearchFrameHeader z;

    @Override
    public void onPrimaryClick() {
        MiukiClient.INSTANCE.getSyncThread().requestSave();
        ClientSettingsSearchFrameHeader.F(this.z).setVisible(false);
    }

    ClientSettingsSearchFrameHeaderManualSyncClickHandler(ClientSettingsSearchFrameHeader clientSettingsSearchFrameHeader) {
        this.z = clientSettingsSearchFrameHeader;
    }
}
