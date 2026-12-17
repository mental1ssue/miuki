package miuki.su.ui.click.component;

import miuki.su.MiukiClient;
import miuki.su.module.none.ClientSettings;
import miuki.su.ui.click.component.GuiKeyTypedListener;

public class GuiKeyTypedDispatcher {
    public static void dispatch(char character, int keyCode) {
        ClientSettings clientSettings = MiukiClient.INSTANCE.getModManager().getMod(ClientSettings.class);
        if (ClientSettings.activeComponent != null) {
            for (GuiKeyTypedListener keyTypedListener : ClientSettings.activeComponent.getKeyTypedListeners()) {
                keyTypedListener.onKeyTyped(character, keyCode);
            }
        }
    }
}
