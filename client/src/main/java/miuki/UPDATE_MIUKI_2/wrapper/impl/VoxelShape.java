package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class VoxelShape
extends Wrapper {
    public VoxelShape(Object handle) {
        super(handle);
    }

    public RenderItemFontBridge getBufferSource() {
        return new RenderItemFontBridge(VoxelShape.vapeInstance.getMappingsMapperCompat().Cl.getBufferSource(this.I));
    }
}
