package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class ChestType
extends Wrapper {
    public ChestType(Object object) {
        super(object);
    }

    public static ChestType e() {
        return new ChestType(ChestType.vapeInstance.getMappingsMapperCompat().qa.getFallDamageResetting());
    }
}
