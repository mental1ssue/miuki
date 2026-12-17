package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventBlockRenderColorOverride;
import miuki.su.mapping.expr.EventBlockRenderColorOverrideExprEditor;
import miuki.su.wrapper.impl.ForgeVersion;
import javassist.CtBehavior;

public class RenderLivingBaseEventMappingTask
extends JavassistMappingTask {
    private static Exception a(Exception exception) {
        return exception;
    }

    public RenderLivingBaseEventMappingTask() {
        super(MappedClasses.Fq);
    }

    @Override
    public void transform() {
        MappingMethod mappingMethod;
        if (ForgeVersion.MC_1_8_9.d()) {
            mappingMethod = MiukiClient.INSTANCE.getMappings().CP.O;
            String string = EventBlockRenderColorOverride.class.getName();
            CtBehavior ctBehavior = this.F(mappingMethod);
            this.O(mappingMethod, EventBlockRenderColorOverride.class, "", "false");
            try {
                ctBehavior.instrument(new EventBlockRenderColorOverrideExprEditor(this, string));
            }
            catch (Exception exception) {
                MiukiClient.logThrowable(exception);
            }
        }
        if (ForgeVersion.MC_1_7_10.L() && MiukiClient.INSTANCE.isForgeAbsent()) {
            mappingMethod = MiukiClient.INSTANCE.getMappings().CP.r;
            this.c(mappingMethod, EventPreRenderEntityForgeCallback.class, "$1, $2, $3, $4");
        }
    }
}
