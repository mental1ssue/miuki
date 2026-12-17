package miuki.su.module.render.hud;

import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPrePlayerTick;
import miuki.su.module.render.hud.HudModule;
import miuki.su.module.render.hud.HudModuleGroup;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.Minecraft;

public class NoHurtDelayHudModule
extends HudModule {
    public NoHurtDelayHudModule() {
        super("NoJumpDelay", HudModuleGroup.GAME, "no_jump_delay");
        this.setSuffix("Removes the delay between jumps when hitting a block above you");
    }

    @EventHandler
    public void onTick(EventPrePlayerTick event) {
        EntityPlayerSP player = Minecraft.thePlayer();
        player.L(0);
    }
}
