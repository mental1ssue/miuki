package miuki.su.ui.click.frame.impl.online;

import miuki.su.MiukiClient;
import miuki.su.friend.ui.UsernameEditorPanel;
import miuki.su.notification.NotificationType;
import miuki.su.ui.click.component.input.DebouncedTextInputComponent;
import miuki.su.ui.click.frame.impl.online.OnlineAccountSettingsPageComponent;

public class OnlineAccountSettingsTextInputComponent
extends DebouncedTextInputComponent {
    final OnlineAccountSettingsPageComponent settingsPage;

    private static void lambda$enterEvent$1(String string) {
        MiukiClient.INSTANCE.getNotificationManager().show("Username Change", string, NotificationType.WARNING, 5000L);
    }

    public OnlineAccountSettingsTextInputComponent(OnlineAccountSettingsPageComponent settingsPage, String text, long cooldownMillis) {
        super(text, cooldownMillis);
        this.settingsPage = settingsPage;
    }

    @Override
    public float getVerticalInset() {
        return 0.0f;
    }

    @Override
    public double x() {
        return 82.0;
    }

    @Override
    public float getLeftInset() {
        return 0.0f;
    }

    private void lambda$enterEvent$0(String string) {
        OnlineAccountSettingsPageComponent.H(this.settingsPage);
        MiukiClient.INSTANCE.getNotificationManager().show("Username Change", "Username changed to " + string, NotificationType.INFO, 5000L);
    }

    @Override
    public void handleSubmitCooldown() {
        MiukiClient.INSTANCE.getNotificationManager().show("Error", "You are on cooldown!", NotificationType.WARNING, 5000L);
    }

    @Override
    public void handleSubmitReady() {
        UsernameEditorPanel.submitNameChange(this.settingsPage.fe, this.getText(), this::lambda$enterEvent$0, OnlineAccountSettingsTextInputComponent::lambda$enterEvent$1);
    }

    @Override
    public double C() {
        return 12.0;
    }

    @Override
    public float getRightInset() {
        return super.getRightInset();
    }
}
