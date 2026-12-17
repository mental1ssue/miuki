package miuki.su.ui.click.frame.impl.online;

import miuki.su.MiukiClient;
import miuki.su.api.ApiResponse;
import miuki.su.api.ApiServices;
import miuki.su.manager.client.OnlineConnectionManager;
import miuki.su.module.none.ClientSettings;
import miuki.su.notification.NotificationType;
import miuki.su.ui.click.component.SpacerComponent;
import miuki.su.ui.click.component.WrappingTextLabelComponent;
import miuki.su.ui.click.component.input.DebouncedTextInputComponent;
import miuki.su.ui.click.component.layout.PaddedComponent;
import miuki.su.ui.click.frame.impl.online.OnlineAccountLinkCodeInputComponent;
import miuki.su.ui.click.frame.impl.online.OnlineConnectionSettingsPageComponent;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class OnlineAccountLinkCodePageComponent
extends OnlineConnectionSettingsPageComponent {
    private boolean q3 = false;
    private final WrappingTextLabelComponent qR;
    private final DebouncedTextInputComponent qk = new OnlineAccountLinkCodeInputComponent(this, "Username", 2000L);

    @Override
    public void s() {
    }

    static void r(OnlineAccountLinkCodePageComponent onlineAccountLinkCodePageComponent) {
        onlineAccountLinkCodePageComponent.W();
    }


    public OnlineAccountLinkCodePageComponent() {
        this.l$src$Lmiuki_su_ui_click_layout_ComponentLayout_$di1tij().M("wrap");
        this.h(new SpacerComponent(0.0, 10.0), new Object[0]);
        WrappingTextLabelComponent wrappingTextLabelComponent = new WrappingTextLabelComponent("Create profile", 0.9);
        wrappingTextLabelComponent.o(this.A());
        wrappingTextLabelComponent.Y(24.0);
        wrappingTextLabelComponent.setBold(true);
        wrappingTextLabelComponent.setTextColor(OnlineAccountLinkCodePageComponent.J.A);
        this.h(wrappingTextLabelComponent, new Object[0]);
        this.qk.getActionButton().setIconResource("newnext");
        this.qk.setBackgroundColor(OnlineAccountLinkCodePageComponent.J.t);
        this.qk.setTextColor(OnlineAccountLinkCodePageComponent.J.h);
        this.qk.setLeftInset(10.0f);
        this.qk.setRightInset(6.0f);
        this.h(this.qk, new Object[0]);
        this.qR = new WrappingTextLabelComponent("Create a profile to access Online features\n \nYour selected username will not be visible anywhere unless you share it privately, or publicly comment with it", 0.7);
        this.qR.o(this.A() - 20.0);
        this.qR.Y(40.0);
        this.qR.setTextColor(OnlineAccountLinkCodePageComponent.J.Z);
        this.qR.setBold(true);
        this.h(new PaddedComponent(10.0, 0.0, this.qR), new Object[0]);
    }

    private void lambda$inputOnEnter$1(ApiResponse apiResponse, Throwable throwable) {
        if (throwable != null) {
            this.M("Failed to register 1");
            MiukiClient.INSTANCE.getNotificationManager().show("Registration Error", "Something went wrong while registering. ", NotificationType.WARNING, 5000L);
        }
        this.q3 = false;
    }

    private ApiResponse lambda$inputOnEnter$0(String string, ApiResponse apiResponse) {
        if (apiResponse.isSuccessful()) {
            MiukiClient.INSTANCE.getAccountInfo().setUsername(string);
            MiukiClient.INSTANCE.getAccountInfo().getEntitlements().setRegistered(true);
            OnlineConnectionManager.INSTANCE.connect();
        } else {
            this.M("Registration Error:\n" + apiResponse.getError());
            MiukiClient.INSTANCE.getNotificationManager().show("Registration Error", apiResponse.getError(), NotificationType.WARNING, 5000L);
        }
        return apiResponse;
    }

    private ApiResponse lambda$inputOnEnter$2(Throwable throwable) {
        this.M("Failed to register 2");
        return null;
    }

    private void M(String string) {
        this.qR.setText(string);
        this.qR.setFontScale(0.7);
        this.qR.setBold(true);
    }

    private void W() {
        this.qk.clearFocus();
        if (!this.q3) {
            this.q3 = true;
            String string = this.qk.getText();
            if (string.isEmpty()) {
                this.q3 = false;
                return;
            }
            ApiServices.getInstance().registerOnlineAccount(string).thenApplyAsync(arg_0 -> this.lambda$inputOnEnter$0(string, arg_0), (Executor)ClientSettings.UI_EXECUTOR).whenCompleteAsync(this::lambda$inputOnEnter$1, (Executor)ClientSettings.UI_EXECUTOR).exceptionally(this::lambda$inputOnEnter$2);
        }
    }
}
