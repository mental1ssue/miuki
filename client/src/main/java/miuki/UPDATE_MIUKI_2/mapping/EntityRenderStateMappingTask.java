package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventEntityRenderState;
import miuki.su.mapping.EventPreRenderEntityCallback;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.wrapper.impl.ForgeVersion;

public class EntityRenderStateMappingTask
extends JavassistMappingTask {

    @Override
    public void transform() {
        if (!ForgeVersion.MC_1_7_10.L()) {
            MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().qe.p;
            if (ForgeVersion.MC_1_21_10.d()) {
                MappingMethod mappingMethod2 = MiukiClient.INSTANCE.getMappings().qe.z;
                this.k(mappingMethod2, EventEntityRenderState.class, "$1, $2");
                return;
            }
            if (ForgeVersion.MC_1_21_0.d()) {
                return;
            }
            if (ForgeVersion.MC_1_16_5.d()) {
                this.c(mappingMethod, EventPreRenderEntityCallback.class, "$1, $4");
                return;
            }
            if (!mappingMethod.hasResolutionFailed()) {
                this.c(mappingMethod, EventPreRenderEntityCallback.class, "$1, $2, $3, $4");
            }
        }
    }

    public EntityRenderStateMappingTask() {
        super(MappedClasses.VQ);
    }
}

