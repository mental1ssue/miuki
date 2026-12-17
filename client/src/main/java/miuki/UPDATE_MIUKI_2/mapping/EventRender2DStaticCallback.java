package miuki.su.mapping;

import miuki.su.event.impl.EventRender2D;
import miuki.su.mapping.InsertedCallbackMarker;

public class EventRender2DStaticCallback
extends InsertedCallbackMarker {
    public static void call() {
        EventRender2D.create();
    }
}

