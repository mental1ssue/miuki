package miuki.su.ui.click.frame.impl.hud;

import miuki.su.module.none.ClientSettings;
import miuki.su.module.render.hud.HudModule;
import miuki.su.module.render.hud.HudModuleGroup;
import miuki.su.ui.click.component.GuiClickListener;

class HudModuleConfigFrameToggleSelectedModuleClickHandler
implements GuiClickListener {
    private final HudModuleConfigFrame configFrame;

    @Override
    public void onPrimaryClick() {
        HudModule hudModule = this.configFrame.getSelectedModule();
        hudModule.setFavorite(!hudModule.isFavorite());
        if (ClientSettings.getFrame(HudModuleSelectorFrame.class).getSelectedGroup() == HudModuleGroup.FAVORITE) {
            ClientSettings.getFrame(HudModuleSelectorFrame.class).getModuleListPanel().refreshModules();
        }
    }

    HudModuleConfigFrameToggleSelectedModuleClickHandler(HudModuleConfigFrame hudModuleConfigFrame) {
        this.configFrame = hudModuleConfigFrame;
    }

}
