package miuki.su.module.utility.inventory.cleaner.ui;

import miuki.su.event.EventHandler;
import miuki.su.event.EventListener;
import miuki.su.event.impl.ProfileChangeEvent;
import miuki.su.module.none.ClientSettings;
import miuki.su.module.utility.inventory.cleaner.ui.InventoryCleanerProfileValueComponent;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.ui.click.component.module.ModuleComponent;
import miuki.su.ui.click.frame.Frame;
import miuki.su.ui.click.frame.impl.ClientSettingsSearchFrame;
import miuki.su.ui.click.frame.impl.ModuleCategoryFrame;

public class InventoryCleanerProfileValueRefreshListener
implements EventListener {
    @EventHandler
    public void H(ProfileChangeEvent profileChangeEvent) {
        for (Frame frame : ClientSettings.mainStack.Y()) {
            if (!(frame instanceof ModuleCategoryFrame)) continue;
            ModuleCategoryFrame moduleCategoryFrame = (ModuleCategoryFrame)frame;
            for (GuiComponent guiComponent : moduleCategoryFrame.f()) {
                if (!(guiComponent instanceof ModuleComponent)) continue;
                ModuleComponent moduleComponent = (ModuleComponent)guiComponent;
                for (GuiComponent guiComponent2 : moduleComponent.getValueComponents()) {
                    if (!(guiComponent2 instanceof InventoryCleanerProfileValueComponent)) continue;
                    InventoryCleanerProfileValueComponent inventoryCleanerProfileValueComponent = (InventoryCleanerProfileValueComponent)guiComponent2;
                    inventoryCleanerProfileValueComponent.populate();
                }
            }
        }
        ClientSettings.getFrame(ClientSettingsSearchFrame.class).resetSearchAsync();
    }

}

