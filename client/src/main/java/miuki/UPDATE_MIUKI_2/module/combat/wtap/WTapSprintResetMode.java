package miuki.su.module.combat.wtap;

import miuki.su.config.ClientSettings;
import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventClickMouse;
import miuki.su.event.impl.EventPacketReceive;
import miuki.su.event.impl.EventPlayerUseItem;
import miuki.su.event.impl.EventPreTick;
import miuki.su.event.impl.EventRightClickMouse;
import miuki.su.event.impl.EventSendClickBlockToController;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.Mod;
import miuki.su.module.SubModule;
import miuki.su.combat.AttackPacketTimingTracker;
import miuki.su.module.combat.HitSelect;
import miuki.su.rotation.RotationManager;
import miuki.su.unmap.ModeOption;
import miuki.su.value.ModeValue;
import miuki.su.wrapper.impl.Entity;
import miuki.su.wrapper.impl.EntityLivingBase;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.Packet;
import miuki.su.wrapper.impl.RayTraceResult;
import miuki.su.wrapper.impl.SPacketEntityVelocity;

public class WTapSprintResetMode
extends SubModule<HitSelect> {
    private final ModeValue preference;
    private final ModeOption criticalHitsOption;
    private int velocityTicks = 0;
    private boolean pendingTimestampUpdate;
    private static final long VELOCITY_RESET_TICKS = 988881679777005575L;
    private final ModeOption kbReductionOption = new ModeOption("KB reduction");
    private long lastResetTime;
    private boolean cancelUse = true;

    public WTapSprintResetMode(Mod mod, String string) {
        super(mod, string);
        this.criticalHitsOption = new ModeOption("Critical hits");
        this.preference = ModeValue.create((Object)this, "Preference", this.kbReductionOption, this.kbReductionOption, this.criticalHitsOption);
        this.preference.setDescription("KB reduction: Favors knockback reduction\nCritical hits: Favors critical hit frequency");
        this.addValue(this.preference);
    }

    @EventHandler
    public void onPlayerUseItem(EventPlayerUseItem eventPlayerUseItem) {
        if (this.cancelUse) {
            eventPlayerUseItem.setCancelled(true);
        }
    }

    private boolean isMovingTowardTarget(Entity entity) {
        double deltaX = entity.z() - Minecraft.thePlayer().z();
        double deltaZ = entity.h() - Minecraft.thePlayer().h();
        return deltaX < 0.0 == Minecraft.thePlayer().t() < 0.0
                && deltaZ < 0.0 == Minecraft.thePlayer().T() < 0.0;
    }

    @EventHandler
    public void onRightClickMouse(EventRightClickMouse eventRightClickMouse) {
        if (this.cancelUse) {
            eventRightClickMouse.setCancelled(true);
        }
    }

    @EventHandler
    public void onPacketReceive(EventPacketReceive eventPacketReceive) {
        SPacketEntityVelocity velocityPacket;
        if (eventPacketReceive.getPacketInstance() == null) {
            return;
        }
        if (Minecraft.thePlayer().isNull()) {
            return;
        }
        Packet packet = eventPacketReceive.getPacket();
        boolean velocityReceived = false;
        if (packet.isInstance(MappedClasses.qe)) {
            velocityReceived = true;
        } else if (packet.isInstance(MappedClasses.YX)
                && (velocityPacket = new SPacketEntityVelocity(packet)).getEntityId() == Minecraft.thePlayer().S()) {
            velocityReceived = true;
        }
        if (velocityReceived) {
            this.velocityTicks = (int)VELOCITY_RESET_TICKS;
        }
    }

    private boolean prefersKnockbackReduction() {
        return this.preference.getValue() == this.kbReductionOption;
    }

    @EventHandler
    public void onClickMouse(EventClickMouse eventClickMouse) {
        RayTraceResult rayTrace;
        if (!((HitSelect)this.getParent()).shouldTrigger()) {
            return;
        }
        boolean airborneAfterVelocity = false;
        if (this.velocityTicks > 0) {
            --this.velocityTicks;
            if (eventClickMouse.getThePlayer().b$src$Z$fqlxe4()) {
                this.velocityTicks = 0;
            }
            if (this.prefersKnockbackReduction()) {
                return;
            }
            if (eventClickMouse.getThePlayer().q() > 0.0) {
                airborneAfterVelocity = true;
            } else if (!eventClickMouse.getThePlayer().b$src$Z$fqlxe4()) {
                return;
            }
        }
        if ((rayTrace = RotationManager.INSTANCE.getExtendedReachRayTrace()).isNotNull()
                && rayTrace.getEntity().isInstance(MappedClasses.zm)) {
            EntityLivingBase target = new EntityLivingBase(rayTrace.getEntity());
            if (!this.isMovingTowardTarget(target)) {
                return;
            }
            if (!airborneAfterVelocity) {
                AttackPacketTimingTracker timingTracker = AttackPacketTimingTracker.INSTANCE;
                int expectedHurtTime = timingTracker.getExpectedHurtTimeTicks();
                int upperHurtTime = expectedHurtTime + 1;
                if (target.c$src$I$15a9iwo() <= expectedHurtTime) {
                    if (System.currentTimeMillis() - this.lastResetTime >= timingTracker.getAverageHitDelay() * 2L) {
                        this.pendingTimestampUpdate = true;
                        return;
                    }
                }
                if (target.c$src$I$15a9iwo() > expectedHurtTime
                        && target.c$src$I$15a9iwo() <= upperHurtTime) {
                    return;
                }
            }
            eventClickMouse.setCancelled(true);
            this.cancelUse = true;
            ClientSettings.applyAttackEffects(target);
        }
    }

    @EventHandler
    public void onTick(EventPreTick eventPreTick) {
        if (this.pendingTimestampUpdate) {
            this.lastResetTime = System.currentTimeMillis();
            this.pendingTimestampUpdate = false;
        }
        this.cancelUse = false;
    }

    @EventHandler
    public void onSendClickBlockToController(EventSendClickBlockToController eventSendClickBlockToController) {
        if (this.cancelUse) {
            eventSendClickBlockToController.setCancelled(true);
        }
    }

}
