package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class PlaySoundAtEntityEvent
extends Wrapper {
    public PlaySoundAtEntityEvent(Object object) {
        super(object);
    }

    public String getName() {
        return PlaySoundAtEntityEvent.vapeInstance.getMappingsMapperCompat().C5.Z(this.I);
    }
}

