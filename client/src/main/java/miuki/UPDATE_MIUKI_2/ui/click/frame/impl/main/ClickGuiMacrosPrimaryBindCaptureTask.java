package miuki.su.ui.click.frame.impl.main;

import miuki.su.Vape;
import miuki.su.input.BindCaptureTask;
import miuki.su.ui.click.frame.impl.main.ClickGuiMacrosSettingsPanel;
import miuki.su.unmap.Bendable;

class ClickGuiMacrosPrimaryBindCaptureTask
extends BindCaptureTask {
    final ClickGuiMacrosSettingsPanel settingsPanel;

    private void completeCapture() {
        this.settingsPanel.setBindCaptureTask(null);
        Vape.INSTANCE.saveAndStop();
    }

    @Override
    public void onCaptureComplete() {
        this.completeCapture();
    }

    ClickGuiMacrosPrimaryBindCaptureTask(ClickGuiMacrosSettingsPanel clickGuiMacrosSettingsPanel, Bendable bendable) {
        super(bendable);
        this.settingsPanel = clickGuiMacrosSettingsPanel;
    }
}
