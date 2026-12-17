package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventKeyBindingState;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.wrapper.impl.ForgeVersion;

public class KeyBindingStateEventMappingTask
extends JavassistMappingTask {
    private static final String c;

    public KeyBindingStateEventMappingTask() {
        super(MappedClasses.DR);
    }

    @Override
    public void transform() {
        if (ForgeVersion.MC_1_16_5.d()) {
            this.O(MiukiClient.INSTANCE.getMappings().hJ.s, EventKeyBindingState.class, c, "");
            return;
        }
    }


    static {
        try {
            c = "$0, $1";
        }
        catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }
}

