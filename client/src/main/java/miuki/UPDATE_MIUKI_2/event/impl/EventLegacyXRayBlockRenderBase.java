package miuki.su.event.impl;

import miuki.su.MiukiClient;
import miuki.su.event.Event;
import miuki.su.event.EventListeners;
import miuki.su.module.world.XRay;
import miuki.su.wrapper.impl.Block;
import miuki.su.wrapper.impl.Tessellator;

public class EventLegacyXRayBlockRenderBase
extends Event {
    private static boolean obfuscationState;
    private final Tessellator tessellator;
    private static final EventListeners EVENT_LISTENERS;
    private final Block block;

    public Tessellator getTessellator() {
        return this.tessellator;
    }

    @Override
    public boolean fire() {
        XRay xRay = MiukiClient.INSTANCE.getModManager().getXRayModule();
        if (xRay == null || !xRay.boolean_r()) {
            return false;
        }
        if (!xRay.isTargetBlock(this.block) && this.tessellator.w()) {
            this.tessellator.u(255, 255, 255, xRay.getOpacity());
        }
        return this.isCanceled();
    }

    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }

    public Block getBlock() {
        return this.block;
    }

    public static void setXRayObfuscationState(boolean state) {
        obfuscationState = state;
    }

    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }


    public EventLegacyXRayBlockRenderBase(Object blockHandle) {
        this.block = new Block(blockHandle);
        this.tessellator = Tessellator.getInstance();
    }

    public static boolean getXRayObfuscationState() {
        return obfuscationState;
    }

    public static boolean getObfuscationConstant() {
        boolean state = EventLegacyXRayBlockRenderBase.getXRayObfuscationState();
        return true;
    }

    static {
        EVENT_LISTENERS = new EventListeners();
        EventLegacyXRayBlockRenderBase.setXRayObfuscationState(false);
    }
}

