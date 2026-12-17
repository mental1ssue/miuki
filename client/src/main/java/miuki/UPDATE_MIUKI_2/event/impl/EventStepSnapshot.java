package miuki.su.event.impl;

import miuki.su.event.impl.EventStep;

public class EventStepSnapshot
extends EventStep {
    public EventStepSnapshot(Object entityHandle) {
        super(entityHandle);
        EventStep.storeOriginalStepHeight(this.getEntity().u());
    }
}
