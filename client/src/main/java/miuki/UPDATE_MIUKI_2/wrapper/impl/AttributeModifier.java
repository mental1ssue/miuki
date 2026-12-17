package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MAttributeModifier;
import miuki.su.wrapper.Wrapper;

import java.util.UUID;

public class AttributeModifier
extends Wrapper {
    public ResourceLocation getResourceLocation() {
        return new ResourceLocation(MAttributeModifier.getResourceLocation(AttributeModifier.vapeInstance.getMappings().hv, this.I));
    }

    public AttributeModifier(Object wrappedObject) {
        super(wrappedObject);
    }

    public double getAmount() {
        return AttributeModifier.vapeInstance.getMappings().hv.getAmount(this.I);
    }

    public UUID getId() {
        return MAttributeModifier.getUuid(AttributeModifier.vapeInstance.getMappings().hv, this.I);
    }
}
