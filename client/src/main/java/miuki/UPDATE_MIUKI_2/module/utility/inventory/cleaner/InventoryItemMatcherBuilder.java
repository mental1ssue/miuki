package miuki.su.module.utility.inventory.cleaner;

import miuki.su.module.utility.inventory.cleaner.ClassInventoryItemMatcher;
import miuki.su.module.utility.inventory.cleaner.ClassInventoryItemMatcherBuilder;
import miuki.su.module.utility.inventory.cleaner.CompositeInventoryItemMatcher;
import miuki.su.module.utility.inventory.cleaner.InventoryItemMatcherBuilderBase;
import miuki.su.module.utility.inventory.cleaner.InventoryItemMatcherBuilderFoundation;
import miuki.su.module.utility.inventory.cleaner.StringInventoryItemMatcher;
import miuki.su.module.utility.inventory.cleaner.StringInventoryItemMatcherBuilder;

public class InventoryItemMatcherBuilder
extends InventoryItemMatcherBuilderBase<InventoryItemMatcherBuilder> {
    public InventoryItemMatcherBuilderFoundation composite() {
        return CompositeInventoryItemMatcher.builderFrom(this);
    }

    public StringInventoryItemMatcherBuilder stringMatcher() {
        return StringInventoryItemMatcher.builderFrom(this);
    }

    public ClassInventoryItemMatcherBuilder classMatcher() {
        return ClassInventoryItemMatcher.builderFrom(this);
    }
}
