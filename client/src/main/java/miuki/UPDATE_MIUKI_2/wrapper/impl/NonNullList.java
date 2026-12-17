package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class NonNullList
extends Wrapper {
    public NonNullList(Object listHandle) {
        super(listHandle);
    }

    public static NonNullList create() {
        return new NonNullList(NonNullList.vapeInstance.getMappingsMapperCompat().nonNullList.create());
    }
}
