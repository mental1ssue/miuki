package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventEntityJoinWorld;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.wrapper.impl.ForgeVersion;

public class WorldEntityJoinEventMappingTask
extends JavassistMappingTask {
    @Override
    public void transform() {
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().Cy.q;
        String string = ForgeVersion.MC_1_20_6.d() ? "$1" : "$2";
        this.c(mappingMethod, EventEntityJoinWorld.class, string);
    }

    public WorldEntityJoinEventMappingTask() {
        super(MappedClasses.Z);
    }

}

