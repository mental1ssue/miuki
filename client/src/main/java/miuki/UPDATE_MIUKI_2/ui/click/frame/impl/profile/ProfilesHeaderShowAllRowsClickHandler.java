package miuki.su.ui.click.frame.impl.profile;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.impl.profile.ProfilesSettingsFrame;
import miuki.su.ui.click.frame.impl.profile.ProfilesSettingsHeaderComponent;

class ProfilesHeaderShowAllRowsClickHandler
implements GuiClickListener {
    private final ProfilesSettingsFrame profilesFrame;

    ProfilesHeaderShowAllRowsClickHandler(ProfilesSettingsFrame profilesFrame) {
        this.profilesFrame = profilesFrame;
    }

    @Override
    public void onPrimaryClick() {
        this.profilesFrame.showAllProfileRows();
    }

}

