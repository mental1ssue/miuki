package miuki.su.ui.click.component.value;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.value.ListValueOptionsPanel;
import miuki.su.unmap.ItemLimitData;
import miuki.su.value.LimitValue;

public class RemoveLimitValueEntryHandler
implements GuiClickListener {
    final ItemLimitData entry;
    final ListValueOptionsPanel optionsPanel;

    public RemoveLimitValueEntryHandler(ListValueOptionsPanel listValueOptionsPanel, ItemLimitData itemLimitData) {
        this.optionsPanel = listValueOptionsPanel;
        this.entry = itemLimitData;
    }

    @Override
    public void onPrimaryClick() {
        ((LimitValue)ListValueOptionsPanel.getListValueCompat(this.optionsPanel)).removeEntry(this.entry);
        ListValueOptionsPanel.getListValueCompat(this.optionsPanel).notifyChanged();
        this.optionsPanel.refreshEntries();
    }
}
