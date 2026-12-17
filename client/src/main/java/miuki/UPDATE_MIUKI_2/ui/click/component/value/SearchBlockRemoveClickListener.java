package miuki.su.ui.click.component.value;

import miuki.su.MiukiClient;
import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.value.SearchBlockListComponent;
import miuki.su.ui.unmap.SearchBlock;

public class SearchBlockRemoveClickListener
implements GuiClickListener {
    final SearchBlock searchBlock;
    final Runnable afterRemove;
    final SearchBlockListComponent owner;

    @Override
    public void onPrimaryClick() {
        MiukiClient.INSTANCE.getSearch().removeSearchBlock(this.searchBlock);
        this.afterRemove.run();
    }

    public SearchBlockRemoveClickListener(SearchBlockListComponent owner, SearchBlock searchBlock, Runnable afterRemove) {
        this.owner = owner;
        this.searchBlock = searchBlock;
        this.afterRemove = afterRemove;
    }
}
