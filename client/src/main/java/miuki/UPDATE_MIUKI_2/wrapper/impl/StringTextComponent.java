package miuki.su.wrapper.impl;

import miuki.su.mapping.MappedClasses;
import miuki.su.wrapper.Wrapper;

public class StringTextComponent
extends Wrapper {

    public StringTextComponent(Object componentHandle) {
        super(componentHandle);
    }

    public TextComponentTranslation getItemStackRenderState() {
        Object renderStateHandle = StringTextComponent.vapeInstance.getMappingsMapperCompat().stringTextComponentBridge
                .getItemStackRenderState(this.I);
        return new TextComponentTranslation(renderStateHandle);
    }

    public String getName() {
        if (MappedClasses.DE != null && ForgeVersion.MC_26_1.d()) {
            return "";
        }
        return StringTextComponent.vapeInstance.getMappingsMapperCompat().stringTextComponentBridge.getName(this.I);
    }
}

