package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MCaughtEntityActionBridge;
import miuki.su.wrapper.Wrapper;

public class CaughtEntity
extends Wrapper {
    public CaughtEntity(Object object) {
        super(object);
    }

    public boolean inEventLoop() {
        return MCaughtEntityActionBridge.inEventLoop(CaughtEntity.vapeInstance.getMappingsMapperCompat().eventLoop, this.I);
    }

    public void execute(Runnable runnable) {
        MCaughtEntityActionBridge.execute(CaughtEntity.vapeInstance.getMappingsMapperCompat().eventLoop, this.I, runnable);
    }
}
