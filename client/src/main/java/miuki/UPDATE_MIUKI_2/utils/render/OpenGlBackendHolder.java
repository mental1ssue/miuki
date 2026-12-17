package miuki.su.utils.render;

import miuki.su.utils.render.BufferedOpenGlBackend;
import miuki.su.utils.render.GuiRenderPrimitives;
import miuki.su.utils.render.LegacyOpenGlBackend;
import miuki.su.utils.render.OpenGlBackend;

public class OpenGlBackendHolder {
    public static OpenGlBackend backend = GuiRenderPrimitives.d() ? new BufferedOpenGlBackend() : new LegacyOpenGlBackend();

}

