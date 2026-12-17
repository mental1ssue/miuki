package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class PrivateNullWrapperSentinel
extends Wrapper {
    private PrivateNullWrapperSentinel() {
        super(null);
    }
}

