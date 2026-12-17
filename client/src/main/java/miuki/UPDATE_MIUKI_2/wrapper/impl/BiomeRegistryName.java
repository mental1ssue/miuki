package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MBiomeRegistryName;
import miuki.su.wrapper.Wrapper;

public class BiomeRegistryName
extends Wrapper {
    public String n() {
        return MBiomeRegistryName.getName(BiomeRegistryName.vapeInstance.getMappingsMapperCompat().hq, this.I);
    }

    public BiomeRegistryName(Object object) {
        super(object);
    }
}
