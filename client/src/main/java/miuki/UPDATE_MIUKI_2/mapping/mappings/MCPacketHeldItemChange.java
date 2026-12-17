package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;
import miuki.su.mapping.MappingMethod;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.wrapper.Wrapper;
import miuki.su.wrapper.impl.ForgeVersion;

public class MCPacketHeldItemChange
extends Mapping {
    private final MappingMethod constructor;
    private final MappingField selectedSlotField;

    public MCPacketHeldItemChange() {
        this(MPacketIdFactory.getPacketMappingControlFlowState());
    }

    private MCPacketHeldItemChange(GuiComponent[] controlFlowState) {
        super(MappedClasses.e);
        if (ForgeVersion.MC_1_8_9.L()) {
            this.selectedSlotField = this.J("slotId", true, Integer.TYPE);
        } else if (ForgeVersion.MC_1_7_10.L() && Wrapper.vapeInstance.isVanillaMinecraftPresent()) {
            this.selectedSlotField = this.J("slotId", true, Integer.TYPE);
        } else {
            this.selectedSlotField = this.J("field_149615_a", Wrapper.isNativeAvailable, Integer.TYPE);
        }
        this.constructor = this.Y("<init>", false, Void.TYPE, new Class[]{Integer.TYPE});
    }

    public void setSelectedSlot(Object packet, int selectedSlot) {
        this.selectedSlotField.setInt(packet, selectedSlot);
    }

    public int getSelectedSlot(Object packet) {
        return this.selectedSlotField.getInt(packet);
    }

    public Object createPacket(int selectedSlot) {
        return this.constructor.newInstance(selectedSlot);
    }
}
