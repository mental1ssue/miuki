package miuki.su.mapping;

import miuki.su.mapping.InsertedCallbackMarker;
import miuki.su.utils.render.RenderBatchManager;

public class RenderBatchFlushCallbackMarker
extends InsertedCallbackMarker {
    public static void call() {
        RenderBatchManager.getInstance().refreshTargetFramebuffer();
    }
}

