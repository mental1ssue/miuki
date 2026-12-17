package miuki.su.ui.click.frame.impl;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.impl.ClientSettingsSearchFrameHeader;

class ClientSettingsSearchFrameHeaderSearchFocusClickHandler
implements GuiClickListener {
    final ClientSettingsSearchFrameHeader q;

    @Override
    public void onPrimaryClick() {
        this.q.focusSearchInput();
    }

    ClientSettingsSearchFrameHeaderSearchFocusClickHandler(ClientSettingsSearchFrameHeader clientSettingsSearchFrameHeader) {
        this.q = clientSettingsSearchFrameHeader;
    }
}
