package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventPreRenderPlayerSpec;
import miuki.su.event.impl.EventRenderPlayerPost;
import miuki.su.event.impl.EventRenderPlayerPre;
import miuki.su.event.impl.EventSetArmorModel;
import miuki.su.mapping.EventInjectionSpec;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.wrapper.impl.ForgeVersion;

public class RenderPlayerEventMappingTask
extends JavassistMappingTask {
    @Override
    public void transform() {
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().renderPlayer.renderMethod;
        if (!ForgeVersion.MC_1_21_0.d()) {
            if (ForgeVersion.MC_1_16_5.d()) {
                this.c(mappingMethod, EventRenderPlayerPre.class, "$0, $1, $3, $4");
                this.k(mappingMethod, EventRenderPlayerPost.class, "$0, $1, $3, $4");
            } else {
                this.c(mappingMethod, EventRenderPlayerPre.class, "$0, $1, $2, $3, $4, $6");
                this.k(mappingMethod, EventRenderPlayerPost.class, "$0, $1, $6");
                if (ForgeVersion.MC_1_7_10.L()) {
                    MappingMethod mappingMethod2 = MiukiClient.INSTANCE.getMappings().renderPlayer.shouldRenderPassMethod;
                    EventInjectionSpec eventInjectionSpec = new EventInjectionSpec(mappingMethod2, EventSetArmorModel.class);
                    eventInjectionSpec.setConstructorArguments("$1, $2, $3");
                    eventInjectionSpec.setReturnExpression("($r) $event.getResult()");
                    this.registerEventInjection(eventInjectionSpec);
                    MappingMethod mappingMethod3 = MiukiClient.INSTANCE.getMappings().renderPlayer.renderEquippedItemsMethod;
                    this.c(mappingMethod3, EventPreRenderPlayerSpec.class, "$1, $2");
                }
            }
        }
    }

    public RenderPlayerEventMappingTask() {
        super(MappedClasses.D0);
    }

}

