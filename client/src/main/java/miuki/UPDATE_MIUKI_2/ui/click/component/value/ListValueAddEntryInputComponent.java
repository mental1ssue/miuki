package miuki.su.ui.click.component.value;

import miuki.su.ui.click.component.value.ListValueEntryInputComponentBase;
import miuki.su.ui.click.component.value.ListValueOptionsPanel;
import miuki.su.value.ListValue;

public class ListValueAddEntryInputComponent
extends ListValueEntryInputComponentBase {
    final ListValueOptionsPanel optionsPanel;
    final ListValue listValue;

    @Override
    public void submit() {
        if (!this.hasNonBlankText()) {
            this.setText("");
            return;
        }
        String string = this.getText();
        this.listValue.createEntry(string, -1);
        this.listValue.notifyChanged();
        this.optionsPanel.refreshEntries();
        this.setText("");
    }


    public ListValueAddEntryInputComponent(ListValueOptionsPanel optionsPanel, boolean blockedList, String placeholder, ListValue listValue) {
        super(blockedList, placeholder);
        this.optionsPanel = optionsPanel;
        this.listValue = listValue;
    }
}
