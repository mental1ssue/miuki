package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class EntityFishHook
extends Wrapper {
    public EntityFishHook(Object object) {
        super(object);
    }

    public boolean o() {
        return EntityFishHook.vapeInstance.getMappingsMapperCompat().Cr.isEmpty(this.I);
    }

    public AxisAlignedBB n() {
        return new AxisAlignedBB(EntityFishHook.vapeInstance.getMappingsMapperCompat().Cr.getBoundingBox(this.I));
    }
}

