package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.mapping.InjectionParameterSpec;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.mapping.ThreadBoundEventPostTickCallback;
import miuki.su.mapping.ThreadBoundEventPreTickCallback;

public class ThreadBoundTickEventMappingTask
extends JavassistMappingTask {
    public ThreadBoundTickEventMappingTask() {
        super(MappedClasses.zY);
    }

    @Override
    public void transform() {
        ThreadBoundTickEventMappingTask.p(ThreadBoundEventPreTickCallback.class);
        ThreadBoundTickEventMappingTask.p(ThreadBoundEventPostTickCallback.class);
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().itemBucketUse.useMethod;
        MappingMethod mappingMethod2 = MiukiClient.INSTANCE.getMappings().CF.p;
        this.k(mappingMethod, mappingMethod2, ThreadBoundEventPreTickCallback.class.getName() + "#call", true, false, new InjectionParameterSpec[0]);
        this.k(mappingMethod, mappingMethod2, ThreadBoundEventPostTickCallback.class.getName() + "#call", false, false, new InjectionParameterSpec[0]);
    }
}
