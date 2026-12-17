package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;
import miuki.su.mapping.MappingFieldBuilder;
import miuki.su.wrapper.impl.ForgeVersion;

public class MResourceKey
extends Mapping {
    private final MappingField locationField;

    public MResourceKey() {
        super(MappedClasses.qB);
        this.locationField = ((MappingFieldBuilder)this.fieldBuilder("location", MappedClasses.zC).setNameForVersion(ForgeVersion.MC_1_21_11.n(), "identifier")).buildField();
    }

    public static Object getLocation(MResourceKey mapping, Object resourceKey) {
        return mapping.readLocation(resourceKey);
    }

    private Object readLocation(Object resourceKey) {
        return this.locationField.getObject(resourceKey);
    }
}

