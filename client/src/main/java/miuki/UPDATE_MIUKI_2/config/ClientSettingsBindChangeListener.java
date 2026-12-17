package miuki.su.config;

import miuki.su.MiukiClient;
import miuki.su.config.ClientSettings;
import miuki.su.unmap.BindChangeListener;

class ClientSettingsBindChangeListener
implements BindChangeListener {
    final ClientSettings clientSettings;

    ClientSettingsBindChangeListener(ClientSettings clientSettings) {
        this.clientSettings = clientSettings;
    }

    @Override
    public void onBindChanged() {
        MiukiClient.INSTANCE.getFriendManager().toggleCrosshairTarget();
    }
}
