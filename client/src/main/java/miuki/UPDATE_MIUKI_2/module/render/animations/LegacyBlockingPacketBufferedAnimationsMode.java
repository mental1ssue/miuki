package miuki.su.module.render.animations;

import miuki.su.event.EventHandler;
import miuki.su.event.EventPriority;
import miuki.su.event.impl.EventPacketSend;
import miuki.su.event.impl.EventPreTick;
import miuki.su.event.impl.EventTickBase;
import miuki.su.input.InputEventDispatcher;
import miuki.su.input.KeyBindingInputState;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.Mod;
import miuki.su.combat.AttackPacketTimingTracker;
import miuki.su.module.control.PrimaryActionControlClaim;
import miuki.su.module.control.SharedModuleControlClaims;
import miuki.su.module.render.Animations;
import miuki.su.utils.ItemStackScoreUtil;
import miuki.su.utils.TimerUtil;
import miuki.su.utils.network.PacketDispatchGuard;
import miuki.su.value.RandomValue;
import miuki.su.wrapper.impl.CPacketPlayerDigging;
import miuki.su.wrapper.impl.EntityLivingBase;
import miuki.su.wrapper.impl.ForgeVersion;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.NetHandlerPlayClientImpl;
import miuki.su.wrapper.impl.NetworkManager;
import miuki.su.wrapper.impl.Packet;
import miuki.su.wrapper.impl.PlayerDiggingAction;
import java.util.LinkedList;
import java.util.Queue;

