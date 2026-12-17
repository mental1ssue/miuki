package miuki.su.ui.click.frame.impl.main;

import miuki.su.ui.click.component.GuiComponent;
import miuki.su.ui.click.frame.impl.main.ClickGuiMacrosSettingsPanel;
import miuki.su.utils.render.GuiRenderPrimitives;

class ClickGuiMacrosPreviewComponent
extends GuiComponent {
    @Override
    public void H() {
        GuiRenderPrimitives.C(this.G$src$D$1b2f02a(), this.n(), this.A(), 1.0, ClickGuiMacrosSettingsPanel.getBorderColor());
    }

    ClickGuiMacrosPreviewComponent(ClickGuiMacrosSettingsPanel clickGuiMacrosSettingsPanel) {
    }
}
