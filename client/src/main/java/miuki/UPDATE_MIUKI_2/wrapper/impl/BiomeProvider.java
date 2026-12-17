package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MBiomeProviderBridge;
import miuki.su.wrapper.Wrapper;

public class BiomeProvider
extends Wrapper {
    public Iterable getAllEffects() {
        return MBiomeProviderBridge.getAllEffects(BiomeProvider.vapeInstance.getMappingsMapperCompat().K, this.I);
    }

    public BiomeProvider(Object wrappedObject) {
        super(wrappedObject);
    }
}
