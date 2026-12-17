package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventWorldTime;
import miuki.su.mapping.EventInjectionSpec;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;

public class WorldTimeEventMappingTask
extends JavassistMappingTask {
    @Override
    public void transform() {
        EventInjectionSpec eventInjectionSpec = new EventInjectionSpec(MiukiClient.INSTANCE.getMappings().worldInfo.getWorldTimeMethod, EventWorldTime.class);
        eventInjectionSpec.setConstructorArguments("$0");
        eventInjectionSpec.setReturnExpression("$event.getWorldTime()");
        this.registerEventInjection(eventInjectionSpec);
    }

    public WorldTimeEventMappingTask() {
        super(MappedClasses.WORLD_INFO);
    }
}
