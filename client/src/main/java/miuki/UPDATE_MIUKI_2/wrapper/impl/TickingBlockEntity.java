package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MTickingBlockEntity;
import miuki.su.wrapper.Wrapper;

public class TickingBlockEntity
extends Wrapper {
    public BlockPos getPos() {
        return new BlockPos(MTickingBlockEntity.getPos(TickingBlockEntity.vapeInstance.getMappingsMapperCompat().tickingBlockEntity, this.I));
    }

    public TickingBlockEntity(Object wrappedObject) {
        super(wrappedObject);
    }
}
