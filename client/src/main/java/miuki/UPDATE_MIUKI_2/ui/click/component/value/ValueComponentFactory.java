package miuki.su.ui.click.component.value;

import miuki.su.module.blatant.antibot.AntiBotBooleanValue;
import miuki.su.module.blatant.antibot.AntiBotModeValue;
import miuki.su.module.utility.inventory.HotbarSlotRuleEditorComponent;
import miuki.su.module.utility.inventory.HotbarSlotRuleValue;
import miuki.su.module.utility.inventory.cleaner.InventoryCleanerProfileValue;
import miuki.su.module.utility.inventory.cleaner.ui.InventoryCleanerProfileValueComponent;
import miuki.su.ui.click.component.DropdownSelectComponent;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.ui.click.component.input.BindValueRowComponent;
import miuki.su.unmap.ItemLimitData;
import miuki.su.value.BindValue;
import miuki.su.value.BooleanValue;
import miuki.su.value.ColorValue;
import miuki.su.value.EntityTargetFilterValue;
import miuki.su.value.ListValue;
import miuki.su.value.ModeValue;
import miuki.su.value.NumberValue;
import miuki.su.value.OptionalLimitEntry;
import miuki.su.value.RandomValue;
import miuki.su.value.SnapshotValueAccessor;
import miuki.su.value.StringMapValue;
import miuki.su.value.Value;
import miuki.su.value.ValueSnapshot;

public class ValueComponentFactory {
    public static GuiComponent createValueComponent(Value<?, ?> value, boolean snapshotEditor, ValueComponentMode componentMode) {
        GuiComponent component = value.getBoundComponent();
        if (value instanceof BooleanValue) {
            component = new BooleanToggleComponent((BooleanValue)value);
        } else if (value instanceof AntiBotModeValue) {
            component = new ColorValueDropdownComponent((AntiBotModeValue)value);
        } else if (value instanceof AntiBotBooleanValue) {
            component = new AntiBotBooleanValueOptionRow((AntiBotBooleanValue)value);
        } else if (value instanceof ModeValue) {
            component = new DropdownSelectComponent((ModeValue)value);
            if (componentMode == ValueComponentMode.STANDALONE) {
                ((DropdownSelectComponent)component).setHighlightedStyle(true);
            }
        } else if (value instanceof NumberValue) {
            component = new NumberSliderComponent((NumberValue)value);
        } else if (value instanceof RandomValue) {
            component = new RandomRangeSliderComponent((RandomValue)value);
        } else if (value instanceof ColorValue) {
            component = new ColorValueEditorComponent((ColorValue)value);
        } else if (value instanceof ListValue) {
            BooleanValue parentToggle;
            ListValueComponent listValueComponent = new ListValueComponent((ListValue)value);
            if (componentMode == ValueComponentMode.STANDALONE) {
                listValueComponent.setMode(ValueComponentMode.STANDALONE);
            }
            component = listValueComponent;
            ListValue listValue = (ListValue)value;
            if (listValue.getParent() instanceof BooleanValue && (parentToggle = (BooleanValue)listValue.getParent()).getTerminalDependentValue() != null && parentToggle.getTerminalDependentValue().equals(listValue)) {
                component = null;
            }
        } else if (value instanceof HotbarSlotRuleValue) {
            if (!snapshotEditor) {
                HotbarSlotRuleValue hotbarSlotRuleValue = (HotbarSlotRuleValue)value;
                if (hotbarSlotRuleValue.getEditor() != null) {
                    component = hotbarSlotRuleValue.getEditor();
                    component.setVisible(true);
                } else {
                    component = new HotbarSlotRuleEditorComponent(hotbarSlotRuleValue);
                }
            }
        } else if (value instanceof EntityTargetFilterValue) {
            component = snapshotEditor ? new EntityTargetFilterPopupComponent((EntityTargetFilterValue)value) : new EntityTargetFilterComponent((EntityTargetFilterValue)value);
        } else if (value instanceof StringMapValue) {
            component = new StringMapValueComponent((StringMapValue)value);
        } else if (value instanceof BindValue) {
            component = new BindValueRowComponent((BindValue)value);
        } else if (value instanceof InventoryCleanerProfileValue) {
            component = new InventoryCleanerProfileValueComponent((InventoryCleanerProfileValue)value);
        }
        return component;
    }


    public static GuiComponent createMainValueComponent(Value<?, ?> value) {
        return ValueComponentFactory.createValueComponent(value, false, ValueComponentMode.MAIN);
    }

    public static Value createSnapshotProxyValue(ValueSnapshot valueSnapshot) {
        Value sourceValue = valueSnapshot.getSourceValue();
        Value proxyValue = sourceValue.copyValueDefinition();
        proxyValue.setDefaultValue(sourceValue.getDefaultValue());
        proxyValue.setValue(valueSnapshot.getValue());
        proxyValue.setAccessor(new SnapshotValueAccessor(valueSnapshot, proxyValue));
        return proxyValue;
    }

    public static Object getComparableListEntryText(Object entry) {
        if (entry instanceof OptionalLimitEntry || entry instanceof ItemLimitData) {
            return entry.toString();
        }
        return null;
    }

    public static GuiComponent createMainValueComponent(Value<?, ?> value, boolean snapshotEditor) {
        return ValueComponentFactory.createValueComponent(value, snapshotEditor, ValueComponentMode.MAIN);
    }
}
