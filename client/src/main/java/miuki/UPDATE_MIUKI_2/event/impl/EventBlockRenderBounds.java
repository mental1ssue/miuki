package miuki.su.event.impl;

import miuki.su.MiukiClient;
import miuki.su.event.Event;
import miuki.su.event.EventListeners;
import miuki.su.module.world.XRay;
import miuki.su.wrapper.impl.Block;
import miuki.su.wrapper.impl.RenderBlocks;

public class EventBlockRenderBounds
extends Event {
    private final RenderBlocks renderBlocks;
    private static final EventListeners EVENT_LISTENERS = new EventListeners();
    private final Block block;

    public RenderBlocks getRenderBlocks() {
        return this.renderBlocks;
    }

    public EventBlockRenderBounds(Object renderBlocksHandle, Object blockHandle) {
        this.renderBlocks = new RenderBlocks(renderBlocksHandle);
        this.block = new Block(blockHandle);
    }

    public Block getBlock() {
        return this.block;
    }

    @Override
    public boolean fire() {
        XRay xRay = MiukiClient.INSTANCE.getModManager().getXRayModule();
        if (xRay == null || !xRay.boolean_r()) {
            return false;
        }
        xRay.onAmbientOcclusion(this);
        return this.isCanceled();
    }


    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }

    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }
}

