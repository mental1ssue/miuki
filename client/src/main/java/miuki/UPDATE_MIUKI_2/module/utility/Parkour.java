package miuki.su.module.utility;

import miuki.su.MiukiClient;
import miuki.su.config.ClientSettings;
import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPrePlayerTick;
import miuki.su.input.KeyBindingHelper;
import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.module.render.Freecam;
import miuki.su.wrapper.impl.AxisAlignedBB;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.ForgeVersion;
import miuki.su.wrapper.impl.KeyBinding;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.MovementInput;
import java.util.List;

public class Parkour
extends Mod {
    private boolean jumpPending;
    private boolean jumpKeyWasPressed;
    private static final long MODULE_ID = -6495356621742786881L;

    public Parkour() {
        super("Parkour", (int)MODULE_ID, Category.WORLD, "Jumps for you at the edge of blocks.");
    }


    @EventHandler
    public void onTick(EventPrePlayerTick event) {
        if (MiukiClient.INSTANCE.getModManager().getState(Freecam.class)) {
            return;
        }
        KeyBinding keyBinding = Minecraft.gameSettings().O();
        EntityPlayerSP localPlayer = Minecraft.thePlayer();
        if (this.jumpPending) {
            if (!this.jumpKeyWasPressed) {
                KeyBindingHelper.updateKeyBinding(keyBinding, false, false);
            }
            this.jumpPending = false;
            this.jumpKeyWasPressed = false;
            return;
        }
        if (keyBinding.isKeyDown()) {
            return;
        }
        MovementInput movementInput = localPlayer.movementInput();
        boolean movingForward = movementInput.D() > 0.0f
                || ClientSettings.isPhysicalKeyDown(Minecraft.gameSettings().Y());
        if (movingForward && localPlayer.b$src$Z$fqlxe4()) {
            AxisAlignedBB boundingBox;
            if (ForgeVersion.MC_1_8_9.d()) {
                boundingBox = localPlayer.R$src$Lgg_vape_wrapper_impl_AxisAlignedBB_$r19dfl();
            } else {
                AxisAlignedBB currentBox = localPlayer.R$src$Lgg_vape_wrapper_impl_AxisAlignedBB_$r19dfl();
                boundingBox = currentBox.copy();
            }
            double distance = 0.0;
            double yaw = localPlayer.J();
            double yawOffset = 90.0;
            double offsetX = Math.cos(Math.toRadians(yaw + yawOffset)) * distance;
            double offsetZ = Math.sin(Math.toRadians(yaw + yawOffset)) * distance;
            double offsetY = -0.1;
            AxisAlignedBB offsetBox = boundingBox.k(offsetX, offsetY, offsetZ);
            List<?> nearCollisions = Minecraft.theWorld().i(localPlayer, offsetBox);
            distance = 1.0;
            offsetX = Math.cos(Math.toRadians(yaw + yawOffset)) * distance;
            offsetZ = Math.sin(Math.toRadians(yaw + yawOffset)) * distance;
            offsetY = -0.1;
            offsetBox = boundingBox.k(offsetX, offsetY, offsetZ);
            List<?> farCollisions = Minecraft.theWorld().i(localPlayer, offsetBox);
            int nearCount = nearCollisions.size();
            int farCount = farCollisions.size();
            if (nearCount == 0 && farCount == 0) {
                this.jumpKeyWasPressed = keyBinding.u();
                KeyBindingHelper.setPressedAndTick(keyBinding, true);
                this.jumpPending = true;
            }
        }
    }
}

