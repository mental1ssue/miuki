package miuki.su.module.none.textgui;

import miuki.su.MiukiClient;
import miuki.su.module.Mod;
import miuki.su.module.none.TextGuiSettings;
import miuki.su.ui.font.SmoothFontRenderer;
import java.util.Comparator;

public class TextGuiModuleWidthComparator
implements Comparator<Mod> {
    @Override
    public int compare(Mod mod, Mod mod2) {
        SmoothFontRenderer smoothFontRenderer = MiukiClient.INSTANCE.getFontManager().Y();
        return Double.compare(smoothFontRenderer.N(mod2.getName() + mod2.getSuffixForMode(TextGuiSettings.INSTANCE.getSuffixModeIndex())), smoothFontRenderer.N(mod.getName() + mod.getSuffixForMode(TextGuiSettings.INSTANCE.getSuffixModeIndex())));
    }

    public TextGuiModuleWidthComparator() {
    }
}
