package miuki.su.event.impl;

import miuki.su.event.impl.EventTickBase;

public class EventPreTick
extends EventTickBase {
    @Override
    public boolean fire() {
        PRE_TICK_EXECUTOR.runPending();
        return super.fire();
    }
}
