package miuki.su.ui.click.frame;

import miuki.su.module.none.ClientSettings;
import miuki.su.ui.click.component.GuiClickListener;

public class FrameHeaderMainLayerClickHandler
implements GuiClickListener {
    @Override
    public void onPrimaryClick() {
        ClientSettings.INSTANCE.switchFrameStack(ClientSettings.mainStack);
    }
}
