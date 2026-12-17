package miuki.su.event.impl;

import miuki.su.MiukiClient;
import miuki.su.event.Event;
import miuki.su.event.EventListeners;
import miuki.su.module.world.XRay;

public class EventVisGraphSetOpaqueCube
extends Event {
    private static final EventListeners EVENT_LISTENERS = new EventListeners();

    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }

    @Override
    public boolean fire() {
        XRay xRay = MiukiClient.INSTANCE.getModManager().getXRayModule();
        if (xRay == null || !xRay.boolean_r()) {
            return false;
        }
        this.setCancelled(true);
        return true;
    }

    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }

}

