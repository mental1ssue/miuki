package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MRayTraceContext_BlockMode;
import miuki.su.wrapper.Wrapper;

public class RayTraceContext$FluidMode
extends Wrapper {
    public static RayTraceContext$FluidMode visual() {
        return new RayTraceContext$FluidMode(MRayTraceContext_BlockMode.getVisual(RayTraceContext$FluidMode.vapeInstance.getMappingsMapperCompat().rayTraceBlockMode));
    }

    public RayTraceContext$FluidMode(Object handle) {
        super(handle);
    }

    public static RayTraceContext$FluidMode outline() {
        return new RayTraceContext$FluidMode(MRayTraceContext_BlockMode.getOutline(RayTraceContext$FluidMode.vapeInstance.getMappingsMapperCompat().rayTraceBlockMode));
    }

    public static RayTraceContext$FluidMode collider() {
        return new RayTraceContext$FluidMode(MRayTraceContext_BlockMode.getCollider(RayTraceContext$FluidMode.vapeInstance.getMappingsMapperCompat().rayTraceBlockMode));
    }
}
