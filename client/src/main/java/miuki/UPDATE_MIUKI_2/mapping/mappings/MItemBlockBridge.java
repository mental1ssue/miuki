package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;

public class MItemBlockBridge
extends Mapping {
    private static final String BLOCK_FIELD_NAME = "block";
    private final MappingField blockField;

    public Object getBlock(Object itemBlock) {
        return this.blockField.getObject(itemBlock);
    }

    public MItemBlockBridge() {
        super(MappedClasses.Vw);
        this.blockField = this.J(BLOCK_FIELD_NAME, true, MappedClasses.Zk);
    }
}

