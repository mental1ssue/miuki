package miuki.su.ui.click.frame.impl.profile;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.impl.profile.ProfilesSettingsFrame;

public class ProfilesShowActiveRowsClickHandler
implements GuiClickListener {
    private final ProfilesSettingsFrame profilesFrame;


    public ProfilesShowActiveRowsClickHandler(ProfilesSettingsFrame profilesFrame) {
        this.profilesFrame = profilesFrame;
    }

    @Override
    public void onPrimaryClick() {
        this.profilesFrame.showActiveProfileRows();
        this.profilesFrame.getDoneButton().setVisible(false);
        this.profilesFrame.getEditHiddenProfilesButton().setVisible(true);
    }
}

