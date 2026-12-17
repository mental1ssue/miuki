package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class FogRenderer
extends Wrapper {
    public FogRenderer(Object wrappedObject) {
        super(wrappedObject);
    }

    public Object getBuffer(FogType fogType) {
        return FogRenderer.vapeInstance.getMappingsMapperCompat().fogRenderer.getBuffer(this.I, fogType.getObject());
    }
}
