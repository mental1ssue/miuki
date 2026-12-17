package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventBlockLayerOverride;
import miuki.su.event.impl.EventBlockRenderLayerGate;
import miuki.su.event.impl.EventBlockShouldRender;
import miuki.su.mapping.EventInjectionSpec;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;

public class BlockRenderLayerEventMappingTask
extends JavassistMappingTask {
    public BlockRenderLayerEventMappingTask() {
        super(MappedClasses.Zk);
    }

    @Override
    public void transform() {
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().qg.J;
        EventInjectionSpec eventInjectionSpec = new EventInjectionSpec(mappingMethod, EventBlockShouldRender.class);
        eventInjectionSpec.setConstructorArguments("$0");
        eventInjectionSpec.setReturnExpression("true");
        this.registerEventInjection(eventInjectionSpec);
        MappingMethod mappingMethod2 = MiukiClient.INSTANCE.getMappings().qg.S;
        EventInjectionSpec eventInjectionSpec2 = new EventInjectionSpec(mappingMethod2, EventBlockLayerOverride.class);
        eventInjectionSpec2.setConstructorArguments("$0");
        eventInjectionSpec2.setReturnExpression("($r) $event.getBlockLayer()");
        this.registerEventInjection(eventInjectionSpec2);
        MappingMethod mappingMethod3 = MiukiClient.INSTANCE.getMappings().qg.M;
        EventInjectionSpec eventInjectionSpec3 = new EventInjectionSpec(mappingMethod3, EventBlockRenderLayerGate.class);
        eventInjectionSpec3.setInsertBefore(true);
        eventInjectionSpec3.setReturnExpression("($r) 1");
        this.registerEventInjection(eventInjectionSpec3);
    }
}
