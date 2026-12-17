package miuki.su.ui.click.component.value;

import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.value.EntityTargetFilterComponent;
import miuki.su.ui.click.frame.FrameValueDropdownLayer;

public class EntityTargetFilterDropdownCloseHandler
implements GuiClickListener {
    final FrameValueDropdownLayer dropdownLayer;
    final EntityTargetFilterComponent targetFilterComponent;

    public EntityTargetFilterDropdownCloseHandler(FrameValueDropdownLayer dropdownLayer, EntityTargetFilterComponent targetFilterComponent) {
        this.dropdownLayer = dropdownLayer;
        this.targetFilterComponent = targetFilterComponent;
    }

    @Override
    public void onPrimaryClick() {
        this.targetFilterComponent.setExpanded(false);
    }
}
