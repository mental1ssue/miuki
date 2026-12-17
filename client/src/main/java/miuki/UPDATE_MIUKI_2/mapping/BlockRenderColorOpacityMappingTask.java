package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventBlockRenderColorOpacity;
import miuki.su.mapping.EventInjectionSpec;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;

public class BlockRenderColorOpacityMappingTask
extends JavassistMappingTask {
    private static final String c = "$0, $1, $2, $3, $4";

    public BlockRenderColorOpacityMappingTask() {
        super(MappedClasses.lX);
    }

    @Override
    public void transform() {
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().qZ.b;
        EventInjectionSpec eventInjectionSpec = new EventInjectionSpec(mappingMethod, EventBlockRenderColorOpacity.class);
        eventInjectionSpec.setInsertBefore(false);
        eventInjectionSpec.setConstructorArguments(c);
        this.registerEventInjection(eventInjectionSpec);
    }
}
