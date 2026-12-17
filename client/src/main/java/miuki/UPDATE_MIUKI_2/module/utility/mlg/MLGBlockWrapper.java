package miuki.su.module.utility.mlg;

import miuki.su.mapping.mappings.MMLGBlockWrapper;
import miuki.su.wrapper.Wrapper;

public class MLGBlockWrapper
extends Wrapper {
    public MLGBlockWrapper(Object handle) {
        super(handle);
    }

    public static Object getWaterBlock() {
        return MMLGBlockWrapper.getWater(MLGBlockWrapper.vapeInstance.getMappingsMapperCompat().Rj);
    }

    public static Object getLavaBlock() {
        return MMLGBlockWrapper.getLava(MLGBlockWrapper.vapeInstance.getMappingsMapperCompat().Rj);
    }
}
