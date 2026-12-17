package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class RenderStateBuilder
extends Wrapper {
    public RenderStateBuilder(Object builderHandle) {
        super(builderHandle);
    }

    public static void drawWithShader(RenderState renderState) {
        RenderStateBuilder.vapeInstance.getMappingsMapperCompat().renderStateBuilder
                .drawWithShader(renderState.getObject());
    }
}
