package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MChannel;
import miuki.su.wrapper.Wrapper;

public class Channel
extends Wrapper {
    public boolean usesBlockLight() {
        return MChannel.usesBlockLight(Channel.vapeInstance.getMappingsMapperCompat().bakedModel, this.I);
    }

    public Channel(Object handle) {
        super(handle);
    }
}
