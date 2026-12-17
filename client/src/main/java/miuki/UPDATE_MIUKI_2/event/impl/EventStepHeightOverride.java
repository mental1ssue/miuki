package miuki.su.event.impl;

import miuki.su.event.impl.EventStep;

public class EventStepHeightOverride
extends EventStep {
    private final float realHeight;

    public EventStepHeightOverride(Object entityHandle, double heightOffset) {
        super(entityHandle);
        this.realHeight = (float)(1.0 + heightOffset);
    }

    @Override
    public double getRealHeight() {
        return this.realHeight;
    }
}
