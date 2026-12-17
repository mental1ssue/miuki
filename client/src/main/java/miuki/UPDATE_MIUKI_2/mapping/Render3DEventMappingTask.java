package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.mapping.EventRender3DCallback;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.wrapper.impl.ForgeVersion;

public class Render3DEventMappingTask
extends JavassistMappingTask {
    private static final String c = "$1";

    public Render3DEventMappingTask() {
        super(MappedClasses.zs);
    }

    @Override
    public void transform() {
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().renderGlobal.renderLevelMethod;
        this.k(mappingMethod, EventRender3DCallback.class,
                ForgeVersion.MC_26_2.d() ? "$5" : c);
    }
}
