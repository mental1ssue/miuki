package miuki.su.wrapper.impl;

import miuki.su.wrapper.Wrapper;

import java.util.ArrayList;
import java.util.List;

public class ClientChunkProvider
extends Wrapper {
    public ClientChunkProvider(Object object) {
        super(object);
    }

    public List<Chunk> L() {
        List list = ClientChunkProvider.vapeInstance.getMappingsMapperCompat().Dr.getChunkListing(this.I);
        ArrayList<Chunk> arrayList = new ArrayList<Chunk>();
        for (Object e : list) {
            arrayList.add(new Chunk(e));
        }
        return arrayList;
    }
}
