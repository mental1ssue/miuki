package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MRayTraceContext_FluidMode;
import miuki.su.wrapper.Wrapper;

public class RayTraceContext$BlockMode
extends Wrapper {
    public RayTraceContext$BlockMode(Object handle) {
        super(handle);
    }

    public static RayTraceContext$BlockMode any() {
        return new RayTraceContext$BlockMode(MRayTraceContext_FluidMode.getAny(RayTraceContext$BlockMode.vapeInstance.getMappingsMapperCompat().rayTraceFluidMode));
    }

    public static RayTraceContext$BlockMode sourceOnly() {
        return new RayTraceContext$BlockMode(MRayTraceContext_FluidMode.getSourceOnly(RayTraceContext$BlockMode.vapeInstance.getMappingsMapperCompat().rayTraceFluidMode));
    }

    public static RayTraceContext$BlockMode none() {
        return new RayTraceContext$BlockMode(MRayTraceContext_FluidMode.getNone(RayTraceContext$BlockMode.vapeInstance.getMappingsMapperCompat().rayTraceFluidMode));
    }
}
