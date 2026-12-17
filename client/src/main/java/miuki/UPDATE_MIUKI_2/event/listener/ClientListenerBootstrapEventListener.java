package miuki.su.event.listener;

import miuki.su.event.EventHandler;
import miuki.su.event.EventListener;
import miuki.su.event.EventPriority;
import miuki.su.event.impl.EventLivingUpdate;
import miuki.su.event.impl.EventPacketReceive;
import miuki.su.mapping.MappedClasses;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.wrapper.impl.Entity;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.SPacketEntityStatus;
import miuki.su.wrapper.impl.WorldClient;

public class ClientListenerBootstrapEventListener
implements EventListener {
    private static GuiComponent[] obfuscationState;


    @EventHandler(priority=EventPriority.LOW)
    public void onPacketReceive(EventPacketReceive eventPacketReceive) {
        if (!eventPacketReceive.getPacket().isInstance(MappedClasses.lU)) {
            return;
        }
        SPacketEntityStatus entityStatusPacket = new SPacketEntityStatus(eventPacketReceive.getPacket().getObject());
        WorldClient world = Minecraft.theWorld();
        if (world.isNull()) {
            return;
        }
        Entity entity = world.V(entityStatusPacket.getEntityId());
        if (entity.isNull()) {
            return;
        }
        new EventLivingUpdate(entity).fire();
    }

    static {
        if (ClientListenerBootstrapEventListener.getObfuscationState() != null) {
            ClientListenerBootstrapEventListener.setObfuscationState(new GuiComponent[1]);
        }
    }

    public static GuiComponent[] getObfuscationState() {
        return obfuscationState;
    }

    public static void setObfuscationState(GuiComponent[] state) {
        obfuscationState = state;
    }
}

