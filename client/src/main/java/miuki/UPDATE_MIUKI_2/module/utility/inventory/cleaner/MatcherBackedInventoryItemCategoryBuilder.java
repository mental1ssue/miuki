package miuki.su.module.utility.inventory.cleaner;

import miuki.su.module.utility.inventory.cleaner.InventoryItemCategoryBuilder;
import miuki.su.module.utility.inventory.cleaner.MatcherBackedInventoryItemCategory;

public class MatcherBackedInventoryItemCategoryBuilder
extends InventoryItemCategoryBuilder<MatcherBackedInventoryItemCategoryBuilder> {
    public MatcherBackedInventoryItemCategory build() {
        return new MatcherBackedInventoryItemCategory(this);
    }
}

