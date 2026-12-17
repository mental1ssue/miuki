package miuki.su.ui.font;

import miuki.su.ui.font.FontFamily;
import miuki.su.ui.font.FontOption;

public class NotoFontOption
extends FontOption {
    public NotoFontOption(String string) {
        super(string);
    }

    @Override
    public FontFamily b() {
        return FontFamily.NOTO;
    }
}

