package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MNetworkManager;
import miuki.su.wrapper.Wrapper;

public class NetworkManager
extends Wrapper {

    public void G(Packet packet) {
        if (ForgeVersion.MC_1_20_6.d()) {
            MNetworkManager.m(NetworkManager.vapeInstance.getMappingsMapperCompat().Do, this.I, packet.getObject(), null, true);
            return;
        }
        MNetworkManager.B(NetworkManager.vapeInstance.getMappingsMapperCompat().Do, this.I, packet.getObject());
    }

    public EntityFishHookState getChannel() {
        return new EntityFishHookState(MNetworkManager.getChannel(NetworkManager.vapeInstance.getMappingsMapperCompat().Do, this.I));
    }

    public NetworkPacketHandle c() {
        return new NetworkPacketHandle(MNetworkManager.U(NetworkManager.vapeInstance.getMappingsMapperCompat().Do, this.I));
    }

    public NetworkManager(Object object) {
        super(object);
    }
}

