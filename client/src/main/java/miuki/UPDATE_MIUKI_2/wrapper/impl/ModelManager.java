package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class ModelManager
extends Wrapper {
    public TextureAtlas getAtlas(ResourceLocation location) {
        return new TextureAtlas(ModelManager.vapeInstance.getMappingsMapperCompat().CZ.getAtlas(this.I, location.getObject()));
    }

    public ModelManager(Object object) {
        super(object);
    }
}
