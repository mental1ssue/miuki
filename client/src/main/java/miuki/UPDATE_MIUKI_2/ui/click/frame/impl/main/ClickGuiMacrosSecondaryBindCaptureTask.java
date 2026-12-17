package miuki.su.ui.click.frame.impl.main;

import miuki.su.MiukiClient;
import miuki.su.input.BindCaptureTask;
import miuki.su.ui.click.frame.impl.main.ClickGuiMacrosSettingsPanel;
import miuki.su.unmap.Bendable;

class ClickGuiMacrosSecondaryBindCaptureTask
extends BindCaptureTask {
    final ClickGuiMacrosSettingsPanel settingsPanel;

    ClickGuiMacrosSecondaryBindCaptureTask(ClickGuiMacrosSettingsPanel clickGuiMacrosSettingsPanel, Bendable bendable) {
        super(bendable);
        this.settingsPanel = clickGuiMacrosSettingsPanel;
    }


    private void completeCapture() {
        this.settingsPanel.setBindCaptureTask(null);
        if (this.settingsPanel.getMacro().hasValidBinding()) {
            this.settingsPanel.showFullSettings();
        } else {
            this.settingsPanel.updateViewVisibility();
        }
        MiukiClient.INSTANCE.saveAndStop();
    }

    @Override
    public void onCaptureComplete() {
        this.completeCapture();
    }
}
