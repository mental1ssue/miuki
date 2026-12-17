package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;
import miuki.su.mapping.MappingMethod;
import miuki.su.mapping.mappings.MTextComponentTranslationBridge;
import miuki.su.ui.click.component.GuiComponent;

public class MGlStateManagerFogStateObject
extends Mapping {
    private final MappingMethod resetMethod;
    private final MappingField currentField;

    public Object getCurrent(Object fogStateHandle) {
        return this.currentField.getObject(fogStateHandle);
    }

    public MGlStateManagerFogStateObject() {
        this(MTextComponentTranslationBridge.isControlFlowStateEnabled());
    }

    private MGlStateManagerFogStateObject(boolean controlFlowState) {
        super(MappedClasses.i);
        this.currentField = this.J("current", true, MappedClasses.zM);
        this.resetMethod = this.Y("reset", true, Void.TYPE);
        if (controlFlowState) {
            return;
        }
        GuiComponent.setLegacyComponentState(new GuiComponent[4]);
    }


    public void reset(Object fogStateHandle) {
        this.resetMethod.invokeVoidNoArgs(fogStateHandle);
    }
}

