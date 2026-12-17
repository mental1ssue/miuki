package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingField;
import miuki.su.wrapper.Wrapper;

public class MEnumHand
extends Mapping {
    private final MappingField offHandField;
    private final MappingField mainHandField;

    public MEnumHand() {
        super(MappedClasses.Yf);
        this.mainHandField = this.registerStaticField("MAIN_HAND", Wrapper.isNativeAvailable, MappedClasses.Yf);
        this.offHandField = this.registerStaticField("OFF_HAND", Wrapper.isNativeAvailable, MappedClasses.Yf);
    }

    public Object getOffHand() {
        return this.offHandField.getObject(null);
    }

    public Object getMainHand() {
        return this.mainHandField.getObject(null);
    }
}

