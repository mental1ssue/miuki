package miuki.su.ui.click.component.value;

import miuki.su.module.none.ClientSettings;
import miuki.su.ui.click.component.TextInputComponentBase;
import miuki.su.ui.click.component.value.StringMapValueComponent;

class StringMapKeyInputComponent
extends TextInputComponentBase {
    final StringMapValueComponent owner;

    @Override
    public void submit() {
        ClientSettings.activeComponent = StringMapValueComponent.getValueInputCompat(this.owner);
    }

    @Override
    public double x() {
        return 110.0;
    }

    @Override
    public double C() {
        return 18.0;
    }

    StringMapKeyInputComponent(StringMapValueComponent owner, String placeholder) {
        super(placeholder);
        this.owner = owner;
    }
}
