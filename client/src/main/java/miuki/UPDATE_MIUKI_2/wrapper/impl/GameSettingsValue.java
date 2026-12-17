package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MGameSettingsValue;
import miuki.su.wrapper.Wrapper;

public class GameSettingsValue
extends Wrapper {
    public GameSettingsValue(Object object) {
        super(object);
    }

    public void a(Object object) {
        MGameSettingsValue.S(GameSettingsValue.vapeInstance.getMappingsMapperCompat().DM, this.I, object);
    }

    public void f(Object object) {
        GameSettingsValue.vapeInstance.getMappingsMapperCompat().DM.b(this.I, object);
    }

    public Object i() {
        return MGameSettingsValue.U(GameSettingsValue.vapeInstance.getMappingsMapperCompat().DM, this.I);
    }
}

