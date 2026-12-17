package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MRenderItemContext;
import miuki.su.wrapper.Wrapper;

public class RenderItemContext
extends Wrapper {
    public static RenderItemContext gui() {
        return new RenderItemContext(MRenderItemContext.getGui(RenderItemContext.vapeInstance.getMappingsMapperCompat().A));
    }

    public RenderItemContext(Object wrappedObject) {
        super(wrappedObject);
    }
}
