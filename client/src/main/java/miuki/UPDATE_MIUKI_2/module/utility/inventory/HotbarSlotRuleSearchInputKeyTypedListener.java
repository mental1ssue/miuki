package miuki.su.module.utility.inventory;

import miuki.su.module.utility.inventory.HotbarSlotRuleItemPickerFrame;
import miuki.su.module.utility.inventory.HotbarSlotRuleItemSearchComponent;
import miuki.su.ui.click.component.GuiKeyTypedListener;

public class HotbarSlotRuleSearchInputKeyTypedListener
implements GuiKeyTypedListener {
    final HotbarSlotRuleItemPickerFrame pickerFrame;
    final HotbarSlotRuleItemSearchComponent searchComponent;

    public HotbarSlotRuleSearchInputKeyTypedListener(HotbarSlotRuleItemSearchComponent hotbarSlotRuleItemSearchComponent, HotbarSlotRuleItemPickerFrame hotbarSlotRuleItemPickerFrame) {
        this.searchComponent = hotbarSlotRuleItemSearchComponent;
        this.pickerFrame = hotbarSlotRuleItemPickerFrame;
    }

    @Override
    public void onKeyTyped(char c, int n) {
        this.pickerFrame.s(HotbarSlotRuleItemSearchComponent.g(this.searchComponent).isShowEditButton());
    }
}
