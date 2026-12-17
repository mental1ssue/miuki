package miuki.su.ui.click.component.value;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.value.SearchBlockListComponent;
import miuki.su.ui.click.component.value.SearchBlockListDropdownLayer;

class SearchBlockListDropdownCloseHandler
implements GuiClickListener {
    final SearchBlockListDropdownLayer dropdownLayer;
    final SearchBlockListComponent component;

    SearchBlockListDropdownCloseHandler(SearchBlockListDropdownLayer searchBlockListDropdownLayer, SearchBlockListComponent searchBlockListComponent) {
        this.dropdownLayer = searchBlockListDropdownLayer;
        this.component = searchBlockListComponent;
    }

    @Override
    public void onPrimaryClick() {
        this.component.setExpanded(false);
    }
}
