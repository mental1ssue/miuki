package miuki.su.ui.click.component.input;

import miuki.su.MiukiClient;
import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.input.BindableInputComponent;

class BindableInputComponentCaptureToggleClickHandler
implements GuiClickListener {
    final BindableInputComponent owner;

    BindableInputComponentCaptureToggleClickHandler(BindableInputComponent bindableInputComponent) {
        this.owner = bindableInputComponent;
    }

    @Override
    public void onPrimaryClick() {
        if (this.owner.getCaptureTask().isCapturing()) {
            this.owner.getBindLabel().setToolTips(null);
            this.owner.w(this.owner.buildTooltipText());
            return;
        }
        if (this.owner.supportsActivationModeConfiguration() && this.owner.isShiftPressed()) {
            this.owner.getBendable().toggleActivationMode();
            MiukiClient.INSTANCE.saveAndStop();
            return;
        }
        this.owner.getCaptureTask().run();
    }

}

