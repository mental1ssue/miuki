package miuki.su.ui.click.component.module;

import miuki.su.module.none.ClientSettings;
import miuki.su.ui.click.MousePosition;
import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.module.ModuleComponent;
import miuki.su.utils.render.RenderUtils;

class ModuleComponentDragStartClickHandler
implements GuiClickListener {
    final ModuleComponent owner;

    ModuleComponentDragStartClickHandler(ModuleComponent owner) {
        this.owner = owner;
    }

    @Override
    public void onPrimaryClick() {
        MousePosition mousePosition = RenderUtils.h();
        this.owner.setLastDragMouseY(mousePosition.H);
        this.owner.setDragStartY(this.owner.double_n());
        this.owner.setDragging(true);
        ClientSettings.activeComponent = this.owner;
    }
}
