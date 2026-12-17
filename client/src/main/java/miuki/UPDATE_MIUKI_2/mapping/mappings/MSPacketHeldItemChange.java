package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingMethod;

public class MSPacketHeldItemChange
extends Mapping {
    private final MappingMethod closeWindowPacketConstructor;

    public MSPacketHeldItemChange() {
        super(MappedClasses.l7);
        this.closeWindowPacketConstructor = this.Y("<init>", false, Void.TYPE, new Class[]{Integer.TYPE});
    }

    public Object createCloseWindowPacket(int windowId) {
        return this.closeWindowPacketConstructor.newInstance(windowId);
    }
}

