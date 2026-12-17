package miuki.su.event.impl;

import miuki.su.MiukiClient;
import miuki.su.event.Event;
import miuki.su.event.EventListeners;
import miuki.su.module.world.XRay;

public class EventBlockRenderLayerGate
extends Event {
    private static final EventListeners EVENT_LISTENERS = new EventListeners();

    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }


    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }

    @Override
    public boolean fire() {
        XRay xRay = MiukiClient.INSTANCE.getModManager().getXRayModule();
        return xRay != null && xRay.boolean_r();
    }
}
