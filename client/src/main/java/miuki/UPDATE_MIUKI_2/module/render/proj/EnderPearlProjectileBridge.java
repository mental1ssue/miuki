package miuki.su.module.render.proj;

import miuki.su.wrapper.impl.Entity;
import miuki.su.wrapper.impl.EntityEnderPearl;

public class EnderPearlProjectileBridge
extends EntityEnderPearl {
    public EnderPearlProjectileBridge(Object handle) {
        super(handle);
    }

    public Entity getOwnerEntity() {
        Object ownerHandle = EnderPearlProjectileBridge.vapeInstance.getMappings()
                .enderPearlProjectileBridge.getOwner(this.getObject());
        return new Entity(ownerHandle);
    }
}
