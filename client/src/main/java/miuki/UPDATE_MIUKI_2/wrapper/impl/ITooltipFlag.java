package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class ITooltipFlag
extends Wrapper {
    public static ITooltipFlag water() {
        return new ITooltipFlag(ITooltipFlag.vapeInstance.getMappingsMapperCompat().clipContextFluidMode.getWater());
    }

    public ITooltipFlag(Object handle) {
        super(handle);
    }
}
