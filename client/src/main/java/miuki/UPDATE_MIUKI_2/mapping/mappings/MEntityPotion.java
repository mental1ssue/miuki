package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;
import miuki.su.mapping.MappingMethod;
import miuki.su.mapping.MappingMethodBuilder;
import miuki.su.mapping.mappings.MSPacketMapChunkBulk;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.wrapper.impl.ForgeVersion;

public class MEntityPotion
extends Mapping {
    private MappingMethod getItemMethod;
    private MappingField potionDamageField;
    private MappingMethod getPotionMethod;

    public Object getPotionItem(Object potionEntityHandle) {
        if (ForgeVersion.MC_1_16_5.d()) {
            return this.getItemMethod.invokeObject(potionEntityHandle);
        }
        if (ForgeVersion.MC_1_12_2.d()) {
            return this.getPotionMethod.invokeObject(potionEntityHandle);
        }
        return this.potionDamageField.getObject(potionEntityHandle);
    }

    public MEntityPotion() {
        this(MSPacketMapChunkBulk.getMappingControlFlowToken());
    }

    private MEntityPotion(String mappingControlFlowToken) {
        super(MappedClasses.Zf);
        if (mappingControlFlowToken != null) {
            if (ForgeVersion.MC_1_16_5.d()) {
                this.getItemMethod = ((MappingMethodBuilder)((MappingMethodBuilder)this
                        .methodBuilder("getItem", MappedClasses.VK)
                        .setOwnerClass(MappedClasses.ub))
                        .setOwnerClassForVersion(ForgeVersion.MC_1_21_4.n(), MappedClasses.Y4))
                        .buildMethod();
            } else if (ForgeVersion.MC_1_12_2.d()) {
                this.getPotionMethod = this.Y("getPotion", true, MappedClasses.VK);
            } else {
                this.potionDamageField = this.J("potionDamage", true, MappedClasses.VK);
            }
            if (GuiComponent.getLegacyComponentState() == null) {
                MSPacketMapChunkBulk.setMappingControlFlowToken("JSVoh");
            }
            return;
        }
        if (ForgeVersion.MC_1_16_5.d()) {
            this.getPotionMethod = this.Y("getPotion", true, MappedClasses.VK);
        }
        this.potionDamageField = this.J("potionDamage", true, MappedClasses.VK);
        if (GuiComponent.getLegacyComponentState() == null) {
            MSPacketMapChunkBulk.setMappingControlFlowToken("JSVoh");
        }
    }
}
