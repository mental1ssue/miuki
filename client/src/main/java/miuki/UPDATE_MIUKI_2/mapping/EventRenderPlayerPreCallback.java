package miuki.su.mapping;

import miuki.su.event.impl.EventRenderPlayerPre;
import miuki.su.mapping.AbstractEventRenderPlayerCallback;

public class EventRenderPlayerPreCallback
extends AbstractEventRenderPlayerCallback {

    public static void call(Object object, Object object2, Object object3) {
        if (!AbstractEventRenderPlayerCallback.access$000(object)) {
            return;
        }
        new EventRenderPlayerPre(object, object2, object3).fire();
    }
}

