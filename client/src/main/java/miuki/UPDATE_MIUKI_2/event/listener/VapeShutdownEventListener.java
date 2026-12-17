package miuki.su.event.listener;

import miuki.su.config.ClientSettings;
import miuki.su.event.EventHandler;
import miuki.su.event.EventListener;
import miuki.su.event.EventPriority;
import miuki.su.event.impl.EventPacketSend;
import miuki.su.wrapper.impl.Packet;
import miuki.su.wrapper.impl.UseEntityPacketBridge;

public class VapeShutdownEventListener
implements EventListener {

    @EventHandler(priority=EventPriority.LOWEST)
    public void onPacketSend(EventPacketSend eventPacketSend) {
        UseEntityPacketBridge useEntityPacketBridge;
        int entityId;
        Packet packet = eventPacketSend.getPacket();
        if (UseEntityPacketBridge.isUseEntityPacket(packet) && ClientSettings.isReservedEntityId(entityId = (useEntityPacketBridge = new UseEntityPacketBridge(packet.getObject())).getEntityId())) {
            eventPacketSend.setCancelled(true);
        }
    }
}

