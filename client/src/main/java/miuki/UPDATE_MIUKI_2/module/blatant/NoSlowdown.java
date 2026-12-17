package miuki.su.module.blatant;

import miuki.su.MiukiClient;
import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPacketReceive;
import miuki.su.event.impl.EventPreMotion;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.module.combat.Sprint;
import miuki.su.unmap.ItemLimitData;
import miuki.su.value.BooleanValue;
import miuki.su.value.LimitValue;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.Packet;
import miuki.su.wrapper.impl.SPacketEntityVelocity;

public class NoSlowdown
extends Mod {
    private boolean pendingVelocity;
    private final BooleanValue limitItems = BooleanValue.create(this, "Limit Items", false, "Limits to whitelisted items only.");
    private final LimitValue whitelist = LimitValue.create(this, "noslowdown-whitelist", "Whitelisted", LimitValue.ALLOW_LIST_COLOR, new ItemLimitData("swords"));
    private static final long MOD_ID = -7214429765927550220L;

    @Override
    public boolean isBlatantMod() {
        return true;
    }

    public NoSlowdown() {
        super("NoSlowdown", (int)MOD_ID, Category.HIDDEN, "Prevents slowing down when\nblocking or using items.");
        this.limitItems.addDependentValues(this.whitelist);
        this.addValue(this.limitItems, this.whitelist);
    }

    @EventHandler
    public void onPacketReceive(EventPacketReceive eventPacketReceive) {
        Packet packet = eventPacketReceive.getPacket();
        if (packet.isInstance(MappedClasses.qe)) {
            this.pendingVelocity = true;
        }
        if (packet.isInstance(MappedClasses.YX)) {
            SPacketEntityVelocity velocityPacket = new SPacketEntityVelocity(packet);
            EntityPlayerSP localPlayer = Minecraft.thePlayer();
            if (localPlayer.isNotNull() && velocityPacket.getEntityId() == localPlayer.S()) {
                this.pendingVelocity = true;
            }
        }
    }

    @EventHandler
    public void onMotionUpdate(EventPreMotion eventPreMotion) {
        EntityPlayerSP localPlayer = Minecraft.thePlayer();
        if (this.pendingVelocity) {
            if (localPlayer.b$src$Z$fqlxe4()) {
                this.pendingVelocity = false;
            }
            return;
        }
        if (localPlayer.h$src$Z$ftwoya()) {
            return;
        }
        double forwardInput = localPlayer.movementInput().D();
        double strafeInput = localPlayer.movementInput().T();
        float yaw = localPlayer.J();
        if (!(!localPlayer.l$src$Z$1io4duf() || this.limitItems.getEffectiveValue().booleanValue() && !this.whitelist.matches(localPlayer.getHeldItemHand()) || Math.abs(strafeInput) != (double)0.2f && Math.abs(forwardInput) != (double)0.2f)) {
            if (MiukiClient.INSTANCE.getModManager().getState(Sprint.class)) {
                localPlayer.R(true);
            }
            if (Math.abs(strafeInput) == (double)0.2f) {
                if (strafeInput > 0.0) {
                    localPlayer.movementInput().M(1.0f);
                } else if (strafeInput < 0.0) {
                    localPlayer.movementInput().M(-1.0f);
                }
            }
            if (Math.abs(forwardInput) == (double)0.2f) {
                if (forwardInput > 0.0) {
                    localPlayer.movementInput().B(1.0f);
                } else if (forwardInput < 0.0) {
                    localPlayer.movementInput().B(-1.0f);
                }
            }
            if (Math.abs(localPlayer.movementInput().T()) != 1.0f && forwardInput > 0.0) {
                forwardInput *= localPlayer.B$src$Z$f90iek() ? (double)1.3f : 1.0;
            }
            strafeInput *= forwardInput != 0.0 ? 0.5 : 0.85;
            localPlayer.r(forwardInput * Math.cos(Math.toRadians(yaw + 90.0f)) + strafeInput * Math.sin(Math.toRadians(yaw + 90.0f)));
            localPlayer.i(forwardInput * Math.sin(Math.toRadians(yaw + 90.0f)) - strafeInput * Math.cos(Math.toRadians(yaw + 90.0f)));
        }
    }

}

