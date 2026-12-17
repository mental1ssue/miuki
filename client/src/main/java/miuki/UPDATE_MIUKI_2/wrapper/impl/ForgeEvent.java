package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class ForgeEvent
extends Wrapper {
    public void setCancelled(boolean bl) {
        ForgeEvent.vapeInstance.getMappingsMapperCompat().forgeEvent.setCanceled(this.getObject(), bl);
    }

    public ForgeEvent(Object object) {
        super(object);
    }
}
