package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.asm.helper.Local;
import miuki.su.asm.transform.ClassTransformer;
import miuki.su.event.impl.EventPostLocalPlayerTick;
import miuki.su.event.impl.EventPreLocalPlayerTick;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.wrapper.impl.ForgeVersion;

public class LocalPlayerTickClassTransformer
extends ClassTransformer {
    private void w() {
        if (ForgeVersion.MC_1_21_10.v()) {
            return;
        }
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().CC.z;
        this.injectEventAtEntry(mappingMethod, EventPreLocalPlayerTick.class, new Local("this").setDescriptorClass(Object.class));
        this.injectEventAtExit(mappingMethod, EventPostLocalPlayerTick.class, new Local("this").setDescriptorClass(Object.class));
    }

    public LocalPlayerTickClassTransformer() {
        super(MappedClasses.z5);
    }


    @Override
    public void transform() {
        this.w();
    }
}

