package miuki.su.unmap;

import miuki.su.unmap.PropertyKey;

public final class PropertyContainerBooleanKeyA
extends PropertyKey<Boolean> {
    @Override
    public Boolean getDefaultValue() {
        return this.getFalseDefault();
    }

    Boolean getFalseDefault() {
        return false;
    }
}
