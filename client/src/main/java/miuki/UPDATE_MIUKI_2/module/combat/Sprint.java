package miuki.su.module.combat;

import miuki.su.MiukiClient;
import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPreEntityUpdate;
import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.module.blatant.Scaffold;
import miuki.su.module.control.SharedModuleControlClaims;
import miuki.su.value.BooleanValue;
import miuki.su.wrapper.impl.KeyBinding;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.PotionRegistry;

public class Sprint
extends Mod {
    private final BooleanValue cancelInvis = BooleanValue.create(this, "Cancel Invis", false, "Does not sprint when you are invisible.\nUseful to prevent sprint particles.");
    private Scaffold scaffold;
    private static final long MODULE_ID = -2755412642150416500L;

    @Override
    public void onDisable() {
        KeyBinding.setKeyBindState(Minecraft.gameSettings().r(), false);
    }


    @EventHandler
    public void onPreEntityUpdate(EventPreEntityUpdate event) {
        if (this.scaffold == null) {
            this.scaffold = MiukiClient.INSTANCE.getModManager().getMod(Scaffold.class);
        }
        if (!Minecraft.currentScreen().isNull()) {
            return;
        }
        if (SharedModuleControlClaims.movementInput.isLocked()) {
            return;
        }
        if (this.cancelInvis.getEffectiveValue() && Minecraft.thePlayer().i(PotionRegistry.R)
                && !Minecraft.thePlayer().C$src$Lgg_vape_wrapper_impl_ModelPlayer_$19uhx86().H()) {
            return;
        }
        KeyBinding sprintKey = Minecraft.gameSettings().r();
        boolean shouldStartSprinting = !this.scaffold.isActivelyScaffolding()
                && !Minecraft.thePlayer().B$src$Z$f90iek() && !Minecraft.thePlayer().r();
        if (!sprintKey.isKeyDown() && shouldStartSprinting) {
            KeyBinding.setKeyBindState(sprintKey, true);
        }
    }

    public Sprint() {
        super("Sprint", (int)MODULE_ID, Category.COMBAT, "Sets your sprinting to true.");
        this.addValue(this.cancelInvis);
    }
}

