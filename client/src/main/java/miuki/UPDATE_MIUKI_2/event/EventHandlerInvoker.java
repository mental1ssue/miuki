package miuki.su.event;

import miuki.su.event.EventListener;
import miuki.su.event.GeneratedEventHandlerInvoker;
import miuki.su.event.IEvent;
import miuki.su.event.ReflectiveEventHandlerInvoker;
import java.lang.reflect.Method;

public interface EventHandlerInvoker {
    public <T extends IEvent> void invoke(T event);

    public static EventHandlerInvoker create(EventListener listener, Class<? extends IEvent> eventType, Method method) {
        try {
            return new GeneratedEventHandlerInvoker(listener, eventType, method);
        }
        catch (Throwable throwable) {
            return new ReflectiveEventHandlerInvoker(listener, eventType, method);
        }
    }
}
