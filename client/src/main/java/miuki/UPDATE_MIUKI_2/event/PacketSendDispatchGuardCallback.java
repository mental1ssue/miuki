package miuki.su.event;

import miuki.su.event.impl.EventPacketSend;
import miuki.su.utils.network.PacketDispatchGuard;

public class PacketSendDispatchGuardCallback {
    private final EventPacketSend event;

    public PacketSendDispatchGuardCallback(EventPacketSend eventPacketSend) {
        this.event = eventPacketSend;
    }

    public void dispatch(PacketDispatchGuard dispatchGuard) {
        dispatchGuard.o(this.event);
    }
}
