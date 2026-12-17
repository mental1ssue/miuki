package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class OpenedChestTypeSentinel
extends Wrapper {
    public OpenedChestTypeSentinel(Object wrappedObject) {
        super(wrappedObject);
    }

    public static OpenedChestTypeSentinel basic() {
        return new OpenedChestTypeSentinel(OpenedChestTypeSentinel.vapeInstance.getMappingsMapperCompat().CD.getBasic());
    }
}
