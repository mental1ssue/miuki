package miuki.su.ui.click.frame.impl;

import miuki.su.MiukiClient;
import miuki.su.manager.client.FriendManager;
import miuki.su.manager.client.OnlineConnectionManager;
import miuki.su.manager.client.OnlineSettings;
import miuki.su.notification.FriendNotificationSettings;
import miuki.su.ui.click.component.ColorDividerComponent;
import miuki.su.ui.click.component.DropdownSelectComponent;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.ui.click.component.InsetFilledSpacerComponent;
import miuki.su.ui.click.component.SpacerComponent;
import miuki.su.ui.click.component.input.BindValueRowComponent;
import miuki.su.ui.click.component.value.BooleanToggleComponent;
import miuki.su.ui.click.component.value.ColorValueEditorComponent;
import miuki.su.ui.click.frame.impl.ThemeComponentGroupKey;
import miuki.su.ui.theme.ThemeColors;
import java.util.LinkedHashMap;

public final class ThemeComponentGroupFactory {
    public static GuiComponent[] k(ThemeColors themeColors) {
        return new GuiComponent[]{new BooleanToggleComponent(OnlineConnectionManager.INSTANCE.getSettings().getAutoLogin()), new BooleanToggleComponent(OnlineConnectionManager.INSTANCE.getSettings().getShareServer()), new BooleanToggleComponent(OnlineConnectionManager.INSTANCE.getSettings().getShareUsername()), new BooleanToggleComponent(OnlineConnectionManager.INSTANCE.getSettings().getShareInventory()), new ColorDividerComponent(themeColors.i)};
    }

    private static Throwable a(Throwable throwable) {
        return throwable;
    }

    public static GuiComponent[] E(ThemeColors themeColors) {
        BindValueRowComponent bindValueRowComponent = new BindValueRowComponent("Ping Keybind", OnlineConnectionManager.INSTANCE.getSettings().getPingBind(), themeColors.Z);
        bindValueRowComponent.getBindInput().setActiveAlpha(20);
        return new GuiComponent[]{bindValueRowComponent};
    }

    public static LinkedHashMap<ThemeComponentGroupKey, GuiComponent[]> R(ThemeColors themeColors) {
        FriendManager friendManager = MiukiClient.INSTANCE.getFriendManager();
        LinkedHashMap<ThemeComponentGroupKey, GuiComponent[]> linkedHashMap = new LinkedHashMap<ThemeComponentGroupKey, GuiComponent[]>();
        linkedHashMap.put(new ThemeComponentGroupKey("Friend Settings", "newfriends"), new GuiComponent[]{new BooleanToggleComponent(friendManager.recolorVisuals), new ColorValueEditorComponent(friendManager.friendColor), new BooleanToggleComponent(friendManager.useFriends), new BooleanToggleComponent(friendManager.useAlias), new BooleanToggleComponent(friendManager.spoofAlias), new BindValueRowComponent(MiukiClient.INSTANCE.getClientSettings().addFriendBind), new InsetFilledSpacerComponent(90.0, 2.0, 0.5, 4.0, themeColors.l), new SpacerComponent(1.0, 2.0)});
        FriendNotificationSettings friendNotificationSettings = null;
        OnlineSettings onlineSettings = null;
        try {
            onlineSettings = OnlineConnectionManager.INSTANCE.getSettings();
            if (onlineSettings != null) {
                friendNotificationSettings = onlineSettings.getFriendNotificationSettings();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        if (friendNotificationSettings != null) {
            linkedHashMap.put(new ThemeComponentGroupKey("Notification Settings", null), new GuiComponent[]{new BooleanToggleComponent(friendNotificationSettings.general), new BooleanToggleComponent(friendNotificationSettings.friendRequests), new BooleanToggleComponent(friendNotificationSettings.chats), new BooleanToggleComponent(friendNotificationSettings.friendOnline), new BooleanToggleComponent(friendNotificationSettings.partyInvites), new BooleanToggleComponent(friendNotificationSettings.partyInviteAccepted)});
        }
        if (onlineSettings != null) {
            linkedHashMap.put(new ThemeComponentGroupKey("Party Settings", null), new GuiComponent[]{new DropdownSelectComponent(onlineSettings.getIndicatorColorMode()), new BooleanToggleComponent(onlineSettings.getPartyOverheadIndicator()), new BooleanToggleComponent(onlineSettings.getTargetIndicators()), new BooleanToggleComponent(onlineSettings.getSelfTargetIndicators())});
        }
        return linkedHashMap;
    }

    private ThemeComponentGroupFactory() {
    }
}
