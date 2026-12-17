package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MItems;
import miuki.su.wrapper.Wrapper;

public class Items
extends Wrapper {
    public static Items perspective() {
        return new Items(MItems.getPerspective(Items.vapeInstance.getMappingsMapperCompat().projectionType));
    }

    public static Items orthographic() {
        return new Items(MItems.getOrthographic(Items.vapeInstance.getMappingsMapperCompat().projectionType));
    }

    public Items(Object handle) {
        super(handle);
    }
}
