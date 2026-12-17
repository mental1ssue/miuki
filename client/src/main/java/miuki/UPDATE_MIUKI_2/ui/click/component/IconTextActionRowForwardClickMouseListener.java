package miuki.su.ui.click.component;

import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.IconTextActionRowComponent;
import java.awt.Point;

class IconTextActionRowForwardClickMouseListener
implements GuiMouseListener {
    final IconTextActionRowComponent row;
    final GuiClickListener clickListener;

    @Override
    public void g(Point point, MouseClickButton mouseClickButton) {
        this.clickListener.onPrimaryClick();
    }

    IconTextActionRowForwardClickMouseListener(IconTextActionRowComponent row, GuiClickListener clickListener) {
        this.row = row;
        this.clickListener = clickListener;
    }
}
