package miuki.su.event.listener;

import miuki.su.event.EventHandler;
import miuki.su.event.EventListener;
import miuki.su.event.impl.EventPacketReceive;
import miuki.su.mapping.MappedClasses;
import miuki.su.wrapper.impl.PlayerEventNameFormat;

public class VapeLifecycleEventListener
implements EventListener {

    @EventHandler
    public void onPacketReceive(EventPacketReceive eventPacketReceive) {
        PlayerEventNameFormat resourcePackPacket;
        String resourcePackUrl;
        if (eventPacketReceive.getPacket().isInstance(MappedClasses.l3) && (resourcePackUrl = (resourcePackPacket = new PlayerEventNameFormat(eventPacketReceive.getPacket())).getUrl()).contains("miukiclient")) {
            resourcePackPacket.setUrl(resourcePackUrl.replace("miukiclient", "-"));
        }
    }
}

