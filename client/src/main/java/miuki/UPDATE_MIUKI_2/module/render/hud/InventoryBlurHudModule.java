package miuki.su.module.render.hud;

import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventGuiOpen;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.render.hud.HudModule;
import miuki.su.module.render.hud.HudModuleGroup;
import miuki.su.render.ShaderGroupRenderStateManager;

public class InventoryBlurHudModule
extends HudModule {
    public InventoryBlurHudModule() {
        super("Inventory Blur", HudModuleGroup.GAME, "inventory_blur");
        this.setSuffix("Blurs the background while in an inventory");
    }


    @EventHandler
    public void onGuiOpen(EventGuiOpen event) {
        if (event.getGuiScreen().isNull() || event.getGuiScreen().isInstance(MappedClasses.qo) || event.getGuiScreen().isInstance(MappedClasses.Fl) || MappedClasses.zL != null && event.getGuiScreen().isInstance(MappedClasses.zL)) {
            ShaderGroupRenderStateManager.getInstance().disable();
            return;
        }
        ShaderGroupRenderStateManager.getInstance().enable();
    }
}

