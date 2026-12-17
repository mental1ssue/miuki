package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;
import miuki.su.mapping.MappingMethod;

public class MTrajectoriesItemBridge
extends Mapping {
    private final MappingMethod isChargedMethod;

    public MTrajectoriesItemBridge() {
        super(MappedClasses.YA);
        this.isChargedMethod = this.registerStaticMethod("isCharged", true, Boolean.TYPE, new Class[]{MappedClasses.VK});
    }

    public boolean isCharged(Object itemStack) {
        return this.isChargedMethod.invokeBoolean(null, itemStack);
    }
}

