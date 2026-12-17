package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;

public class MCPacketUseEntityActionPacket
extends Mapping {
    private static final String LOCATION_FIELD_NAME = "location";
    private final MappingField locationField;

    public MCPacketUseEntityActionPacket() {
        super(MappedClasses.uL);
        this.locationField = this.J(LOCATION_FIELD_NAME, true, MappedClasses.qP);
    }

    public Object getLocation(Object packet) {
        return this.locationField.getObject(packet);
    }
}

