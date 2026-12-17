package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;
import miuki.su.mapping.mappings.MSPacketEntityVelocity;
import miuki.su.wrapper.impl.ForgeVersion;

public class MSPacketEntityStatus
extends Mapping {
    private MappingField entityIdField;
    private MappingField logicOpcodeField;

    public MSPacketEntityStatus() {
        this(MSPacketEntityVelocity.getPacketMappingControlFlowState());
    }

    private MSPacketEntityStatus(int[] controlFlowState) {
        super(MappedClasses.lU);
        if (controlFlowState != null) {
            if (ForgeVersion.MC_1_7_10.L()) {
                this.entityIdField = this.J("field_149164_a", true, Integer.TYPE);
                this.logicOpcodeField = this.J("field_149163_b", true, Byte.TYPE);
            } else {
                this.entityIdField = this.J("entityId", true, Integer.TYPE);
                this.logicOpcodeField = this.J("logicOpcode", true, Byte.TYPE);
            }
            return;
        }
        this.logicOpcodeField = this.J("logicOpcode", true, Byte.TYPE);
    }

    public byte getLogicOpcode(Object packet) {
        return (byte)this.logicOpcodeField.getInt(packet);
    }

    public int getEntityId(Object packet) {
        return this.entityIdField.getInt(packet);
    }

}

