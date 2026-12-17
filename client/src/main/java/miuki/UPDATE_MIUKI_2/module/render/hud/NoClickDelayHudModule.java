package miuki.su.module.render.hud;

import miuki.su.config.ClientSettings;
import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPreTick;
import miuki.su.module.render.hud.HudModule;
import miuki.su.module.render.hud.HudModuleGroup;
import miuki.su.wrapper.impl.ForgeVersion;
import miuki.su.wrapper.impl.Minecraft;

public class NoClickDelayHudModule
extends HudModule {
    public NoClickDelayHudModule() {
        super("NoClickDelay", HudModuleGroup.GAME, "no_click_delay2");
        this.setSuffix("Removes the click delay that normally occurs after missing an attack");
    }

    @EventHandler
    public void onTick(EventPreTick event) {
        if (ForgeVersion.MC_1_8_9.d() && ClientSettings.isAttackButtonDown() && Minecraft.currentScreen().isNull()) {
            Minecraft.r(0);
        }
    }

}

