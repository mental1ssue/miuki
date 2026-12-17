package miuki.su.wrapper.impl;

import miuki.su.MiukiClient;
import miuki.su.mapping.mappings.MMappedFieldSingletonWrapper;
import miuki.su.wrapper.Wrapper;

public class MappedFieldSingletonWrapper
extends Wrapper {
    private static MappedFieldSingletonWrapper humanoidArmorInstance;

    public MappedFieldSingletonWrapper(Object wrappedObject) {
        super(wrappedObject);
    }


    public static MappedFieldSingletonWrapper humanoidArmor() {
        if (humanoidArmorInstance == null) {
            humanoidArmorInstance = new MappedFieldSingletonWrapper(MMappedFieldSingletonWrapper.getHumanoidArmorField(MiukiClient.INSTANCE.getMappings().CL).getObject(null));
        }
        return humanoidArmorInstance;
    }
}

