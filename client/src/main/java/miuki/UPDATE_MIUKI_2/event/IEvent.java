package miuki.su.event;

import miuki.su.event.EventBus;
import miuki.su.event.EventListeners;

public interface IEvent {
    public EventListeners getListeners();

    default public boolean fire() {
        EventBus.getInstance().post(this);
        return true;
    }
}

