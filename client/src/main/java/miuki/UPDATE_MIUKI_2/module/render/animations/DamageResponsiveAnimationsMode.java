package miuki.su.module.render.animations;

import miuki.su.event.EventHandler;
import miuki.su.event.EventPriority;
import miuki.su.event.impl.EventLivingUpdate;
import miuki.su.event.impl.EventMouseButton;
import miuki.su.event.impl.EventPreTick;
import miuki.su.event.impl.EventTickBase;
import miuki.su.event.impl.SyntheticAttackRequestEvent;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.Mod;
import miuki.su.combat.AttackPacketTimingTracker;
import miuki.su.module.render.Animations;
import miuki.su.rotation.RotationManager;
import miuki.su.wrapper.impl.EntityLivingBase;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.RayTraceResult;

public class DamageResponsiveAnimationsMode
extends AnimationsMode {
    private long releaseTime;
    private boolean damageTriggered;
    private boolean useKeyPressed;

    private void triggerUseForTarget(EntityPlayerSP player) {
        if (((Animations)this.getParent()).requiresMouseDown() && !miuki.su.config.ClientSettings.isUseItemButtonDown()) {
            return;
        }
        RayTraceResult rayTraceResult = RotationManager.INSTANCE.getExtendedReachRayTrace();
        if (rayTraceResult.isNotNull() && rayTraceResult.getEntity().isInstance(MappedClasses.zm)) {
            EntityLivingBase target = new EntityLivingBase(rayTraceResult.getEntity());
            int hurtTime = target.c$src$I$15a9iwo();
            int expectedHurtTime = AttackPacketTimingTracker.INSTANCE.getExpectedHurtTimeTicks() + 1;
            if (!this.useKeyPressed && !player.o$src$Z$1iprrmi() && hurtTime <= expectedHurtTime + 1 && hurtTime <= expectedHurtTime && ((Animations)this.getParent()).findDefaultTarget() != null) {
                this.setUseKeyPressed(true);
                this.releaseTime = System.currentTimeMillis() + 50L * (long)(expectedHurtTime + 1);
            }
        }
    }

    @EventHandler
    public void onTick(EventPreTick event) {
        if (Minecraft.thePlayer().isNull() || !((Animations)this.getParent()).isHoldingSword()) {
            return;
        }
        if (Minecraft.currentScreen().isNotNull()) {
            return;
        }
        EntityLivingBase target = ((Animations)this.getParent()).findDefaultTarget();
        boolean playerHurtTimeExpired = event.getThePlayer().c$src$I$15a9iwo() > AttackPacketTimingTracker.INSTANCE.getExpectedHurtTimeTicks() + 1;
        boolean releaseTimeReached = this.releaseTime > 0L && System.currentTimeMillis() >= this.releaseTime;
        if (target == null || playerHurtTimeExpired || releaseTimeReached) {
            this.setUseKeyPressed(false);
            return;
        }
        if (((Animations)this.getParent()).requiresMouseDown() && !miuki.su.config.ClientSettings.isUseItemButtonDown()) {
            return;
        }
        int playerHurtTime = event.getThePlayer().c$src$I$15a9iwo();
        int expectedHurtTime = AttackPacketTimingTracker.INSTANCE.getExpectedHurtTimeTicks() + 2;
        boolean targetCanBeHit = target.c$src$I$15a9iwo() <= expectedHurtTime + 2;
        if (!(this.useKeyPressed && this.damageTriggered && targetCanBeHit || this.useKeyPressed || playerHurtTime > expectedHurtTime + 1 || playerHurtTime <= 0)) {
            this.setUseKeyPressed(true);
            this.damageTriggered = true;
            this.releaseTime = System.currentTimeMillis() + 50L * (long)expectedHurtTime;
        }
    }

    @Override
    public boolean shouldBlock() {
        return false;
    }

    @Override
    public boolean isBlocking() {
        return this.useKeyPressed;
    }


    public DamageResponsiveAnimationsMode(Mod parent, String name) {
        super(parent, name);
    }

    @EventHandler(priority=EventPriority.LOW)
    public void onSyntheticAttack(SyntheticAttackRequestEvent event) {
        if (event.isCanceled() || !((Animations)this.getParent()).isHoldingSword()) {
            return;
        }
        EntityPlayerSP player = Minecraft.thePlayer();
        if (player.isNull()) {
            return;
        }
        this.triggerUseForTarget(player);
    }

    public void setUseKeyPressed(boolean pressed) {
        if (this.useKeyPressed != pressed) {
            this.useKeyPressed = pressed;
            this.releaseTime = 0L;
            this.damageTriggered = false;
            Minecraft.gameSettings().b$src$Lgg_vape_wrapper_impl_KeyBinding_$1yi3362().setPressed(pressed);
        }
    }

    @EventHandler
    public void onLivingUpdate(EventLivingUpdate event) {
        if (!((Animations)this.getParent()).isHoldingSword()) {
            return;
        }
        this.releaseTime = System.currentTimeMillis();
        if (event.getEntity().getObject().equals(Minecraft.thePlayer().getObject())) {
            EventTickBase.PRE_TICK_EXECUTOR.execute(this::resetUseKey);
        }
    }

    @EventHandler
    public void onMouseButton(EventMouseButton event) {
        int buttonBinding = -100 + event.getButton();
        if (!event.getButtonState() || !((Animations)this.getParent()).isHoldingSword()) {
            return;
        }
        if (buttonBinding == Minecraft.gameSettings().b$src$Lgg_vape_wrapper_impl_KeyBinding_$1yi3362().getKeyCode() && ((Animations)this.getParent()).requiresMouseDown() && miuki.su.config.ClientSettings.isAttackButtonDown()) {
            event.setCancelled(true);
            return;
        }
        if (buttonBinding == Minecraft.gameSettings().F().getKeyCode()) {
            this.triggerUseForTarget(event.getThePlayer());
        }
    }

    private void resetUseKey() {
        this.setUseKeyPressed(false);
    }
}
