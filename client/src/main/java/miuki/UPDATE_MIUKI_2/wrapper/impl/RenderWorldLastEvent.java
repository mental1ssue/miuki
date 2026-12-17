package miuki.su.wrapper.impl;

import miuki.su.Vape;
import miuki.su.mapping.mappings.MRenderWorldLastEvent;
import miuki.su.wrapper.Wrapper;

public class RenderWorldLastEvent
extends Wrapper {

    public static float getRenderResolutionMultiplier() {
        if (!Vape.renderReady) {
            return 1.0f;
        }
        return MRenderWorldLastEvent.getRenderResolutionMultiplier(RenderWorldLastEvent.vapeInstance.getMappingsMapperCompat().shadersConfig);
    }

    public RenderWorldLastEvent(Object handle) {
        super(handle);
    }
}

