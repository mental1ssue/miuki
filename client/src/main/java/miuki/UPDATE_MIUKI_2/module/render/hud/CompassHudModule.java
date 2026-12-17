package miuki.su.module.render.hud;

import miuki.su.module.render.hud.HudModule;
import miuki.su.module.render.hud.HudModuleGroup;
import miuki.su.ui.click.frame.impl.hud.CompassHudFrame;

public class CompassHudModule
extends HudModule {
    public CompassHudModule() {
        super("Compass", HudModuleGroup.HUD, "compass_active", CompassHudFrame.class);
        this.setSuffix("Shows a compass indicating your direction");
    }
}
