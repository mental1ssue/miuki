package miuki.su.ui.click.frame;

import miuki.su.module.none.ClientSettings;
import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.ui.click.frame.AnchoredPopupFrame;
import java.awt.Point;

class AnchoredPopupFrameOutsideCloseMouseListener
implements GuiMouseListener {
    final GuiComponent J;
    final AnchoredPopupFrame q;

    @Override
    public void g(Point point, MouseClickButton mouseClickButton) {
        if (!this.q.w$src$Z$e457mb() && !this.J.w$src$Z$e457mb()) {
            ClientSettings.removePopup(this.q);
            Runnable runnable = AnchoredPopupFrame.b(this.q);
            if (runnable != null) {
                runnable.run();
            }
        }
    }

    AnchoredPopupFrameOutsideCloseMouseListener(AnchoredPopupFrame anchoredPopupFrame, GuiComponent guiComponent) {
        this.q = anchoredPopupFrame;
        this.J = guiComponent;
    }

}

