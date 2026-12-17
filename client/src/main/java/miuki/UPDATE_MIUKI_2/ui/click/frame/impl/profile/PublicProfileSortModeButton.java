package miuki.su.ui.click.frame.impl.profile;

import miuki.su.config.PublicProfileSortMode;
import miuki.su.module.none.ClientSettings;
import miuki.su.ui.click.component.gui.TextButton;
import miuki.su.ui.click.frame.impl.profile.PublicProfilesFrame;
import java.awt.Color;

class PublicProfileSortModeButton
extends TextButton {
    private final PublicProfileSortMode sortMode;

    @Override
    public void H() {
        super.H();
        PublicProfilesFrame publicProfilesFrame = ClientSettings.getFrame(PublicProfilesFrame.class);
        if (publicProfilesFrame.Z$src$Lgg_vape_config_PublicProfileSortMode_$18pvsyy() == this.sortMode) {
            this.setNormalTextColor(Color.WHITE);
            this.setBackgroundAnimationColors(PublicProfileSortModeButton.J.B, PublicProfileSortModeButton.J.O);
        } else {
            this.setNormalTextColor(PublicProfileSortModeButton.J.h);
            this.setBackgroundAnimationColors(PublicProfileSortModeButton.J.i, PublicProfileSortModeButton.J.y);
        }
    }


    PublicProfileSortModeButton(String string, double d, Color color, Color color2, PublicProfileSortMode publicProfileSortMode) {
        super(string, d, color, color2);
        this.sortMode = publicProfileSortMode;
    }
}
