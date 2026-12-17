package miuki.su.ui.click.frame.impl;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.ui.click.frame.impl.ClientSettingsFrame;
import miuki.su.ui.click.frame.impl.ClientSettingsSectionFrame;

public class ClientSettingsFrameSectionOpenClickHandler
implements GuiClickListener {
    final String c;
    final ClientSettingsFrame I;

    @Override
    public void onPrimaryClick() {
        ClientSettingsSectionFrame clientSettingsSectionFrame = ClientSettingsFrame.m(this.I, this.c);
        clientSettingsSectionFrame.addChildren((GuiComponent[])ClientSettingsFrame.t(this.I).get(this.c));
    }

    public ClientSettingsFrameSectionOpenClickHandler(ClientSettingsFrame sG2, String string) {
        this.I = sG2;
        this.c = string;
    }
}
