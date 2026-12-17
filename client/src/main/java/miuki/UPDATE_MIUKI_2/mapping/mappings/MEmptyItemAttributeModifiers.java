package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingMethod;

public class MEmptyItemAttributeModifiers
extends Mapping {
    private static final String CREATE_METHOD_NAME = "create";
    private final MappingMethod createMethod;

    public static Object create(MEmptyItemAttributeModifiers mapping) {
        return mapping.invokeCreate();
    }

    private Object invokeCreate() {
        return this.createMethod.invokeObject(null, new Object[0]);
    }

    public MEmptyItemAttributeModifiers() {
        super(MappedClasses.V1);
        this.createMethod = this.registerStaticMethod(CREATE_METHOD_NAME, false, MappedClasses.V1, new Class[]{});
    }
}

