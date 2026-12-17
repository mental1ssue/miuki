package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;

public class MRenderItemContext
extends Mapping {
    private static final String GUI_FIELD_NAME = "GUI";
    private final MappingField guiField;

    public static Object getGui(MRenderItemContext mapping) {
        return mapping.readGui();
    }

    public MRenderItemContext() {
        super(MappedClasses.YK);
        this.guiField = this.registerStaticField(GUI_FIELD_NAME, true, MappedClasses.YK);
    }

    private Object readGui() {
        return this.guiField.getObject(null);
    }
}

