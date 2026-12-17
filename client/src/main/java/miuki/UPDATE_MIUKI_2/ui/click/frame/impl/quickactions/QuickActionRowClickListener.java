package miuki.su.ui.click.frame.impl.quickactions;

import miuki.su.module.none.ClientSettings;
import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.ui.click.frame.Frame;
import miuki.su.ui.click.frame.impl.quickactions.QuickActionRowComponent;
import java.awt.Point;

class QuickActionRowClickListener
implements GuiMouseListener {
    private final Class targetFrameClass;
    private final QuickActionRowComponent actionRow;

    QuickActionRowClickListener(QuickActionRowComponent actionRow, Class targetFrameClass) {
        this.actionRow = actionRow;
        this.targetFrameClass = targetFrameClass;
    }

    @Override
    public void g(Point clickPoint, MouseClickButton clickButton) {
        Object previousFrame = ClientSettings.getFrame(this.targetFrameClass);
        ClientSettings.showFrame(this.targetFrameClass);
        ((Frame)ClientSettings.getFrame(this.targetFrameClass)).c(((GuiComponent)previousFrame).V$src$Z$1xhop3l());
    }
}
