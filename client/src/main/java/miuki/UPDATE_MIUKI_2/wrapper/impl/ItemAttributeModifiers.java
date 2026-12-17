package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;
import java.util.Collection;

public class ItemAttributeModifiers
extends Wrapper {
    public int size() {
        return ItemAttributeModifiers.vapeInstance.getMappingsMapperCompat().itemAttributeModifiers.size(this.I);
    }

    public boolean put(Object key, Object value) {
        return ItemAttributeModifiers.vapeInstance.getMappingsMapperCompat().itemAttributeModifiers.put(this.I, key, value);
    }

    public Collection values() {
        return ItemAttributeModifiers.vapeInstance.getMappingsMapperCompat().itemAttributeModifiers.values(this.I);
    }

    public ItemAttributeModifiers(Object handle) {
        super(handle);
    }
}
