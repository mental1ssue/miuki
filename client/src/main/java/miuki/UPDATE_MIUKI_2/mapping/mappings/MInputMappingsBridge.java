package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingMethod;

public class MInputMappingsBridge
extends Mapping {
    private static final String GET_INPUT_BY_CODE = "getInputByCode";
    private final MappingMethod getInputByCodeMethod;

    public MInputMappingsBridge() {
        super(MappedClasses.Q);
        this.getInputByCodeMethod = this.registerStaticMethod(
                GET_INPUT_BY_CODE, true, MappedClasses.zp, new Class[]{Integer.TYPE, Integer.TYPE});
    }

    public Object getInputByCode(int keyCode, int scanCode) {
        return this.getInputByCodeMethod.invokeObject(null, keyCode, scanCode);
    }

    public Object getInputByCode(Object keyEvent) {
        return this.getInputByCodeMethod.invokeObject(null, keyEvent);
    }
}
