package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MRegistry;
import miuki.su.wrapper.Wrapper;

import java.util.Optional;
import java.util.stream.Stream;

public class Registry
extends Wrapper {
    public Object t(int n) {
        return MRegistry.p(Registry.vapeInstance.getMappingsMapperCompat().CV, this.I, n);
    }

    public int K(Object object) {
        return MRegistry.e(Registry.vapeInstance.getMappingsMapperCompat().CV, this.I, object);
    }

    public ResourceLocation W(Object object) {
        return new ResourceLocation(MRegistry.F(Registry.vapeInstance.getMappingsMapperCompat().CV, this.I, object));
    }

    public Optional<Holder> t(ResourceLocation resourceLocation) {
        Object object = this.B(resourceLocation);
        if (object == null) {
            return Optional.empty();
        }
        return Optional.of(this.J(object));
    }


    public Object B(ResourceLocation resourceLocation) {
        return MRegistry.d(Registry.vapeInstance.getMappingsMapperCompat().CV, this.I, resourceLocation.getObject());
    }

    public Stream o() {
        return MRegistry.h(Registry.vapeInstance.getMappingsMapperCompat().CV, this.getObject());
    }

    public Holder J(Object object) {
        return new Holder(MRegistry.S(Registry.vapeInstance.getMappingsMapperCompat().CV, this.I, object));
    }

    public Registry(Object object) {
        super(object);
    }
}

