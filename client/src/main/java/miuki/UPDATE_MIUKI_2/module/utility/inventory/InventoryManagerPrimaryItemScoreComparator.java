package miuki.su.module.utility.inventory;

import miuki.su.config.ClientSettings;
import miuki.su.module.utility.AutoHotbar;
import miuki.su.wrapper.impl.Slot;
import java.util.Comparator;

public class InventoryManagerPrimaryItemScoreComparator
implements Comparator<Slot> {
    @Override
    public int compare(Slot first, Slot second) {
        return this.comparePrimaryScore(first, second);
    }
    final AutoHotbar autoHotbar;

    public int comparePrimaryScore(Slot first, Slot second) {
        return Double.compare(ClientSettings.getWeaponDamageScore(first.getStack()), ClientSettings.getWeaponDamageScore(second.getStack()));
    }

    public InventoryManagerPrimaryItemScoreComparator(AutoHotbar autoHotbar) {
        this.autoHotbar = autoHotbar;
    }
}
