package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventPreRenderLivingSpecials;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.wrapper.impl.ForgeVersion;

public class LivingSpecialsRenderMappingTask
extends JavassistMappingTask {
    public LivingSpecialsRenderMappingTask() {
        super(MappedClasses.uP);
    }


    @Override
    public void transform() {
        if (ForgeVersion.c() == ForgeVersion.MC_1_8_9.i()) {
            this.O(MiukiClient.INSTANCE.getMappings().U.V, EventPreRenderLivingSpecials.class, "$1", "");
            return;
        }
        if (ForgeVersion.c() != ForgeVersion.MC_1_21_11.i()) {
            return;
        }
        this.O(MiukiClient.INSTANCE.getMappings().U.d, EventPreRenderLivingSpecials.class, "$2", "0");
    }
}

