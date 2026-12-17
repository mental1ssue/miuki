package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class EntitySize
extends Wrapper {
    public float c() {
        return EntitySize.vapeInstance.getMappingsMapperCompat().h2.getWidth(this.I);
    }

    public float u() {
        return EntitySize.vapeInstance.getMappingsMapperCompat().h2.getHeight(this.I);
    }

    public EntitySize(Object object) {
        super(object);
    }
}

