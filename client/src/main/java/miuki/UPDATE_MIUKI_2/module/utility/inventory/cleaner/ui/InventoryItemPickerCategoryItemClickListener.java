package miuki.su.module.utility.inventory.cleaner.ui;

import miuki.su.mapping.ItemMappingEntry;
import miuki.su.module.utility.inventory.cleaner.ui.InventoryItemPickerPanel;
import miuki.su.module.utility.inventory.cleaner.ui.ItemPickerSelection;
import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import java.awt.Point;

public class InventoryItemPickerCategoryItemClickListener
implements GuiMouseListener {
    final ItemMappingEntry mappingEntry;
    final InventoryItemPickerPanel panel;

    public InventoryItemPickerCategoryItemClickListener(InventoryItemPickerPanel inventoryItemPickerPanel, ItemMappingEntry itemMappingEntry) {
        this.panel = inventoryItemPickerPanel;
        this.mappingEntry = itemMappingEntry;
    }

    @Override
    public void g(Point point, MouseClickButton mouseClickButton) {
        InventoryItemPickerPanel.select(this.panel, ItemPickerSelection.ofRight(this.mappingEntry));
    }
}
