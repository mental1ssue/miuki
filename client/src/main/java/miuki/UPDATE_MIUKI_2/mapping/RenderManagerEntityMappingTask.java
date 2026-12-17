package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventPreRenderEntity;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.wrapper.impl.ForgeVersion;

public class RenderManagerEntityMappingTask
extends JavassistMappingTask {
    @Override
    public void transform() {
        MappingMethod mappingMethod;
        if (ForgeVersion.MC_1_8_9.L() && !(mappingMethod = MiukiClient.INSTANCE.getMappings().CA.W).hasResolutionFailed()) {
            this.O(mappingMethod, EventPreRenderEntity.class, "$1", "false");
        }
        if (ForgeVersion.MC_1_16_5.d() && !(mappingMethod = MiukiClient.INSTANCE.getMappings().CA.W).hasResolutionFailed()) {
            this.c(mappingMethod, EventPreRenderEntity.class, "$1");
        }
    }


    public RenderManagerEntityMappingTask() {
        super(MappedClasses.Dc);
    }
}

