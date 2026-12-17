package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MInputMappings;
import miuki.su.wrapper.Wrapper;

public class InputMappings
extends Wrapper {
    public static InputMappings S(int n, int n2) {
        return new InputMappings(MInputMappings.k(InputMappings.vapeInstance.getMappingsMapperCompat().CW, n, n2));
    }

    public InputMappings(Object object) {
        super(object);
    }
}

