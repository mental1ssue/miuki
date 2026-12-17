package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventPostRenderHand;
import miuki.su.event.impl.EventPreRenderHand;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;

public class RenderHandEventMappingTask
extends JavassistMappingTask {
    @Override
    public void transform() {
        if (MiukiClient.INSTANCE.getMappings().RY.x != null && !MiukiClient.INSTANCE.getMappings().RY.x.hasResolutionFailed()) {
            this.c(MiukiClient.INSTANCE.getMappings().RY.x, EventPreRenderHand.class, "");
            this.k(MiukiClient.INSTANCE.getMappings().RY.x, EventPostRenderHand.class, "");
        }
    }

    public RenderHandEventMappingTask() {
        super(MappedClasses.lt);
    }

}

