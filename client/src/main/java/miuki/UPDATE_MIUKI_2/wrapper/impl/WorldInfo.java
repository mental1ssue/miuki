package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class WorldInfo
extends Wrapper {
    public long getWorldTime() {
        return WorldInfo.vapeInstance.getMappingsMapperCompat().worldInfo.getWorldTime(this.I);
    }

    public WorldInfo(Object wrappedObject) {
        super(wrappedObject);
    }
}
