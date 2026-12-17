package miuki.su.module.utility.inventory.cleaner;

import miuki.su.module.utility.inventory.cleaner.InventoryItemCategoryBuilder;
import miuki.su.module.utility.inventory.cleaner.MatcherBackedInventoryItemCategoryBuilder;
import miuki.su.module.utility.inventory.cleaner.StackSizeInventoryItemCategoryBuilder;

public class DefaultInventoryItemCategoryBuilder
extends InventoryItemCategoryBuilder {
    public StackSizeInventoryItemCategoryBuilder stackSize() {
        return new StackSizeInventoryItemCategoryBuilder();
    }

    public MatcherBackedInventoryItemCategoryBuilder matcherBacked() {
        return new MatcherBackedInventoryItemCategoryBuilder();
    }
}
