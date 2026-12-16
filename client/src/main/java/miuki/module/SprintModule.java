package miuki.module;

import miuki.Miuki;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.potion.Potion;

/** Sprint: keeps you sprinting while you walk forward, so the sprint key is never needed. */
public final class SprintModule extends Module {
    public SprintModule() {
        super("Sprint", "Sprints automatically while moving forward", false);
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP p = mc.thePlayer;
        if (p == null || mc.theWorld == null || mc.currentScreen != null || p.isSprinting()) {
            return;
        }
        if (Miuki.scaffold != null && Miuki.scaffold.blocksSprint()) {
            return;
        }
        // same conditions the game itself uses to allow sprinting; it still cancels the sprint
        // by itself when you stop, hit a wall or run out of food
        boolean forward = p.movementInput != null && p.movementInput.moveForward >= 0.8f;
        boolean hunger = p.getFoodStats().getFoodLevel() > 6 || p.capabilities.allowFlying;
        if (forward && hunger && !p.isSneaking() && !p.isUsingItem() && !p.isCollidedHorizontally
                && !p.isPotionActive(Potion.blindness)) {
            p.setSprinting(true);
        }
    }

    @Override
    public void onDisable() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer != null && mc.thePlayer.isSprinting()
                && !mc.gameSettings.keyBindSprint.isKeyDown()) {
            mc.thePlayer.setSprinting(false);
        }
    }
}
