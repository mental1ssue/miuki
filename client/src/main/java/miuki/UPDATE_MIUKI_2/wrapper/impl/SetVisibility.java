package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class SetVisibility
extends Wrapper {
    public SetVisibility(Object wrappedObject) {
        super(wrappedObject);
    }

    public void setAllVisible(boolean visible) {
        SetVisibility.vapeInstance.getMappingsMapperCompat().setVisibility.setAllVisible(this.I, visible);
    }
}
