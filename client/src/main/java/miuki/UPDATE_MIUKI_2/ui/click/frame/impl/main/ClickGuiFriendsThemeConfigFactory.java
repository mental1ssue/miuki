package miuki.su.ui.click.frame.impl.main;

import miuki.su.ui.click.component.GuiComponent;
import miuki.su.ui.click.component.PanelComponent;
import miuki.su.ui.click.frame.impl.ThemeComponentGroupFactory;
import miuki.su.ui.click.frame.impl.main.ClickGuiOverlaySpec;
import miuki.su.ui.click.frame.impl.main.ClickGuiOverlayTransitionMode;
import miuki.su.ui.theme.ThemeColors;

public final class ClickGuiFriendsThemeConfigFactory {
    private ClickGuiFriendsThemeConfigFactory() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static ClickGuiOverlaySpec createOverlay() {
        return ClickGuiOverlaySpec.builder().title("Vape Online Settings").sidecarIcon("settings").initializeContent(ClickGuiFriendsThemeConfigFactory::populate).transitionMode(ClickGuiOverlayTransitionMode.REPLACE).build();
    }

    private static void populate(PanelComponent panelComponent) {
        for (GuiComponent guiComponent : ThemeComponentGroupFactory.k(ThemeColors.J)) {
            guiComponent.setExplicitWidth(panelComponent.A() - 4.0);
            panelComponent.h(guiComponent, new Object[0]);
        }
    }
}

