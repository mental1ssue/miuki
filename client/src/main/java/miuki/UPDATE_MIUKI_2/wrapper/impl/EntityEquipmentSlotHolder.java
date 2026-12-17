package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MEntityEquipmentSlotHolder;
import miuki.su.wrapper.Wrapper;

public class EntityEquipmentSlotHolder
extends Wrapper {
    public EntityEquipmentSlot getSlot() {
        return new EntityEquipmentSlot(MEntityEquipmentSlotHolder.getSlot(EntityEquipmentSlotHolder.vapeInstance.getMappingsMapperCompat().hh, this.I));
    }

    public EntityEquipmentSlotHolder(Object wrappedObject) {
        super(wrappedObject);
    }
}
