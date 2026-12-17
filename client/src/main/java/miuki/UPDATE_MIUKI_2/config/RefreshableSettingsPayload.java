package miuki.su.config;

import miuki.su.config.SettingsPayload;

public interface RefreshableSettingsPayload
extends SettingsPayload {
    @Override
    public void initializeDefaults();

    default public void refreshFromCurrentSettings() {
    }
}
