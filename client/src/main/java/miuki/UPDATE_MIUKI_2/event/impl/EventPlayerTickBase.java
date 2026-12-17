package miuki.su.event.impl;

import miuki.su.event.Event;
import miuki.su.event.EventListeners;
import miuki.su.mapping.MappedClasses;
import miuki.su.wrapper.impl.EntityPlayer;

public class EventPlayerTickBase
extends Event {
    private final Object playerHandle;
    private static final EventListeners EVENT_LISTENERS = new EventListeners();
    private EntityPlayer player;

    EventPlayerTickBase(Object playerHandle) {
        this.playerHandle = playerHandle;
    }


    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }

    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }

    public EntityPlayer getPlayer() {
        if (this.player == null) {
            this.player = new EntityPlayer(this.playerHandle);
        }
        return this.player;
    }

    @Override
    public boolean fire() {
        if (!MappedClasses.z5.isInstance(this.playerHandle)) {
            return false;
        }
        return super.fire();
    }
}

