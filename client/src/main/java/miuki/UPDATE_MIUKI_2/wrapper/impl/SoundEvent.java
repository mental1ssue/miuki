package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class SoundEvent
extends Wrapper {
    public SoundEvent(Object object) {
        super(object);
    }

    public ResourceLocation V() {
        return new ResourceLocation(SoundEvent.vapeInstance.getMappingsMapperCompat().Cb.getName(this.I));
    }
}
