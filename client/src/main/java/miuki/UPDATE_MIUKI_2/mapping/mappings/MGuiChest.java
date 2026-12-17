package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;
import miuki.su.mapping.mappings.MGuiContainer;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.wrapper.impl.ForgeVersion;

public class MGuiChest
extends Mapping {
    private final MappingField lowerChestInventoryField;

    public Object getLowerChestInventory(Object screenHandle) {
        return this.lowerChestInventoryField.getObject(screenHandle);
    }

    public MGuiChest() {
        this(MGuiContainer.l());
    }

    private MGuiChest(String[] legacyMappingState) {
        super(MappedClasses.qs);
        if (legacyMappingState != null) {
            if (ForgeVersion.MC_1_16_5.d()) {
                this.lowerChestInventoryField = this.registerInstanceFieldForOwner(
                        MappedClasses.zZ, "lowerChestInventory", true, MappedClasses.l0);
            } else {
                this.lowerChestInventoryField = this.J("lowerChestInventory", true, MappedClasses.l0);
            }
            if (GuiComponent.getLegacyComponentState() == null) {
                MGuiContainer.r(new String[4]);
            }
            return;
        }
        this.lowerChestInventoryField = this.J("lowerChestInventory", true, MappedClasses.l0);
        if (GuiComponent.getLegacyComponentState() == null) {
            MGuiContainer.r(new String[4]);
        }
    }

}
