package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

public class ChunkProvider
extends Wrapper {
    public boolean isChunkLoaded(int chunkX, int chunkZ) {
        return ChunkProvider.vapeInstance.getMappingsMapperCompat().chunkProvider
                .chunkExists(this.I, chunkX, chunkZ);
    }

    public ChunkProvider(Object chunkProviderHandle) {
        super(chunkProviderHandle);
    }
}
