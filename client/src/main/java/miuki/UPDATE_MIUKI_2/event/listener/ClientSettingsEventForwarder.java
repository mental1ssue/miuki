package miuki.su.event.listener;

import miuki.su.MiukiClient;
import miuki.su.event.EventHandler;
import miuki.su.event.EventListener;
import miuki.su.event.impl.EventPreRenderTick;
import miuki.su.event.impl.EventPreTick;
import miuki.su.friend.ui.OnlinePlayerPreviewComponent;
import miuki.su.module.none.ClientSettings;
import miuki.su.utils.render.RenderUtils;

public class ClientSettingsEventForwarder
implements EventListener {
    private ClientSettings clientSettings;


    @EventHandler
    public void onPreRenderTick(EventPreRenderTick eventPreRenderTick) {
        ClientSettings clientSettings = this.getClientSettings();
        if (clientSettings == null) {
            return;
        }
        OnlinePlayerPreviewComponent.instance.onPreRenderTick(eventPreRenderTick);
        RenderUtils.C();
        clientSettings.updateGuiScale();
    }

    private ClientSettings getClientSettings() {
        if (this.clientSettings == null) {
            this.clientSettings = MiukiClient.INSTANCE.getModManager().getMod(ClientSettings.class);
        }
        return this.clientSettings;
    }

    @EventHandler
    public void onTick(EventPreTick eventPreTick) {
        ClientSettings clientSettings = this.getClientSettings();
        if (clientSettings == null) {
            return;
        }
        clientSettings.onTick();
    }
}

