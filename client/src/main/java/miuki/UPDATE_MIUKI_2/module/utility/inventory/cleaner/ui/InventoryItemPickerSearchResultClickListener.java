package miuki.su.module.utility.inventory.cleaner.ui;

import miuki.su.mapping.ItemMappingEntry;
import miuki.su.module.none.ClientSettings;
import miuki.su.module.utility.inventory.cleaner.ui.InventoryItemPickerPanel;
import miuki.su.module.utility.inventory.cleaner.ui.ItemPickerSelection;
import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import java.awt.Point;

public class InventoryItemPickerSearchResultClickListener
implements GuiMouseListener {
    final InventoryItemPickerPanel panel;
    final ItemMappingEntry mappingEntry;

    private void selectItem(ItemMappingEntry itemMappingEntry) {
        InventoryItemPickerPanel.select(this.panel, ItemPickerSelection.ofRight(itemMappingEntry));
        InventoryItemPickerPanel.getSelectedItemIds(this.panel).remove(itemMappingEntry.getResourceKey());
        this.panel.showSearchView();
    }

    @Override
    public void g(Point point, MouseClickButton mouseClickButton) {
        ClientSettings.UI_EXECUTOR.execute(() -> this.selectItem(this.mappingEntry));
    }

    public InventoryItemPickerSearchResultClickListener(InventoryItemPickerPanel inventoryItemPickerPanel, ItemMappingEntry itemMappingEntry) {
        this.panel = inventoryItemPickerPanel;
        this.mappingEntry = itemMappingEntry;
    }
}

