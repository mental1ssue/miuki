package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MInputMappingsInput;
import miuki.su.wrapper.Wrapper;

public class InputMappingsInput
extends Wrapper {
    public InputMappingsInput(Object wrappedObject) {
        super(wrappedObject);
    }

    public int getKeyCode() {
        return MInputMappingsInput.getKeyCode(InputMappingsInput.vapeInstance.getMappingsMapperCompat().hm, this.I);
    }
}
