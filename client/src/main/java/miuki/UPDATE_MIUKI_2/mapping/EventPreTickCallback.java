package miuki.su.mapping;

import miuki.su.event.impl.EventPreTick;
import miuki.su.mapping.InsertedTickCallbackBase;

public class EventPreTickCallback
extends InsertedTickCallbackBase {
    public static void call() {
        new EventPreTick().fire();
    }
}

