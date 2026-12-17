package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MMatrixStackEntry;
import miuki.su.wrapper.Wrapper;

public class MatrixStackEntry
extends Wrapper {
    public Matrix4f getMatrix() {
        return new Matrix4f(MMatrixStackEntry.getMatrix(MatrixStackEntry.vapeInstance.getMappingsMapperCompat().CK, this.I));
    }

    public MatrixStackEntry(Object wrappedObject) {
        super(wrappedObject);
    }
}
