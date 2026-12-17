package miuki.su.ui.click.component;

import miuki.su.ui.click.component.OptionTextFormatter;
import miuki.su.unmap.ModeSelection;

public class ModeEntryTextFormatter<T extends ModeSelection>
implements OptionTextFormatter<T> {
    public static final OptionTextFormatter<ModeSelection> DEFAULT = new ModeEntryTextFormatter<ModeSelection>();


    public String formatValue(T value) {
        return value != null ? value.toString() : "";
    }

    @Override
    public String format(T value) {
        return this.formatValue(value);
    }
}
