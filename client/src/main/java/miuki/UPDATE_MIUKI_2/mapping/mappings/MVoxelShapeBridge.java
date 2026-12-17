package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingMethod;

public class MVoxelShapeBridge
extends Mapping {
    private final MappingMethod bufferSourceMethod;

    public MVoxelShapeBridge() {
        super(MappedClasses.ZL);
        this.bufferSourceMethod = this.Y("bufferSource", true, MappedClasses.lp, new Class[]{});
    }

    public Object getBufferSource(Object renderer) {
        return this.bufferSourceMethod.invokeObject(renderer, new Object[0]);
    }
}

