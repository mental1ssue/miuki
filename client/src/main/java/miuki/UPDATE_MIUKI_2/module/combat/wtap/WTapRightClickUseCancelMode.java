package miuki.su.module.combat.wtap;

import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventClickMouse;
import miuki.su.event.impl.EventPreTick;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.Mod;
import miuki.su.module.SubModule;
import miuki.su.module.combat.HitSelect;
import miuki.su.rotation.RotationManager;
import miuki.su.wrapper.impl.EntityLivingBase;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.GuiScreen;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.RayTraceResult;

public class WTapRightClickUseCancelMode
extends SubModule<HitSelect> {
    private int cooldownTicks = -1;
    private boolean cancelActive = false;
    private static final long COOLDOWN_TICKS;

    static {
        COOLDOWN_TICKS = -5882419382201614328L;
    }

    public WTapRightClickUseCancelMode(Mod mod, String string) {
        super(mod, string);
    }

    @EventHandler
    public void onClickMouse(EventClickMouse eventClickMouse) {
        if (this.isCancelActive()) {
            eventClickMouse.setCancelled(true);
        }
    }


    @EventHandler
    public void onTick(EventPreTick eventPreTick) {
        EntityPlayerSP player = Minecraft.thePlayer();
        if (player.isNull()) {
            this.cancelActive = false;
            return;
        }
        if (this.cooldownTicks > 0) {
            --this.cooldownTicks;
            this.cancelActive = false;
            return;
        }
        RayTraceResult rayTrace = RotationManager.INSTANCE.getExtendedReachRayTrace();
        EntityLivingBase target = rayTrace.isNotNull() && rayTrace.getEntity().isInstance(MappedClasses.zm)
                ? new EntityLivingBase(rayTrace.getEntity()) : new EntityLivingBase(null);
        GuiScreen screen = Minecraft.currentScreen();
        if (target.isNull() && screen.isNull()) {
            this.cancelActive = false;
            return;
        }
        if (target.isNotNull() && player.b$src$Z$fqlxe4() && target.V$src$I$fk0dv5() > 12) {
            if (!((HitSelect)this.getParent()).shouldTrigger()) {
                this.cooldownTicks = (int)COOLDOWN_TICKS;
            }
            this.cancelActive = true;
            return;
        }
        this.cancelActive = false;
    }

    public boolean isCancelActive() {
        return this.cancelActive;
    }
}
