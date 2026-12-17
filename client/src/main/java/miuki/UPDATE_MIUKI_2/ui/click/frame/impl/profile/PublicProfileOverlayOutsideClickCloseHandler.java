package miuki.su.ui.click.frame.impl.profile;

import miuki.su.module.none.ClientSettings;
import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import miuki.su.ui.click.frame.impl.profile.PublicProfileOverlayPopupFrame;
import java.awt.Point;

class PublicProfileOverlayOutsideClickCloseHandler
implements GuiMouseListener {
    final PublicProfileOverlayPopupFrame popupFrame;

    PublicProfileOverlayOutsideClickCloseHandler(PublicProfileOverlayPopupFrame publicProfileOverlayPopupFrame) {
        this.popupFrame = publicProfileOverlayPopupFrame;
    }

    @Override
    public void g(Point point, MouseClickButton mouseClickButton) {
        if (!PublicProfileOverlayPopupFrame.isOutsideClickCloseEnabled(this.popupFrame)) {
            return;
        }
        if (!this.popupFrame.w$src$Z$e457mb()) {
            ClientSettings.removePopup(this.popupFrame);
        }
    }

}

