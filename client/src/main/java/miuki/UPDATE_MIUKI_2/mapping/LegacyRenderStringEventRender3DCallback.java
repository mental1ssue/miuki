package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.mapping.EventRender3DCallback;
import miuki.su.mapping.InsertedCallbackMarker;
import miuki.su.render.OffscreenRenderContext;
import miuki.su.wrapper.impl.Minecraft;

public class LegacyRenderStringEventRender3DCallback
extends InsertedCallbackMarker {
    private static final String b = "hand";

    private static Exception a(Exception exception) {
        return exception;
    }

    public static void call(String string) {
        if (string.equals(b) && !OffscreenRenderContext.isRenderingOffscreen()) {
            float f = Minecraft.getTimer().renderPartialTicks();
            EventRender3DCallback eventRender3DCallback = new EventRender3DCallback(f);
            try {
                eventRender3DCallback.fire();
            }
            catch (Exception exception) {
                MiukiClient.logThrowable(exception);
            }
        }
    }
}
