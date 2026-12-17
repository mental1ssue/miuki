package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class GuiSpriteManager
extends Wrapper {
    public TextureAtlasSprite getSprite(ResourceLocation resourceLocation) {
        return new TextureAtlasSprite(GuiSpriteManager.vapeInstance.getMappingsMapperCompat().h4.getSprite(this.I, resourceLocation.getObject()));
    }

    public GuiSpriteManager(Object handle) {
        super(handle);
    }
}
