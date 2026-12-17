package miuki.su.ui.click.component.value;

import miuki.su.Vape;
import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.value.SearchBlockListDropdownLayer;
import miuki.su.ui.unmap.SearchBlock;

class SearchBlockRemoveHandler
implements GuiClickListener {
    final SearchBlock searchBlock;
    final SearchBlockListDropdownLayer dropdownLayer;

    @Override
    public void onPrimaryClick() {
        Vape.INSTANCE.getSearch().removeSearchBlock(this.searchBlock);
        this.dropdownLayer.refreshContents();
    }

    SearchBlockRemoveHandler(SearchBlockListDropdownLayer searchBlockListDropdownLayer, SearchBlock searchBlock) {
        this.dropdownLayer = searchBlockListDropdownLayer;
        this.searchBlock = searchBlock;
    }
}
