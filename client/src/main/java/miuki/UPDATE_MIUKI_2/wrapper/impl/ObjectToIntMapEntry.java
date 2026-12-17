package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class ObjectToIntMapEntry
extends Wrapper {
    public int getIntValue() {
        return ObjectToIntMapEntry.vapeInstance.getMappings().objectToIntMapEntry.getIntValue(this.I);
    }

    public ObjectToIntMapEntry(Object wrappedObject) {
        super(wrappedObject);
    }

    public Object getKey() {
        return ObjectToIntMapEntry.vapeInstance.getMappings().objectToIntMapEntry.getKey(this.I);
    }
}
