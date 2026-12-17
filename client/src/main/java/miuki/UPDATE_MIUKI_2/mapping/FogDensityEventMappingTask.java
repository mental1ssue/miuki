package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventFogDensity;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import javassist.CtBehavior;

public class FogDensityEventMappingTask
extends JavassistMappingTask {
    private static final String c = "0.1F";

    @Override
    public void transform() {
        CtBehavior ctBehavior = this.F(MiukiClient.INSTANCE.getMappings().fogRenderer.setupFogMethod);
        this.H(ctBehavior, EventFogDensity.class, c, "", "");
    }

    public FogDensityEventMappingTask() {
        super(MappedClasses.FOG_RENDERER);
    }
}
