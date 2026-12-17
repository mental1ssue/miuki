package miuki.su.ui.click.component.value;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.value.SearchBlockListComponent;

public class SearchBlockListOpenClickListener
implements GuiClickListener {
    final SearchBlockListComponent component;

    @Override
    public void onPrimaryClick() {
        SearchBlockListComponent.openEditorCompat(this.component);
    }

    public SearchBlockListOpenClickListener(SearchBlockListComponent component) {
        this.component = component;
    }
}
