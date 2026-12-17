package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MKeyboardHandler;
import miuki.su.wrapper.Wrapper;

public class KeyboardHandler
extends Wrapper {
    public KeyboardHandler(Object object) {
        super(object);
    }

    public String F() {
        return MKeyboardHandler.X(KeyboardHandler.vapeInstance.getMappingsMapperCompat().CR, this.I);
    }

    public void y(String string) {
        MKeyboardHandler.f(KeyboardHandler.vapeInstance.getMappingsMapperCompat().CR, this.I, string);
    }
}

