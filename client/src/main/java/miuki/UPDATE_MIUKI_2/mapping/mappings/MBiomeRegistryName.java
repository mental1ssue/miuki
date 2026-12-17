package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;
import miuki.su.mapping.mappings.MBiomeRegistrySwitch;
import miuki.su.ui.click.component.GuiComponent;

public class MBiomeRegistryName
extends Mapping {
    private static final String NAME_FIELD_NAME = "name";
    private final MappingField nameField;


    public MBiomeRegistryName() {
        this(MBiomeRegistrySwitch.getBiomeRegistryControlFlowState());
    }

    private MBiomeRegistryName(int[] biomeRegistryControlFlowState) {
        super(MappedClasses.h);
        this.nameField = this.J(NAME_FIELD_NAME, true, String.class);
        if (biomeRegistryControlFlowState != null) {
            return;
        }
        GuiComponent.setLegacyComponentState(new GuiComponent[5]);
    }

    private String readName(Object registryName) {
        return (String)this.nameField.getObject(registryName);
    }

    public static String getName(MBiomeRegistryName mapping, Object registryName) {
        return mapping.readName(registryName);
    }
}

