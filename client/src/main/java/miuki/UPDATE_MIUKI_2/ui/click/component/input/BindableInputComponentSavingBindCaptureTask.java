package miuki.su.ui.click.component.input;

import miuki.su.MiukiClient;
import miuki.su.input.BindCaptureTask;
import miuki.su.ui.click.component.input.BindableInputComponent;
import miuki.su.unmap.Bendable;

public class BindableInputComponentSavingBindCaptureTask
extends BindCaptureTask {
    final BindableInputComponent owner;

    public BindableInputComponentSavingBindCaptureTask(BindableInputComponent bindableInputComponent, Bendable bendable) {
        super(bendable);
        this.owner = bindableInputComponent;
    }

    public void saveSettings() {
        MiukiClient.INSTANCE.saveAndStop();
    }

    @Override
    public void onCaptureComplete() {
        this.saveSettings();
    }
}
