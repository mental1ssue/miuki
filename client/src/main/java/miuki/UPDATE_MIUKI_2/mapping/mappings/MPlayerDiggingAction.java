package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;

public class MPlayerDiggingAction
extends Mapping {
    private static final String RELEASE_USE_ITEM_FIELD_NAME = "RELEASE_USE_ITEM";
    private final MappingField releaseUseItemField;

    public MPlayerDiggingAction() {
        super(MappedClasses.FL);
        this.releaseUseItemField = this.registerStaticField(RELEASE_USE_ITEM_FIELD_NAME, true, MappedClasses.FL);
    }

    public Object getReleaseUseItem() {
        return this.releaseUseItemField.getObject(null);
    }
}

