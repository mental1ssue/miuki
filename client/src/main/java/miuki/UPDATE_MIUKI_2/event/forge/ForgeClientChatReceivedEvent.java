package miuki.su.event.forge;

import miuki.su.event.EventHandler;
import miuki.su.event.EventListener;
import miuki.su.event.EventPriority;
import miuki.su.event.impl.EventChat;
import miuki.su.event.impl.EventPacketReceive;
import miuki.su.mapping.MappedClasses;
import miuki.su.wrapper.impl.ClientChatReceivedEvent;
import miuki.su.wrapper.impl.ForgeVersion;

public class ForgeClientChatReceivedEvent
implements EventListener {

    @EventHandler(priority=EventPriority.LOW)
    public void onPacketReceive(EventPacketReceive eventPacketReceive) {
        if (!eventPacketReceive.getPacket().isInstance(MappedClasses.Zu)) {
            return;
        }
        if (ForgeVersion.MC_1_20_6.d()) {
            return;
        }
        ClientChatReceivedEvent clientChatReceivedEvent = new ClientChatReceivedEvent(eventPacketReceive.getPacket().getObject());
        EventChat eventChat = new EventChat(clientChatReceivedEvent.P());
        eventChat.fire();
        if (eventChat.isCanceled()) {
            eventPacketReceive.setCancelled(true);
        } else {
            clientChatReceivedEvent.t(eventChat.getMessage());
        }
    }
}

