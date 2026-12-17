package miuki.su.event.impl;

import miuki.su.MiukiClient;
import miuki.su.config.ClientSettings;
import miuki.su.config.Profile;
import miuki.su.event.EventListeners;
import miuki.su.manager.client.OnlineConnectionManager;
import miuki.su.module.Mod;
import miuki.su.wrapper.impl.ForgeVersion;
import miuki.su.wrapper.impl.KeyBinding;

public class EventMouseButton
extends EventKeyInputBase {
    public static int RIGHT_BUTTON;
    private static final EventListeners EVENT_LISTENERS;
    public static int LEFT_BUTTON;


    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }

    public EventMouseButton(int button, boolean down) {
        super(button, down);
    }

    public boolean isKeybinding(KeyBinding keyBinding) {
        int platformKeyCode = ClientSettings.getPlatformKeyCode(keyBinding);
        int mouseButtonCode = ForgeVersion.MC_1_16_5.d() ? platformKeyCode : 100 + platformKeyCode;
        return this.getKey() == mouseButtonCode;
    }

    static {
        LEFT_BUTTON = 0;
        RIGHT_BUTTON = 1;
        EVENT_LISTENERS = new EventListeners();
    }

    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }

    public int getButton() {
        return super.getKey();
    }

    @Override
    public boolean fire() {
        int inputCode = -100 + this.getButton();
        if (this.getButtonState()) {
            for (Profile profile : MiukiClient.INSTANCE.getProfilesManager().getProfiles()) {
                if (!profile.activateIfMatched(inputCode)) continue;
                return this.isCanceled();
            }
        }
        for (Mod mod : MiukiClient.INSTANCE.getModManager().collectMods()) {
            if (mod.getBind().getBoundInputs().isEmpty()) continue;
            mod.getBind().handleInput(inputCode, this.getButtonState());
        }
        OnlineConnectionManager.INSTANCE.getSettings().handleMouseButton(this);
        return super.fire();
    }

    public boolean getButtonState() {
        return super.isDown();
    }
}

