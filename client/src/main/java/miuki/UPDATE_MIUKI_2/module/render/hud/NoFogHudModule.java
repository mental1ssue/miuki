package miuki.su.module.render.hud;

import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventFogDensity;
import miuki.su.module.render.hud.HudModule;
import miuki.su.module.render.hud.HudModuleGroup;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.ForgeVersion;
import miuki.su.wrapper.impl.Minecraft;

public class NoFogHudModule
extends HudModule {
    @EventHandler
    public void onFogDensity(EventFogDensity event) {
        EntityPlayerSP player = Minecraft.thePlayer();
        if (player.isNull()) {
            return;
        }
        if (!player.h$src$Z$ftwoya()) {
            return;
        }
        event.setCancelled(true);
        if (ForgeVersion.MC_1_16_5.d()) {
            event.setDensity(0.01f);
        }
    }


    public NoFogHudModule() {
        super("Clear Water", HudModuleGroup.GAME, "clearwater");
        this.setSuffix("Makes water clear when under water");
    }
}

