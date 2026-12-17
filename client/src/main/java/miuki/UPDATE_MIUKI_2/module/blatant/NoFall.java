package miuki.su.module.blatant;

import miuki.su.MiukiClient;
import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventMotion;
import miuki.su.event.impl.EventPostMotion;
import miuki.su.event.impl.EventPreMotion;
import miuki.su.input.KeyBindingHelper;
import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.unmap.ModeOption;
import miuki.su.unmap.ModeSelection;
import miuki.su.value.ModeValue;
import miuki.su.wrapper.impl.C03PacketPlayer;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.Minecraft;

public class NoFall
extends Mod {
    private final ModeValue mode;
    private static final long MODULE_ID = -4622334655389492929L;
    private final ModeOption antiCheatMode;
    private final ModeOption normalMode = new ModeOption("Normal");
    private float lastFallDistance;

    @EventHandler
    public void onMotionUpdate(EventPostMotion eventPostMotion) {
        EntityPlayerSP localPlayer = Minecraft.thePlayer();
        if (localPlayer.isNull() || localPlayer.getWorld().isNull() || localPlayer.M$src$Z$ff28xj() || localPlayer.C$src$Lgg_vape_wrapper_impl_ModelPlayer_$19uhx86().isCreativeMode() || localPlayer.C$src$Lgg_vape_wrapper_impl_ModelPlayer_$19uhx86().isFlying() || MiukiClient.INSTANCE.getModManager().getState(Fly.class)) {
            return;
        }
        if (this.mode.getValue() == this.normalMode) {
            boolean shouldCancelFall = (double)localPlayer.M$src$F$ff28gb() > 2.224 && localPlayer.q() < 0.0;
            if (shouldCancelFall) {
                localPlayer.U(false);
            }
        }
    }

    @Override
    public boolean isBlatantMod() {
        return true;
    }


    public NoFall() {
        super("NoFall", (int)MODULE_ID, Category.OTHER, "Prevents taking fall damage.\nThis may not bypass AntiCheats.");
        this.antiCheatMode = new ModeOption("AntiCheat");
        this.mode = ModeValue.create((Object)this, "Mode", "NoFall method to prevent you from taking fall damage.\nNormal - Works on vanilla/some anti-cheats (Does not Bypass AntiCheat)\nAntiCheat - Works and bypasses on various anti-cheats", (ModeSelection)this.normalMode, this.normalMode, this.antiCheatMode);
        this.addValue(this.mode);
    }

    @Override
    public String getSimpleSuffix() {
        return this.mode.getDisplayValue();
    }

    @EventHandler
    public void onMotionUpdate(EventPreMotion eventPreMotion) {
        EntityPlayerSP localPlayer = Minecraft.thePlayer();
        if (localPlayer.isNull() || localPlayer.getWorld().isNull() || localPlayer.M$src$Z$ff28xj() || localPlayer.C$src$Lgg_vape_wrapper_impl_ModelPlayer_$19uhx86().isCreativeMode() || localPlayer.C$src$Lgg_vape_wrapper_impl_ModelPlayer_$19uhx86().isFlying() || MiukiClient.INSTANCE.getModManager().getState(Fly.class)) {
            return;
        }
        if (this.mode.getValue() == this.normalMode) {
            boolean shouldCancelFall = (double)localPlayer.M$src$F$ff28gb() > 2.224 && localPlayer.q() < 0.0;
            if (shouldCancelFall) {
                EventMotion.setOnGround(true);
                localPlayer.L(1);
                if (Minecraft.gameSettings().O().isPressed()) {
                    KeyBindingHelper.setPressedAndTick(Minecraft.gameSettings().O(), false);
                }
            }
        }
        if (this.mode.getValue() == this.antiCheatMode) {
            if (this.lastFallDistance > localPlayer.M$src$F$ff28gb()) {
                this.lastFallDistance = 0.0f;
            }
            if ((double)localPlayer.M$src$F$ff28gb() > 2.124 && localPlayer.q() < 0.0 && localPlayer.M$src$F$ff28gb() >= 3.0f && localPlayer.M$src$F$ff28gb() - this.lastFallDistance > 3.0f) {
                this.lastFallDistance = localPlayer.M$src$F$ff28gb();
                localPlayer.sendQueue().addToSendQueue(C03PacketPlayer.create(true));
                localPlayer.sendQueue().addToSendQueue(C03PacketPlayer.create(false));
            }
        }
    }
}

