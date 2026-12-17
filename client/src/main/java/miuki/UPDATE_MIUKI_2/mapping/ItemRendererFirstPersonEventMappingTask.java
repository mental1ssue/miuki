package miuki.su.mapping;

import miuki.su.Vape;
import miuki.su.event.impl.EventRenderItemInFirstPerson;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;

public class ItemRendererFirstPersonEventMappingTask
extends JavassistMappingTask {
    private static final String c = "$0, $1";

    @Override
    public void transform() {
        this.c(Vape.INSTANCE.getMappings().qE.S, EventRenderItemInFirstPerson.class, c);
    }

    public ItemRendererFirstPersonEventMappingTask() {
        super(MappedClasses.zN);
    }
}
