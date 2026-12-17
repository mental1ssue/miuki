package miuki.su.module.utility.inventory.cleaner;

import miuki.su.module.utility.inventory.cleaner.AbstractInventoryItemMatcher;
import miuki.su.module.utility.inventory.cleaner.InventoryItemMatcher;
import miuki.su.module.utility.inventory.cleaner.InventoryItemMatcherBuilder;
import miuki.su.module.utility.inventory.cleaner.InventoryItemMatcherBuilderBase;
import miuki.su.module.utility.inventory.cleaner.InventoryItemMatcherGroup;
import miuki.su.wrapper.impl.Item;
import miuki.su.wrapper.impl.ItemStack;

public class EmptySlotInventoryItemMatcher
extends AbstractInventoryItemMatcher {
    public static final EmptySlotInventoryItemMatcher EMPTY_SLOT = new EmptySlotInventoryItemMatcher();


    EmptySlotInventoryItemMatcher() {
        super((InventoryItemMatcherBuilderBase<?>)((InventoryItemMatcherBuilder)((InventoryItemMatcherBuilder)InventoryItemMatcher.builder().withName("Hand")).withDescription("No item")).withGroup(InventoryItemMatcherGroup.HIDDEN));
    }

    @Override
    public boolean matches(ItemStack itemStack, Item item) {
        return itemStack == null || itemStack.isNull() || item == null || item.isNull();
    }
}

