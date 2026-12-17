package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class ItemCameraTransformType
extends Wrapper {
    public ItemCameraTransformBase getItems() {
        return new ItemCameraTransformBase(ItemCameraTransformType.vapeInstance.getMappingsMapperCompat().repairable.getItems(this.I));
    }

    public ItemCameraTransformType(Object handle) {
        super(handle);
    }
}
