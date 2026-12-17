package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class RenderGlobal
extends Wrapper {
    public RenderGlobal(Object renderGlobalHandle) {
        super(renderGlobalHandle);
    }

    public void loadRenderers() {
        RenderGlobal.vapeInstance.getMappingsMapperCompat().renderGlobal.loadRenderers(this.I);
    }
}
