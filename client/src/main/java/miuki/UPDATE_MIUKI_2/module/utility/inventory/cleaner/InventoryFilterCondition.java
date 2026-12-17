package miuki.su.module.utility.inventory.cleaner;

import com.google.gson.JsonObject;
import miuki.su.module.utility.inventory.cleaner.InventoryFilterConditionType;
import miuki.su.wrapper.impl.ItemStack;
import org.jetbrains.annotations.Nullable;

public interface InventoryFilterCondition<T extends InventoryFilterCondition<?>>
extends Cloneable {
    @Nullable
    default public JsonObject toJson() {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("type", this.getType().name());
        return jsonObject;
    }

    public boolean matches(ItemStack itemStack);

    public InventoryFilterConditionType getType();

    public T copy();

    public static InventoryFilterCondition<?> fromJson(JsonObject jsonObject) {
        InventoryFilterConditionType type = InventoryFilterConditionType.valueOf(jsonObject.get("type").getAsString());
        return type.getJsonFactory().apply(jsonObject);
    }
}
