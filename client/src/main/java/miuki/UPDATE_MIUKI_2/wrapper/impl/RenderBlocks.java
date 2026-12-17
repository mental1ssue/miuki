package miuki.su.wrapper.impl;

import miuki.su.MiukiClient;
import miuki.su.wrapper.Wrapper;

public class RenderBlocks
extends Wrapper {
    public void setRenderAllFaces(boolean renderAllFaces) {
        MiukiClient.INSTANCE.getMappingsMapperCompat().renderBlocks.setRenderAllFaces(this.I, renderAllFaces);
    }

    public RenderBlocks(Object renderBlocksHandle) {
        super(renderBlocksHandle);
    }
}
