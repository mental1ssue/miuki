package miuki.su.event.impl;

import miuki.su.event.impl.EventEntityRendererMouseUpdateBase;
import miuki.su.wrapper.impl.DeltaTracker;

public class EventEntityRendererMouseUpdate
extends EventEntityRendererMouseUpdateBase {
    private final float partialTicks;

    public EventEntityRendererMouseUpdate(Object deltaTrackerHandle) {
        this.partialTicks = new DeltaTracker(deltaTrackerHandle).getGameTimeDeltaPartialTick(true);
    }

    public float getPartialTicks() {
        return this.partialTicks;
    }
}
