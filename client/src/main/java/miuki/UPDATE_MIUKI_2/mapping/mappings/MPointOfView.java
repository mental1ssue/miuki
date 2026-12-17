package miuki.su.mapping.mappings;

import miuki.su.asm.helper.DescUtils;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingMethod;

public class MPointOfView
extends Mapping {
    private static final String VALUES_METHOD_NAME = "values";
    private final MappingMethod valuesMethod;

    public Object[] values() {
        return this.valuesMethod.invokeObjectArray(null, new Object[0]);
    }

    public MPointOfView() {
        super(MappedClasses.ZR);
        this.valuesMethod = this.registerStaticMethod(VALUES_METHOD_NAME, true, DescUtils.getArrayType(MappedClasses.ZR), new Class[]{});
    }
}

