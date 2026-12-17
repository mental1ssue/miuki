package miuki.su.ui.click.component.value;

import miuki.su.MiukiClient;
import miuki.su.ui.click.component.DropdownSelectComponent;
import miuki.su.ui.font.FontOption;
import miuki.su.value.ModeValue;

public final class PublicProfileModeDropdownComponent
extends DropdownSelectComponent<FontOption> {
    public PublicProfileModeDropdownComponent(ModeValue modeValue) {
        super(modeValue);
    }

    @Override
    public void onSelectionChanged() {
        MiukiClient.INSTANCE.getFontSelector().N(this.getSelectedValue());
    }
}
