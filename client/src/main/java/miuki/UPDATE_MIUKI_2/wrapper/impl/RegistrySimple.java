package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MRegistrySimple;
import miuki.su.wrapper.Wrapper;
import java.util.Set;

public class RegistrySimple
extends Wrapper {
    public Object S(Object object) {
        return MRegistrySimple.s(RegistrySimple.vapeInstance.getMappings().hD, this.I, object);
    }

    public Set D() {
        return RegistrySimple.vapeInstance.getMappings().hD.g(this.I);
    }

    public RegistrySimple(Object object) {
        super(object);
    }
}

