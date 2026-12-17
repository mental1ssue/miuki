package miuki.su.module.utility.inventory.cleaner.ui;

import miuki.su.module.none.ClientSettings;
import miuki.su.module.utility.inventory.cleaner.ui.MaterialFilterSelectionList;
import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import miuki.su.ui.click.frame.AnchoredPopupFrame;
import java.awt.Point;

class MaterialFilterSelectionListClosePopupMouseListener
implements GuiMouseListener {
    final AnchoredPopupFrame popup;

    MaterialFilterSelectionListClosePopupMouseListener(MaterialFilterSelectionList materialFilterSelectionList, AnchoredPopupFrame anchoredPopupFrame) {
        this.popup = anchoredPopupFrame;
    }

    @Override
    public void g(Point point, MouseClickButton mouseClickButton) {
        if (!this.popup.w$src$Z$e457mb() && !this.popup.D$src$Lgg_vape_ui_click_component_GuiComponent_$srx612().w$src$Z$e457mb()) {
            ClientSettings.removePopup(this.popup);
        }
    }

}

