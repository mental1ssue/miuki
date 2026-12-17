package miuki.su.module.render.animations;

import miuki.su.config.ClientSettings;
import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventMouseButton;
import miuki.su.module.Mod;
import miuki.su.module.render.Animations;
import miuki.su.module.render.animations.AnimationsMode;
import miuki.su.rotation.RotationManager;
import miuki.su.utils.ItemStackScoreUtil;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.ItemStack;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.RayTraceResult;
import miuki.su.wrapper.impl.RayTraceResult_type;

public class SwordUseMouseGuardAnimationsMode
extends AnimationsMode {
    private int targetStreak = 1;

    public SwordUseMouseGuardAnimationsMode(Mod parent, String name) {
        super(parent, name);
    }

    @Override
    public boolean isBlocking() {
        return this.shouldBlock();
    }

    @EventHandler
    public void onMouseButton(EventMouseButton event) {
        if (!((Animations)this.getParent()).isHoldingSword()) {
            return;
        }
        int buttonBinding = -100 + event.getButton();
        if (event.getButtonState() && buttonBinding == Minecraft.gameSettings().b$src$Lgg_vape_wrapper_impl_KeyBinding_$1yi3362().getKeyCode() && ((Animations)this.getParent()).requiresMouseDown() && ClientSettings.isAttackButtonDown()) {
            event.setCancelled(true);
            return;
        }
    }


    private boolean shouldBlockSwordUse() {
        if (((Animations)this.getParent()).requiresMouseDown() && !ClientSettings.isUseItemButtonDown()) {
            return false;
        }
        boolean shouldBlock = true;
        EntityPlayerSP player = Minecraft.thePlayer();
        ItemStack itemStack = player.B$src$Lgg_vape_wrapper_impl_ItemStack_$impdvt();
        if (itemStack.isNull() || itemStack.getItem().isNull() || !ItemStackScoreUtil.h(itemStack.getItem())) {
            return false;
        }
        boolean targetingEntity = false;
        RayTraceResult rayTraceResult = RotationManager.INSTANCE.getExtendedReachRayTrace();
        if (rayTraceResult.isNotNull() && rayTraceResult.getTypeOfHit().equals(RayTraceResult_type.entity())) {
            targetingEntity = true;
        }
        if (this.targetStreak != 1 || !targetingEntity) {
            shouldBlock = false;
            int maxTargetStreak = 3;
            if (this.targetStreak >= maxTargetStreak) {
                this.targetStreak = 0;
            }
        }
        this.targetStreak = targetingEntity ? ++this.targetStreak : 1;
        return shouldBlock;
    }

    @Override
    public boolean shouldBlock() {
        return this.shouldBlockSwordUse();
    }
}
