package miuki.su.ui.click.frame.impl;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.impl.ModuleCategoryFrame;
import miuki.su.ui.click.frame.impl.ModuleCategoryFrameHeader;

public class ModuleCategoryFrameHeaderCollapseToggleClickHandler
implements GuiClickListener {
    final ModuleCategoryFrame o;
    final ModuleCategoryFrameHeader u;

    @Override
    public void onPrimaryClick() {
        this.o.w();
    }

    public ModuleCategoryFrameHeaderCollapseToggleClickHandler(ModuleCategoryFrameHeader moduleCategoryFrameHeader, ModuleCategoryFrame moduleCategoryFrame) {
        this.u = moduleCategoryFrameHeader;
        this.o = moduleCategoryFrame;
    }
}
