package miuki.su.module.utility.inventory;

import miuki.su.module.utility.inventory.HotbarSlotRuleItemPickerFrame;
import miuki.su.ui.click.component.GuiClickListener;

class HotbarSlotRuleItemPickerHeaderCloseClickHandler
implements GuiClickListener {
    final HotbarSlotRuleItemPickerFrame pickerFrame;

    HotbarSlotRuleItemPickerHeaderCloseClickHandler(HotbarSlotRuleItemPickerFrame hotbarSlotRuleItemPickerFrame) {
        this.pickerFrame = hotbarSlotRuleItemPickerFrame;
    }

    @Override
    public void onPrimaryClick() {
        this.pickerFrame.commitSelection();
        this.pickerFrame.closePicker();
    }
}
