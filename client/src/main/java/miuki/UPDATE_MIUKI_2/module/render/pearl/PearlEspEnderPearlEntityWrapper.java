package miuki.su.module.render.pearl;

import miuki.su.wrapper.impl.Entity;

public class PearlEspEnderPearlEntityWrapper
extends Entity {
    public PearlEspEnderPearlEntityWrapper(Object handle) {
        super(handle);
    }

    public int getAgeTicks() {
        return PearlEspEnderPearlEntityWrapper.vapeInstance.getMappings().entityEnderPearl.getFuse(this.I);
    }
}
