package miuki.su.module.utility.inventory;

import miuki.su.module.utility.inventory.HotbarSlotRule;
import miuki.su.module.utility.inventory.HotbarSlotRuleItemPickerFrame;
import miuki.su.module.utility.inventory.HotbarSlotRuleSlotSelectorComponent;
import miuki.su.ui.click.component.GuiClickListener;

class HotbarSlotRuleSlotSelectClickHandler
implements GuiClickListener {
    final int slotIndex;
    final HotbarSlotRuleItemPickerFrame pickerFrame;
    final HotbarSlotRuleSlotSelectorComponent slotSelector;

    HotbarSlotRuleSlotSelectClickHandler(HotbarSlotRuleSlotSelectorComponent hotbarSlotRuleSlotSelectorComponent, HotbarSlotRuleItemPickerFrame hotbarSlotRuleItemPickerFrame, int slotIndex) {
        this.slotSelector = hotbarSlotRuleSlotSelectorComponent;
        this.pickerFrame = hotbarSlotRuleItemPickerFrame;
        this.slotIndex = slotIndex;
    }

    @Override
    public void onSecondaryClick() {
        this.pickerFrame.getGroupComponent().getRules().set(this.slotIndex, new HotbarSlotRule(0));
    }

    @Override
    public void onPrimaryClick() {
        this.pickerFrame.setSelectedSlot(this.slotIndex);
    }
}

