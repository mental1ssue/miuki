package miuki.su.module.utility.inventory.cleaner;

import miuki.su.module.utility.inventory.cleaner.InventoryFilterConditionGroup;
import miuki.su.unmap.INamed;
import miuki.su.wrapper.impl.ItemStack;
import java.util.List;
import org.jetbrains.annotations.UnmodifiableView;

public interface InventoryFilterPresetData
extends INamed {
    public @UnmodifiableView List<InventoryFilterConditionGroup> getConditionGroups();

    public boolean matches(ItemStack itemStack);

    @Override
    public String getName();
}
