package miuki.su.wrapper.impl;

import miuki.su.wrapper.impl.Block;
import miuki.su.wrapper.impl.BlockState;

public class BlockStatePredicate
extends BlockState {
    public BlockStatePredicate(Object object) {
        super(object);
    }

    public boolean w(Block px_12) {
        return this.getBlock().equals(px_12);
    }
}

