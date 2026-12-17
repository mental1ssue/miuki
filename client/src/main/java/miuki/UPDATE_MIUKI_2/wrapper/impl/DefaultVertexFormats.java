package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MDefaultVertexFormats;
import miuki.su.wrapper.Wrapper;

public class DefaultVertexFormats
extends Wrapper {
    public static DefaultVertexFormatBridge p() {
        return new DefaultVertexFormatBridge(MDefaultVertexFormats.getPositionColor(DefaultVertexFormats.vapeInstance.getMappingsMapperCompat().DC));
    }

    public DefaultVertexFormats(Object object) {
        super(object);
    }
}