public class LegacyBlockingPacketBufferedAnimationsMode
extends AnimationsMode {
    private final Queue<EventPacketSend> queuedPackets;
    private int delayMillis;
    private final PrimaryActionControlClaim primaryActionClaim;
    private boolean blockCycleCompleted;
    private final TimerUtil bufferTimer;
    private boolean blocking;
    private final RandomValue delay;
    private boolean bufferingPackets;
    private final PacketDispatchGuard dispatchGuard = PacketDispatchGuard.b;

    @EventHandler
    public void onTick(EventPreTick event) {
        if (Minecraft.thePlayer().isNull()) {
            return;
        }
        if (!InputEventDispatcher.getInstance().getFocusState().isFocused()) {
            return;
        }
        if (this.findTarget() != null) {
            boolean shouldBlock = this.isHoldingSword();
            if (((Animations)this.getParent()).requiresMouseDown() && !miuki.su.config.ClientSettings.isUseItemButtonDown()) {
                shouldBlock = false;
            }
            if (event.getThePlayer().c$src$I$15a9iwo() > AttackPacketTimingTracker.INSTANCE.getExpectedHurtTimeTicks() + 1) {
                this.setBlocking(false);
                this.blockCycleCompleted = false;
                return;
            }
            if (shouldBlock) {
                if (this.bufferingPackets && this.bufferTimer.hasTimeElapsed(this.delayMillis - 50)) {
                    this.setBlocking(true);
                    return;
                }
                if (!this.blockCycleCompleted) {
                    if (!this.blocking) {
                        this.setBlocking(true);
                    } else {
                        this.setBlocking(false);
                        this.blockCycleCompleted = true;
                    }
                } else if (!this.blocking && !event.getThePlayer().o$src$Z$1iprrmi()) {
                    this.blockCycleCompleted = false;
                }
            } else if (this.blocking) {
                this.setBlocking(false);
                this.blockCycleCompleted = false;
            }
            return;
        }
        if (this.isHoldingSword() && ((Animations)this.getParent()).requiresMouseDown() && ((Animations)this.getParent()).ignoreManualBlock.getEffectiveValue().booleanValue() && !this.bufferingPackets && miuki.su.config.ClientSettings.isUseItemButtonDown() && Minecraft.thePlayer().o$src$Z$1iprrmi()) {
            KeyBindingInputState.sendRightButtonUp();
            this.blocking = false;
            this.blockCycleCompleted = false;
            return;
        }
        if (event.getThePlayer().c$src$I$15a9iwo() > AttackPacketTimingTracker.INSTANCE.getExpectedHurtTimeTicks() + 1) {
            this.setBlocking(false);
            this.blockCycleCompleted = false;
            return;
        }
        if (this.blocking) {
            this.setBlocking(false);
            this.blockCycleCompleted = false;
        }
    }

    @Override
    public boolean isBlocking() {
        return this.blocking;
    }

    public void setBlocking(boolean blocking) {
        if (this.blocking != blocking) {
            this.blocking = blocking;
            if (blocking) {
                KeyBindingInputState.sendRightButtonDown();
            } else {
                KeyBindingInputState.sendRightButtonUp();
            }
        }
    }

    private boolean isReleaseUseItemPacket(Packet packet) {
        if (packet.isInstance(MappedClasses.DN)) {
            CPacketPlayerDigging diggingPacket = new CPacketPlayerDigging(packet);
            return ForgeVersion.MC_1_8_9.d() ? diggingPacket.getAction().equals(PlayerDiggingAction.releaseUseItem()) : diggingPacket.getLegacyActionId() == 5;
        }
        return false;
    }

    private void flushPackets() {
        if (!Thread.currentThread().equals(EventTickBase.PRE_TICK_EXECUTOR.getOwnerThread())) {
            return;
        }
        NetHandlerPlayClientImpl connection = Minecraft.thePlayer().sendQueue();
        NetworkManager networkManager = connection.a();
        PacketDispatchGuard.b(networkManager, this::flushQueuedPackets);
    }

    @Override
    public String getDetailedSuffix() {
        String displayText = "Lag " + this.delay.getDisplayValue() + "ms";
        if (this.bufferingPackets) {
            displayText = "\u00a7c" + displayText;
        }
        return displayText;
    }


    @EventHandler(priority=EventPriority.LOWEST)
    public void onPacketSend(EventPacketSend event) {
        if (event.isCanceled()) {
            return;
        }
        if (event.wasModified()) {
            return;
        }
        Packet packet = event.getPacket();
        if (this.dispatchGuard.R(packet)) {
            return;
        }
        if (Minecraft.thePlayer().isNull() || packet.isInstance(MappedClasses.VP)) {
            return;
        }
        if (!Thread.currentThread().equals(EventTickBase.PRE_TICK_EXECUTOR.getOwnerThread())) {
            return;
        }
        if (this.bufferingPackets) {
            boolean targetLost = this.findTarget() == null || !this.isHoldingSword();
            if (targetLost || this.bufferTimer.hasTimeElapsed(this.delayMillis)) {
                this.flushPackets();
                this.bufferingPackets = false;
                this.blockCycleCompleted = false;
            } else {
                this.queuedPackets.add(event);
                event.setCancelled(true);
            }
            return;
        }
        if (this.isReleaseUseItemPacket(packet)) {
            this.primaryActionClaim.markClaimed();
            this.queuedPackets.add(event);
            event.setCancelled(true);
            this.bufferingPackets = true;
            this.delayMillis = (int)this.delay.getRandomValue();
            this.bufferTimer.reset();
        }
        if (!this.bufferingPackets && this.queuedPackets.isEmpty()) {
            this.primaryActionClaim.clearClaimed();
            this.dispatchGuard.J(packet);
        }
    }

    public EntityLivingBase findTarget() {
        Animations parent = (Animations)this.getParent();
        return parent.findTarget((Double)parent.targetAngle.getValue(), (Double)parent.targetDistance.getValue());
    }

    private boolean isHoldingSword() {
        if (Minecraft.currentScreen().isNotNull()) {
            return false;
        }
        return Minecraft.thePlayer().getHeldItemHand().isNotNull() && ItemStackScoreUtil.h(Minecraft.thePlayer().getHeldItemHand().getItem());
    }

    private void flushQueuedPackets() {
        for (EventPacketSend event : this.queuedPackets) {
            this.dispatchGuard.o(event);
        }
        this.queuedPackets.clear();
    }

    public LegacyBlockingPacketBufferedAnimationsMode(Mod parent, String name) {
        super(parent, name);
        this.queuedPackets = new LinkedList<EventPacketSend>();
        this.delay = RandomValue.create(this, "Delay", "#", "", 0.0, 50.0, 100.0, 500.0);
        this.bufferTimer = new TimerUtil();
        this.primaryActionClaim = SharedModuleControlClaims.primaryAction;
        this.addValue(this.delay);
        this.primaryActionClaim.setPriority(this, 5);
    }
}
