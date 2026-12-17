package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MServerData;
import miuki.su.wrapper.Wrapper;

public class ServerData
extends Wrapper {
    public ServerData(Object wrappedObject) {
        super(wrappedObject);
    }

    public String getServerIp() {
        return MServerData.getServerIp(ServerData.vapeInstance.getMappingsMapperCompat().ht, this.I);
    }
}
