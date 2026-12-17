package miuki.su.event.impl;

import miuki.su.event.Event;
import miuki.su.event.EventListeners;
import miuki.su.mapping.MappedClasses;
import miuki.su.wrapper.impl.EntityLivingBase;
import org.jetbrains.annotations.Nullable;

public class EventLivingTravelBase
extends Event {
    private final Object entityHandle;
    @Nullable
    private EntityLivingBase entity;
    private static final EventListeners EVENT_LISTENERS = new EventListeners();

    @Override
    public boolean fire() {
        if (!MappedClasses.z5.isInstance(this.entityHandle)) {
            return false;
        }
        return super.fire();
    }

    public EntityLivingBase getEntity() {
        if (this.entity == null) {
            this.entity = new EntityLivingBase(this.entityHandle);
        }
        return this.entity;
    }


    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }

    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }

    public EventLivingTravelBase(Object entityHandle) {
        this.entityHandle = entityHandle;
    }
}

