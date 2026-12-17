package miuki.su.module.utility.inventory;

import miuki.su.module.none.ClientSettings;
import miuki.su.module.utility.inventory.HotbarSlotRuleItemPickerFrame;
import miuki.su.module.utility.inventory.HotbarSlotRuleItemSearchComponent;
import miuki.su.ui.click.component.GuiClickListener;

public class HotbarSlotRuleItemPickerSearchCloseClickHandler
implements GuiClickListener {
    final HotbarSlotRuleItemSearchComponent searchComponent;

    @Override
    public void onPrimaryClick() {
        ClientSettings.getFrame(HotbarSlotRuleItemPickerFrame.class).commitSelection();
        ClientSettings.getFrame(HotbarSlotRuleItemPickerFrame.class).closePicker();
    }

    public HotbarSlotRuleItemPickerSearchCloseClickHandler(HotbarSlotRuleItemSearchComponent hotbarSlotRuleItemSearchComponent) {
        this.searchComponent = hotbarSlotRuleItemSearchComponent;
    }
}
