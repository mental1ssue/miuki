package miuki.su.event.impl;

import miuki.su.Vape;
import miuki.su.event.Event;
import miuki.su.event.EventListeners;

public class EventBlockLayerOverrideFallback
extends Event {
    private static final EventListeners EVENT_LISTENERS = new EventListeners();

    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }


    @Override
    public boolean fire() {
        if (!Vape.INSTANCE.isEnabled()) {
            this.setCancelled(true);
        }
        return super.fire();
    }

    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }
}

