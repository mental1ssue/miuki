package miuki.su.ui.click.component.value;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.value.ListValueComponent;
import miuki.su.ui.click.component.value.ListValueDropdownLayer;

public class ListValueDropdownCloseClickHandler
implements GuiClickListener {
    final ListValueComponent component;
    final ListValueDropdownLayer dropdownLayer;

    public ListValueDropdownCloseClickHandler(ListValueDropdownLayer listValueDropdownLayer, ListValueComponent listValueComponent) {
        this.dropdownLayer = listValueDropdownLayer;
        this.component = listValueComponent;
    }

    @Override
    public void onPrimaryClick() {
        this.component.setExpanded(false);
    }
}
