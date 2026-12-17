package miuki.su.event.impl;

import miuki.su.event.impl.EventRenderTickBase;
import miuki.su.utils.render.shader.ShaderProgram;
import miuki.su.wrapper.impl.DeltaTracker;

public class EventPreRenderTick
extends EventRenderTickBase {
    @Override
    public boolean fire() {
        ShaderProgram.setCurrentProgramId(-1);
        return super.fire();
    }

    public EventPreRenderTick(Object deltaTrackerHandle) {
        super(new DeltaTracker(deltaTrackerHandle));
    }

    public EventPreRenderTick(float f) {
        super(f);
    }
}
