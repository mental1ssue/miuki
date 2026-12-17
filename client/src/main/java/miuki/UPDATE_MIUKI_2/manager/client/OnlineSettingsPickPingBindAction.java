package miuki.su.manager.client;

import miuki.su.friend.ping.PingManager;
import miuki.su.manager.client.OnlineSettings;
import miuki.su.unmap.Bendable;

class OnlineSettingsPickPingBindAction
extends Bendable {
    final OnlineSettings settings;

    OnlineSettingsPickPingBindAction(OnlineSettings onlineSettings) {
        this.settings = onlineSettings;
    }

    @Override
    public String getDisplayText() {
        return null;
    }

    @Override
    public void onBindActivated() {
        PingManager.INSTANCE.onEnable();
    }

    @Override
    public boolean isActive() {
        return false;
    }
}
