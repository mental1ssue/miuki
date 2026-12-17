package miuki.su.mapping;

import miuki.su.Vape;
import miuki.su.event.impl.EventPostRenderHand;
import miuki.su.event.impl.EventPreRenderHand;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;

public class RenderHandEventMappingTask
extends JavassistMappingTask {
    @Override
    public void transform() {
        if (Vape.INSTANCE.getMappings().RY.x != null && !Vape.INSTANCE.getMappings().RY.x.hasResolutionFailed()) {
            this.c(Vape.INSTANCE.getMappings().RY.x, EventPreRenderHand.class, "");
            this.k(Vape.INSTANCE.getMappings().RY.x, EventPostRenderHand.class, "");
        }
    }

    public RenderHandEventMappingTask() {
        super(MappedClasses.lt);
    }

}

