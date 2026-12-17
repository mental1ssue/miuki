package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MDirectionVector;
import miuki.su.wrapper.Wrapper;

public class DirectionVector
extends Wrapper {
    public DirectionVector(Object wrappedObject) {
        super(wrappedObject);
    }

    public static DirectionVector positive() {
        return new DirectionVector(MDirectionVector.getPositive(DirectionVector.vapeInstance.getMappings().qx));
    }
}
