package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MEmptyItemAttributeModifiers;

public class EmptyItemAttributeModifiers
extends ItemAttributeModifiers {
    public static EmptyItemAttributeModifiers create() {
        return new EmptyItemAttributeModifiers(MEmptyItemAttributeModifiers.create(EmptyItemAttributeModifiers.vapeInstance.getMappingsMapperCompat().Rw));
    }

    public EmptyItemAttributeModifiers(Object wrappedObject) {
        super(wrappedObject);
    }
}
