package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventPostPlayerTick;
import miuki.su.event.impl.EventPrePlayerTick;
import miuki.su.mapping.EventInjectionSpec;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.mapping.PlayerNameFormatCallback;
import miuki.su.wrapper.impl.ForgeVersion;

public class PlayerTickEventMappingTask
extends JavassistMappingTask {
    @Override
    public void transform() {
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().Rr.V;
        this.c(mappingMethod, EventPrePlayerTick.class, "$0");
        this.k(mappingMethod, EventPostPlayerTick.class, "$0");
        if (ForgeVersion.MC_1_21_10.v()) {
            MappingMethod mappingMethod2 = MiukiClient.INSTANCE.getMappings().Rr.jO;
            EventInjectionSpec eventInjectionSpec = new EventInjectionSpec(mappingMethod2, PlayerNameFormatCallback.class);
            eventInjectionSpec.setConstructorArguments("$0");
            eventInjectionSpec.setReturnExpression("($r) $event.getRawDisplayName()");
            this.registerEventInjection(eventInjectionSpec);
        }
    }

    public PlayerTickEventMappingTask() {
        super(MappedClasses.Yl);
    }
}
