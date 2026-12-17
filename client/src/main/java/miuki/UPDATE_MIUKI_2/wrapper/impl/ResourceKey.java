package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MResourceKey;
import miuki.su.wrapper.Wrapper;

public class ResourceKey
extends Wrapper {
    public ResourceKey(Object wrappedObject) {
        super(wrappedObject);
    }

    public ResourceLocation getLocation() {
        return new ResourceLocation(MResourceKey.getLocation(ResourceKey.vapeInstance.getMappingsMapperCompat().P, this.I));
    }
}
