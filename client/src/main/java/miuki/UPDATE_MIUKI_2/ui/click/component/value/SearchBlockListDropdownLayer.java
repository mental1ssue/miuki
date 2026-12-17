package miuki.su.ui.click.component.value;

import miuki.su.MiukiClient;
import miuki.su.ui.click.component.value.FloatingValueDropdownLayer;
import miuki.su.ui.click.component.value.SearchBlockEditorComponent;
import miuki.su.ui.click.component.value.SearchBlockListAddInputComponent;
import miuki.su.ui.click.component.value.SearchBlockListComponent;
import miuki.su.ui.click.component.value.SearchBlockListDropdownCloseHandler;
import miuki.su.ui.click.component.value.SearchBlockRemoveHandler;
import miuki.su.ui.click.frame.impl.profile.PublicProfilesFrameHeaderActionComponent;
import miuki.su.ui.unmap.SearchBlock;

public class SearchBlockListDropdownLayer
extends FloatingValueDropdownLayer<SearchBlockListComponent> {
    public SearchBlockListDropdownLayer(SearchBlockListComponent searchBlockListComponent) {
        super(searchBlockListComponent);
        this.Y(new PublicProfilesFrameHeaderActionComponent(this, "allowedicon", searchBlockListComponent.getTitle()).Q(new SearchBlockListDropdownCloseHandler(this, searchBlockListComponent)));
        this.refreshContents();
    }

    @Override
    public void refreshContents() {
        this.removeMarkedChildren();
        SearchBlockListAddInputComponent searchBlockListAddInputComponent = new SearchBlockListAddInputComponent("Block name / ID");
        this.h(searchBlockListAddInputComponent, new Object[0]);
        for (SearchBlock searchBlock : MiukiClient.INSTANCE.getSearch().getSearchBlocks()) {
            SearchBlockEditorComponent searchBlockEditorComponent = new SearchBlockEditorComponent(searchBlock);
            searchBlockEditorComponent.setRemoveClickListener(new SearchBlockRemoveHandler(this, searchBlock));
            this.h(searchBlockEditorComponent, new Object[0]);
        }
    }
}
