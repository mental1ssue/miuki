package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MSlot;
import miuki.su.wrapper.Wrapper;

public class Slot
extends Wrapper {
    public Slot(Object object) {
        super(object);
    }


    public int getSlotIndex() {
        return MSlot.getSlotIndex(Slot.vapeInstance.getMappingsMapperCompat().slot, this.getObject());
    }

    public Inventory getInventory() {
        return new Inventory(MSlot.getInventoryOrContainer(Slot.vapeInstance.getMappingsMapperCompat().slot, this.getObject()));
    }

    public int getSlotNumber() {
        return MSlot.getSlotNumber(Slot.vapeInstance.getMappingsMapperCompat().slot, this.getObject());
    }

    public ItemStack getStack() {
        return new ItemStack(Slot.vapeInstance.getMappingsMapperCompat().slot.getStack(this.getObject()));
    }

    public boolean hasStack() {
        if (ForgeVersion.MC_26_1.d()) {
            boolean hasStack = !this.getStack().isNull();
            return hasStack;
        }
        boolean hasStack = Slot.vapeInstance.getMappingsMapperCompat().slot.getStack(this.getObject()) != null;
        return hasStack;
    }
}

