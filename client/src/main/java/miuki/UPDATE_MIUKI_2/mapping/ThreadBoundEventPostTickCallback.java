package miuki.su.mapping;

import miuki.su.event.impl.EventThreadBoundPostTick;
import miuki.su.event.impl.EventTickBase;
import miuki.su.mapping.ThreadBoundTickCallbackBase;

public class ThreadBoundEventPostTickCallback
extends ThreadBoundTickCallbackBase {
    public static void call() {
        if (Thread.currentThread().equals(EventTickBase.PRE_TICK_EXECUTOR.getOwnerThread())) {
            new EventThreadBoundPostTick().fire();
        }
    }

}

