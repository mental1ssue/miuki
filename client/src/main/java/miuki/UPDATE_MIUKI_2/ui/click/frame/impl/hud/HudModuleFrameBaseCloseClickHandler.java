package miuki.su.ui.click.frame.impl.hud;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.impl.hud.HudModuleFrameBase;

public class HudModuleFrameBaseCloseClickHandler
implements GuiClickListener {
    private final HudModuleFrameBase frame;

    @Override
    public void onPrimaryClick() {
        this.frame.openAnchoredSettings();
    }

    public HudModuleFrameBaseCloseClickHandler(HudModuleFrameBase hudModuleFrameBase) {
        this.frame = hudModuleFrameBase;
    }
}
