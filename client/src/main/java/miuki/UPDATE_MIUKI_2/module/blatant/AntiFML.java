package miuki.su.module.blatant;

import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPacketReceive;
import miuki.su.event.impl.EventPacketSend;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.Category;
import miuki.su.module.Mod;

public class AntiFML
extends Mod {
    private static final long MOD_ID = -7613235170337351361L;

    @EventHandler
    public void onPacketReceive(EventPacketReceive eventPacketReceive) {
    }

    @EventHandler
    public void onPacketSend(EventPacketSend eventPacketSend) {
        if (eventPacketSend.getPacket().getObject().getClass().getName().toLowerCase().contains(MappedClasses.F0)) {
            eventPacketSend.setCancelled(true);
        }
    }

    @Override
    public boolean isBlatantMod() {
        return true;
    }

    public AntiFML() {
        super("Anti-FML", (int)MOD_ID, Category.OTHER, "Some servers prevent Forge from connecting\nthis will bypass that.\nYou must reconnect to the server inorder for this to work.");
    }

}

