package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MRenderTypeBuffer;
import miuki.su.wrapper.Wrapper;

public class RenderItemFontBridge
extends Wrapper {

    public static RenderItemFontBridge V(WorldRenderer wg_12) {
        if (ForgeVersion.MC_1_21_0.d()) {
            return null;
        }
        return new RenderItemFontBridge(MRenderTypeBuffer.t(RenderItemFontBridge.vapeInstance.getMappingsMapperCompat().c, wg_12.getObject()));
    }

    public void X() {
        MRenderTypeBuffer.Q(RenderItemFontBridge.vapeInstance.getMappingsMapperCompat().c, this.I);
    }

    public RenderItemFontBridge(Object object) {
        super(object);
    }

    public void q() {
        MRenderTypeBuffer.n(RenderItemFontBridge.vapeInstance.getMappingsMapperCompat().c, this.I);
    }
}

