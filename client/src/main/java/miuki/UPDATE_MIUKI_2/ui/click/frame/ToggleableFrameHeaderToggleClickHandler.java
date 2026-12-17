package miuki.su.ui.click.frame;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.frame.ToggleableFrameHeaderComponent;

class ToggleableFrameHeaderToggleClickHandler
implements GuiClickListener {
    final ToggleableFrameHeaderComponent w;

    @Override
    public void onPrimaryClick() {
        ToggleableFrameHeaderComponent toggleableFrameHeaderComponent = this.w;
        boolean bl = !ToggleableFrameHeaderComponent.i(this.w);
        ToggleableFrameHeaderComponent.a(toggleableFrameHeaderComponent, bl);
        this.w.R();
    }


    ToggleableFrameHeaderToggleClickHandler(ToggleableFrameHeaderComponent toggleableFrameHeaderComponent) {
        this.w = toggleableFrameHeaderComponent;
    }
}

