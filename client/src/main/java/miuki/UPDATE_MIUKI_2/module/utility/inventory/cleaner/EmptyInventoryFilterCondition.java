package miuki.su.module.utility.inventory.cleaner;

import com.google.gson.JsonObject;
import miuki.su.module.utility.inventory.cleaner.InventoryFilterCondition;
import miuki.su.module.utility.inventory.cleaner.InventoryFilterConditionType;
import miuki.su.wrapper.impl.ItemStack;

public class EmptyInventoryFilterCondition
implements InventoryFilterCondition<EmptyInventoryFilterCondition> {
    @Override
    public EmptyInventoryFilterCondition copy() {
        return new EmptyInventoryFilterCondition();
    }
    @Override
    public JsonObject toJson() {
        return null;
    }

    @Override
    public InventoryFilterConditionType getType() {
        return null;
    }

    @Override
    public boolean matches(ItemStack itemStack) {
        return false;
    }

}
