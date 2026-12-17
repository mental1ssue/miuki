package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class TextureAtlasSpriteInfo
extends Wrapper {
    public TextureAtlasSpriteInfo(Object handle) {
        super(handle);
    }

    public ResourceLocation getTexturePath() {
        return new ResourceLocation(TextureAtlasSpriteInfo.vapeInstance.getMappingsMapperCompat().textureAtlasSpriteInfo.getTexturePath(this.I));
    }
}
