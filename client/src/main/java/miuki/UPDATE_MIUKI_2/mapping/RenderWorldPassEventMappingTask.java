package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventPostRenderWorldPass;
import miuki.su.event.impl.EventPreRenderWorldPass;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.wrapper.impl.ForgeVersion;

public class RenderWorldPassEventMappingTask
extends JavassistMappingTask {
    public RenderWorldPassEventMappingTask() {
        super(ForgeVersion.MC_26_2.d() ? MappedClasses.LEVEL_EXTRACTOR : MappedClasses.zs);
    }

    @Override
    public void transform() {
        if (ForgeVersion.MC_1_21_4.d()) {
            try {
                MappingMethod mappingMethod = null;
                if (ForgeVersion.MC_1_21_10.d()) {
                    mappingMethod = MiukiClient.INSTANCE.getMappings().renderGlobal.extractVisibleEntitiesMethod;
                } else if (ForgeVersion.MC_1_21_4.d()) {
                    mappingMethod = MiukiClient.INSTANCE.getMappings().renderGlobal.renderEntitiesMethod;
                }
                this.c(mappingMethod, EventPreRenderWorldPass.class, "");
                this.k(mappingMethod, EventPostRenderWorldPass.class, "");
            }
            catch (Exception exception) {
                MiukiClient.logThrowable(exception);
            }
        }
    }
}
