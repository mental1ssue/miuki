package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class ItemRendererBridge
extends Wrapper {
    public static ItemRendererBridge firstPerson() {
        return new ItemRendererBridge(ItemRendererBridge.vapeInstance.getMappingsMapperCompat().legacyItemCameraTransformType.getFirstPerson());
    }

    public ItemRendererBridge(Object handle) {
        super(handle);
    }
}
