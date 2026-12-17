package miuki.su.config;

import miuki.su.MiukiClient;
import miuki.su.config.Profile;
import miuki.su.config.PublicProfileSettings;
import miuki.su.utils.StringUtils;
import miuki.su.value.StringValue;
import java.util.UUID;

public class PublicProfileSelectedProfileStringValue
extends StringValue {
    final PublicProfileSettings settings;
    private static final String MISSING_ONLINE_UUID_SUFFIX = " has no online uuid";


    public String getActiveProfileId() {
        Profile activeProfile = MiukiClient.INSTANCE.getProfilesManager().getActiveProfile();
        UUID onlineId = activeProfile.getOnlineId();
        if (onlineId == null) {
            MiukiClient.debugLog(activeProfile.getName() + MISSING_ONLINE_UUID_SUFFIX);
            return "";
        }
        return onlineId.toString();
    }

    public PublicProfileSelectedProfileStringValue(PublicProfileSettings settings, Object owner, String name, String defaultValue) {
        super(owner, name, defaultValue);
        this.settings = settings;
    }

    public void setSelectedProfile(String profileIdentifier) {
        super.setValue(profileIdentifier);
        boolean isUuid = StringUtils.n(profileIdentifier);
        if (isUuid) {
            Profile profile = MiukiClient.INSTANCE.getProfilesManager().getProfileByOnlineId(UUID.fromString(profileIdentifier));
            if (profile != null) {
                PublicProfileSettings.setSelectedProfile(this.settings, profile);
            }
        } else {
            Profile profile = MiukiClient.INSTANCE.getProfilesManager().getProfileByName(profileIdentifier);
            if (profile != null) {
                PublicProfileSettings.setSelectedProfile(this.settings, profile);
            }
        }
    }
}
