package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MDeltaTracker;
import miuki.su.wrapper.Wrapper;

public class DeltaTracker
extends Wrapper {
    public float getGameTimeDeltaPartialTick(boolean runsNormally) {
        return MDeltaTracker.getGameTimeDeltaPartialTick(DeltaTracker.vapeInstance.getMappingsMapperCompat().deltaTracker, this.I, runsNormally);
    }

    public DeltaTracker(Object handle) {
        super(handle);
    }

    public float getGameTimeDeltaTicks() {
        return MDeltaTracker.getGameTimeDeltaTicks(DeltaTracker.vapeInstance.getMappingsMapperCompat().deltaTracker, this.I);
    }
}
