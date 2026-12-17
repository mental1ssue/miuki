package miuki.su.event.impl;

import miuki.su.MiukiClient;
import miuki.su.event.Event;
import miuki.su.event.EventListeners;
import miuki.su.module.world.XRay;
import miuki.su.wrapper.impl.Block;

public class EventBlockShouldRender
extends Event {
    private final Block block;
    private static final EventListeners EVENT_LISTENERS = new EventListeners();

    public EventBlockShouldRender(Object blockHandle) {
        this.block = new Block(blockHandle);
    }

    @Override
    public boolean fire() {
        XRay xRay = MiukiClient.INSTANCE.getModManager().getXRayModule();
        if (xRay == null || !xRay.boolean_r()) {
            return false;
        }
        xRay.onBlockSideRender(this);
        return this.isCanceled();
    }

    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }

    public Block getBlock() {
        return this.block;
    }


    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }
}

