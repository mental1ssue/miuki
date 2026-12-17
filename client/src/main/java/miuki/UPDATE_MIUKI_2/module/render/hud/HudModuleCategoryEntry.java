package miuki.su.module.render.hud;

import miuki.su.module.render.hud.HudModule;
import miuki.su.module.render.hud.HudModuleGroup;
import miuki.su.ui.click.frame.impl.hud.HudModuleCategoryConfigFrame;

public class HudModuleCategoryEntry
extends HudModule {
    public HudModuleCategoryEntry() {
        super("Cooldown", HudModuleGroup.HUD, "cooldowns", HudModuleCategoryConfigFrame.class);
    }
}
