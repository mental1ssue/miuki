package miuki.su.ui.click.frame.impl.profile;

import miuki.su.manager.client.PublicProfileManager;
import miuki.su.runtime.NativeBridge;
import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import miuki.su.ui.click.frame.impl.profile.PublicProfileOwnerDetailsPanel;
import java.awt.Point;

class PublicProfileOwnerShareCodeCopyClickHandler
implements GuiMouseListener {
    private static final String SUCCESS_MESSAGE = "Copied share code to clipboard!";
    private final PublicProfileOwnerDetailsPanel ownerDetailsPanel;

    PublicProfileOwnerShareCodeCopyClickHandler(PublicProfileOwnerDetailsPanel publicProfileOwnerDetailsPanel) {
        this.ownerDetailsPanel = publicProfileOwnerDetailsPanel;
    }

    @Override
    public void g(Point point, MouseClickButton mouseClickButton) {
        NativeBridge.cpy(this.ownerDetailsPanel.getShareCode());
        PublicProfileManager.showInfo(SUCCESS_MESSAGE);
    }
}
