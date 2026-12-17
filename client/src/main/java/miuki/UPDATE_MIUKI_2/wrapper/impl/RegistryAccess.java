package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class RegistryAccess
extends Wrapper {
    public RegistryAccess(Object wrappedObject) {
        super(wrappedObject);
    }

    public Registry lookupOrThrow(ResourceKey resourceKey) {
        return new Registry(RegistryAccess.vapeInstance.getMappingsMapperCompat().qs.lookupOrThrow(this.I, resourceKey.getObject()));
    }
}
