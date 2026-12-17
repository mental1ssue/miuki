package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventEntityRendererRayTrace;
import miuki.su.event.impl.EventPostEntityUpdate;
import miuki.su.event.impl.EventPostLivingTravel;
import miuki.su.event.impl.EventPotionEffectCheck;
import miuki.su.event.impl.EventPreEntityUpdate;
import miuki.su.event.impl.EventPreLivingTravel;
import miuki.su.mapping.EventInjectionSpec;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.wrapper.impl.ForgeVersion;

public class EntityLivingBaseEventMappingTask
extends JavassistMappingTask {
    public EntityLivingBaseEventMappingTask() {
        super(MappedClasses.zm);
    }


    @Override
    public void transform() {
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().Rr.V;
        this.c(mappingMethod, EventPreEntityUpdate.class, "$0");
        this.k(mappingMethod, EventPostEntityUpdate.class, "$0");
        MappingMethod mappingMethod2 = MiukiClient.INSTANCE.getMappings().hx.U;
        this.c(mappingMethod2, EventPreLivingTravel.class, "$0");
        this.k(mappingMethod2, EventPostLivingTravel.class, "$0");
        if (ForgeVersion.MC_1_8_9.L()) {
            EventInjectionSpec eventInjectionSpec;
            if (!MiukiClient.INSTANCE.isLabyModPresent()) {
                eventInjectionSpec = new EventInjectionSpec(MiukiClient.INSTANCE.getMappings().Rr.jL, EventEntityRendererRayTrace.class);
                eventInjectionSpec.setConstructorArguments("$0, $1");
                eventInjectionSpec.setReturnExpression("($r) $event.getVec();");
                this.registerEventInjection(eventInjectionSpec);
            }
            eventInjectionSpec = new EventInjectionSpec(MiukiClient.INSTANCE.getMappings().hx.s, EventPotionEffectCheck.class);
            eventInjectionSpec.setConstructorArguments("$0, $1");
            eventInjectionSpec.setReturnExpression("($r) $event.isActive();");
            this.registerEventInjection(eventInjectionSpec);
        }
    }
}

