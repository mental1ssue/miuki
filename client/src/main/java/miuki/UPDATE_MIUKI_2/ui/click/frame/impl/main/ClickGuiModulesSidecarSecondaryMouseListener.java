package miuki.su.ui.click.frame.impl.main;

import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import miuki.su.ui.click.frame.impl.main.ClickGuiModulesSidecarPanel;
import java.awt.Point;

class ClickGuiModulesSidecarSecondaryMouseListener
implements GuiMouseListener {
    private final Runnable action;

    @Override
    public void g(Point point, MouseClickButton button) {
        this.action.run();
    }

    ClickGuiModulesSidecarSecondaryMouseListener(Runnable action) {
        this.action = action;
    }
}
