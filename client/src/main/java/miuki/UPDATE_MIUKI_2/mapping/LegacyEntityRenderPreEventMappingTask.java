package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.mapping.EventPreRenderEntityForgeCallback;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;

public class LegacyEntityRenderPreEventMappingTask
extends JavassistMappingTask {
    private static final String c = "$0, $1, $3, $4, $5";

    public LegacyEntityRenderPreEventMappingTask() {
        super(MappedClasses.x);
    }

    @Override
    public void transform() {
        this.k(MiukiClient.INSTANCE.getMappings().legacyEntityRenderPreHook.constructorMethod, EventPreRenderEntityForgeCallback.class, c);
    }
}
