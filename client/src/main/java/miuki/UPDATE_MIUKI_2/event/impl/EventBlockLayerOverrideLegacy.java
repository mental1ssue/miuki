package miuki.su.event.impl;

import miuki.su.event.impl.EventBlockLayerOverride;

public class EventBlockLayerOverrideLegacy
extends EventBlockLayerOverride {
    @Override
    public boolean fire() {
        return super.fire();
    }

    public EventBlockLayerOverrideLegacy(Object blockHandle) {
        super(blockHandle);
    }
}
