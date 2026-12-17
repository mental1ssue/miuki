package miuki.su.mapping;

import miuki.su.event.impl.EventPostTick;
import miuki.su.mapping.InsertedTickCallbackBase;

public class EventPostTickCallback
extends InsertedTickCallbackBase {
    public static void call() {
        new EventPostTick().fire();
    }
}

