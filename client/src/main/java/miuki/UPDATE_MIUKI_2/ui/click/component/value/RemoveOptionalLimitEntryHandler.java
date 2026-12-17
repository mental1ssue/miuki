package miuki.su.ui.click.component.value;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.value.ListValueOptionsPanel;
import miuki.su.value.OptionalLimitEntry;
import miuki.su.value.OptionalLimitValue;

class RemoveOptionalLimitEntryHandler
implements GuiClickListener {
    final ListValueOptionsPanel optionsPanel;
    final OptionalLimitEntry entry;

    @Override
    public void onPrimaryClick() {
        ((OptionalLimitValue)ListValueOptionsPanel.getListValueCompat(this.optionsPanel)).removeEntry(this.entry);
        ListValueOptionsPanel.getListValueCompat(this.optionsPanel).notifyChanged();
        this.optionsPanel.refreshEntries();
    }

    RemoveOptionalLimitEntryHandler(ListValueOptionsPanel listValueOptionsPanel, OptionalLimitEntry optionalLimitEntry) {
        this.optionsPanel = listValueOptionsPanel;
        this.entry = optionalLimitEntry;
    }
}
