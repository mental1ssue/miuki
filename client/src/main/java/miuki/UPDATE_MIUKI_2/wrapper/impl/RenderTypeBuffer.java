package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MRenderTypeBufferBridge;
import miuki.su.wrapper.Wrapper;

public class RenderTypeBuffer
extends Wrapper {
    public RenderTypeBuffer(Object handle) {
        super(handle);
    }

    public void onInputReceived() {
        MRenderTypeBufferBridge.onInputReceived(RenderTypeBuffer.vapeInstance.getMappingsMapperCompat().framerateLimitTracker, this.getObject());
    }
}
