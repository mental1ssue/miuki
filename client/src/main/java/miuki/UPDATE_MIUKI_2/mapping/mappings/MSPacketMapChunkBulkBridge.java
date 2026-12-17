package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;

public class MSPacketMapChunkBulkBridge
extends Mapping {
    private final MappingField xPositionsField;
    private final MappingField chunksDataField;
    private final MappingField zPositionsField;

    public int[] getXPositions(Object packet) {
        return this.xPositionsField.getIntArray(packet);
    }

    public int[] getZPositions(Object packet) {
        return this.zPositionsField.getIntArray(packet);
    }

    public Object[] getChunksData(Object packet) {
        return this.chunksDataField.getObjectArray(packet);
    }

    public MSPacketMapChunkBulkBridge() {
        super(MappedClasses.zB);
        this.xPositionsField = this.J("xPositions", true, int[].class);
        this.zPositionsField = this.J("zPositions", true, int[].class);
        this.chunksDataField = this.J("chunksData", true, MappedClasses.lW);
    }
}

