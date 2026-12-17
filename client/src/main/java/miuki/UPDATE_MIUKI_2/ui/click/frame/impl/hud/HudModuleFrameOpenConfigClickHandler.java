package miuki.su.ui.click.frame.impl.hud;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.ui.click.frame.impl.hud.AnchoredHudModuleConfigFrame;

class HudModuleFrameOpenConfigClickHandler
implements GuiClickListener {
    private final AnchoredHudModuleConfigFrame configFrame;


    @Override
    public void onPrimaryClick() {
        this.configFrame.setVisible(false);
        for (GuiComponent guiComponent : this.configFrame.f()) {
            if (guiComponent == this.configFrame.j$src$Lgg_vape_ui_click_frame_FrameHeaderComponent_$175vsfc()) continue;
            guiComponent.setVisible(false);
        }
    }

    HudModuleFrameOpenConfigClickHandler(AnchoredHudModuleConfigFrame anchoredHudModuleConfigFrame) {
        this.configFrame = anchoredHudModuleConfigFrame;
    }
}

