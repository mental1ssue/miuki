package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;
import java.util.List;

public class Ordering
extends Wrapper {
    public Ordering(Object wrappedObject) {
        super(wrappedObject);
    }

    public List sortedCopy(Iterable iterable) {
        return Ordering.vapeInstance.getMappingsMapperCompat().qm.sortedCopy(this.I, iterable);
    }
}
