package miuki.su.module.utility.inventory;

import miuki.su.config.ClientSettings;
import miuki.su.module.utility.AutoHotbar;
import miuki.su.wrapper.impl.Slot;
import java.util.Comparator;

public class BowSlotComparator
implements Comparator<Slot> {
    @Override
    public int compare(Slot first, Slot second) {
        return this.compareBowScore(first, second);
    }
    final AutoHotbar autoHotbar;

    public int compareBowScore(Slot first, Slot second) {
        return Double.compare(ClientSettings.getToolDamageScore(first.getStack()), ClientSettings.getToolDamageScore(second.getStack()));
    }

    public BowSlotComparator(AutoHotbar autoHotbar) {
        this.autoHotbar = autoHotbar;
    }
}
