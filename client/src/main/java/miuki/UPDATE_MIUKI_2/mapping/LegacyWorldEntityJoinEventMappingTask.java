package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventEntityJoinWorld;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.wrapper.impl.ForgeVersion;

public class LegacyWorldEntityJoinEventMappingTask
extends JavassistMappingTask {
    private static final String c;

    @Override
    public void transform() {
        if (ForgeVersion.MC_1_16_5.d()) {
            return;
        }
        if (ForgeVersion.MC_1_12_2.d()) {
            return;
        }
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().Cy.q;
        this.c(mappingMethod, EventEntityJoinWorld.class, c);
    }


    public LegacyWorldEntityJoinEventMappingTask() {
        super(MappedClasses.YU);
    }

    static {
        try {
            c = "$1";
        }
        catch (Exception exception) {
            throw new ExceptionInInitializerError(exception);
        }
    }
}

