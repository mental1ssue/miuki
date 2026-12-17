package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MEnumHandBridge;
import miuki.su.wrapper.Wrapper;

public class EnumHandValueBridge
extends Wrapper {
    public static EnumHandValueBridge v() {
        return new EnumHandValueBridge(MEnumHandBridge.c(EnumHandValueBridge.vapeInstance.getMappingsMapperCompat().hR));
    }

    public EnumHandValueBridge(Object object) {
        super(object);
    }
}

