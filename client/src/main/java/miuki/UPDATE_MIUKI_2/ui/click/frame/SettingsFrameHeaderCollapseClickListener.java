package miuki.su.ui.click.frame;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.CollapsibleFrame;
import miuki.su.ui.click.frame.Frame;
import miuki.su.ui.click.frame.SettingsFrameHeaderComponent;

class SettingsFrameHeaderCollapseClickListener
implements GuiClickListener {
    final SettingsFrameHeaderComponent C;
    final Frame V;


    @Override
    public void onPrimaryClick() {
        if (this.V instanceof CollapsibleFrame) {
            ((CollapsibleFrame)((Object)this.V)).w();
        }
    }

    SettingsFrameHeaderCollapseClickListener(SettingsFrameHeaderComponent settingsFrameHeaderComponent, Frame frame) {
        this.C = settingsFrameHeaderComponent;
        this.V = frame;
    }
}

