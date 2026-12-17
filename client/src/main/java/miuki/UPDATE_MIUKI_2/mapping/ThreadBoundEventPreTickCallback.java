package miuki.su.mapping;

import miuki.su.event.impl.EventThreadBoundPreTick;
import miuki.su.event.impl.EventTickBase;
import miuki.su.mapping.ThreadBoundTickCallbackBase;

public class ThreadBoundEventPreTickCallback
extends ThreadBoundTickCallbackBase {
    public static void call() {
        if (Thread.currentThread().equals(EventTickBase.PRE_TICK_EXECUTOR.getOwnerThread())) {
            new EventThreadBoundPreTick().fire();
        }
    }

}

