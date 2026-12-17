package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;

public class MDefaultVertexFormats
extends Mapping {
    private static final String POSITION_COLOR_FIELD_NAME = "POSITION_COLOR";
    private final MappingField positionColorField;

    public static Object getPositionColor(MDefaultVertexFormats mapping) {
        return mapping.readPositionColor();
    }

    private Object readPositionColor() {
        return this.positionColorField.getObject(null);
    }

    public MDefaultVertexFormats() {
        super(MappedClasses.Yo);
        this.positionColorField = this.registerStaticField(POSITION_COLOR_FIELD_NAME, true, MappedClasses.zG);
    }
}

