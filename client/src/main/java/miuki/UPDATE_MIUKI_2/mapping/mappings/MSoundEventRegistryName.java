package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;

public class MSoundEventRegistryName
extends Mapping {
    private static final String NAME_FIELD_NAME = "name";
    private final MappingField nameField;

    public static Object getName(MSoundEventRegistryName mapping, Object soundEvent) {
        return mapping.readName(soundEvent);
    }

    private Object readName(Object soundEvent) {
        return this.nameField.getObject(soundEvent);
    }

    public MSoundEventRegistryName() {
        super(MappedClasses.SPRITE_CONTENTS);
        this.nameField = this.J(NAME_FIELD_NAME, true, MappedClasses.zC);
    }
}

