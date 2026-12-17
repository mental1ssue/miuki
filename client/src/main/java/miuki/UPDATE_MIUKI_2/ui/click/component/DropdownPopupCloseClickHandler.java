package miuki.su.ui.click.component;

import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import miuki.su.ui.click.component.DropdownSelectComponent;
import miuki.su.ui.click.frame.PopupFrame;
import java.awt.Point;

public class DropdownPopupCloseClickHandler
implements GuiMouseListener {
    final DropdownSelectComponent<?> owner;

    @Override
    public void g(Point point, MouseClickButton mouseClickButton) {
        PopupFrame popupFrame = this.owner.getPopupFrame();
        if (popupFrame != null && !this.owner.t() && !popupFrame.t()) {
            this.owner.togglePopup();
        }
    }


    public DropdownPopupCloseClickHandler(DropdownSelectComponent<?> dropdown) {
        this.owner = dropdown;
    }
}

