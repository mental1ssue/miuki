package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MContainer;
import miuki.su.wrapper.Wrapper;

import java.util.ArrayList;
import java.util.List;

public class Container
extends Wrapper {
    public Slot getSlot(int slotIndex) {
        return new Slot(MContainer.getSlot(Container.vapeInstance.getMappings().container, this.I, slotIndex));
    }

    public Container(Object object) {
        super(object);
    }

    public ItemStack getCarried() {
        return new ItemStack(MContainer.getCarried(Container.vapeInstance.getMappings().container, this.I));
    }

    public List<Slot> getInventorySlots() {
        List slotHandles = Container.vapeInstance.getMappings().container.getSlots(this.I);
        ArrayList<Slot> slots = new ArrayList<Slot>();
        for (Object slotHandle : slotHandles) {
            slots.add(new Slot(slotHandle));
        }
        return slots;
    }

    public int getWindowId() {
        return Container.vapeInstance.getMappings().container.getWindowId(this.I);
    }
}
