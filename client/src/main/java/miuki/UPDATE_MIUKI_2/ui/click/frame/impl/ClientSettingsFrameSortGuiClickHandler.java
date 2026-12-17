package miuki.su.ui.click.frame.impl;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.impl.ClientSettingsFrame;

public class ClientSettingsFrameSortGuiClickHandler
implements GuiClickListener {
    final ClientSettingsFrame c;

    public ClientSettingsFrameSortGuiClickHandler(ClientSettingsFrame sG2) {
        this.c = sG2;
    }

    @Override
    public void onPrimaryClick() {
        ClientSettingsFrame.a(this.c);
    }
}
