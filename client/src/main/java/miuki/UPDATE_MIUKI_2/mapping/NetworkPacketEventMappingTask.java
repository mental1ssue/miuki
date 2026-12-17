package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventPacketReceive;
import miuki.su.event.impl.EventPacketSend;
import miuki.su.mapping.EventInjectionSpec;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;

public class NetworkPacketEventMappingTask
extends JavassistMappingTask {
    public NetworkPacketEventMappingTask() {
        super(MappedClasses.FO);
    }

    @Override
    public void transform() {
        this.k();
    }


    private void k() {
        EventInjectionSpec eventInjectionSpec;
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().Do.a;
        MappingMethod mappingMethod2 = MiukiClient.INSTANCE.getMappings().Do.O;
        if (mappingMethod != null && !mappingMethod.hasResolutionFailed()) {
            eventInjectionSpec = new EventInjectionSpec(mappingMethod, EventPacketReceive.class);
            eventInjectionSpec.setConstructorArguments("$0, $2");
            eventInjectionSpec.setAfterCode("$2 = (" + MappedClasses.Fm.getName() + ") $event.getPacketInstance();");
            this.registerEventInjection(eventInjectionSpec);
        }
        eventInjectionSpec = new EventInjectionSpec(mappingMethod2, EventPacketSend.class);
        eventInjectionSpec.setConstructorArguments("$0, $1");
        eventInjectionSpec.setAfterCode("$1 = (" + MappedClasses.Fm.getName() + ") $event.getPacketInstance();");
        this.registerEventInjection(eventInjectionSpec);
    }
}

