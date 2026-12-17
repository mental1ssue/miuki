package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;

public class MSPacketMapChunkBulk
extends Mapping {
    private static String mappingControlFlowToken;

    public MSPacketMapChunkBulk() {
        super(MappedClasses.uv);
    }

    public static String getMappingControlFlowToken() {
        return mappingControlFlowToken;
    }

    public static void setMappingControlFlowToken(String token) {
        mappingControlFlowToken = token;
    }

    static {
        if (MSPacketMapChunkBulk.getMappingControlFlowToken() == null) {
            MSPacketMapChunkBulk.setMappingControlFlowToken("ih9zKb");
        }
    }
}
