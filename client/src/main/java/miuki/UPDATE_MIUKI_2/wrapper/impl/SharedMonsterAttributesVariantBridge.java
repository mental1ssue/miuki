package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class SharedMonsterAttributesVariantBridge
extends Wrapper {
    public SharedMonsterAttributesVariantBridge(Object object) {
        super(object);
    }

    public static SharedMonsterAttributesVariantBridge C() {
        return new SharedMonsterAttributesVariantBridge(SharedMonsterAttributesVariantBridge.vapeInstance.getMappingsMapperCompat().D7.getAll());
    }

    public static SharedMonsterAttributesVariantBridge l() {
        return new SharedMonsterAttributesVariantBridge(SharedMonsterAttributesVariantBridge.vapeInstance.getMappingsMapperCompat().D7.getNone());
    }
}
