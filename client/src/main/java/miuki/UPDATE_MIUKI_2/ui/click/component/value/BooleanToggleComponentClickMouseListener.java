package miuki.su.ui.click.component.value;

import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import miuki.su.ui.click.component.value.BooleanToggleComponent;
import java.awt.Point;

class BooleanToggleComponentClickMouseListener
implements GuiMouseListener {
    private final BooleanToggleComponent toggleComponent;

    BooleanToggleComponentClickMouseListener(BooleanToggleComponent toggleComponent) {
        this.toggleComponent = toggleComponent;
    }

    @Override
    public void g(Point clickPoint, MouseClickButton clickButton) {
        this.toggleComponent.toggleIfInteractive();
    }
}
