package miuki.su.event.impl;

import miuki.su.MiukiClient;
import miuki.su.config.ClientSettings;
import miuki.su.config.Profile;
import miuki.su.event.EventBus;
import miuki.su.event.EventListeners;
import miuki.su.event.impl.EventKeyInputBase;
import miuki.su.input.KeyboardInput;
import miuki.su.manager.client.OnlineConnectionManager;
import miuki.su.module.Mod;
import miuki.su.wrapper.impl.KeyBinding;
import miuki.su.wrapper.impl.Minecraft;

public class EventKeyPress
extends EventKeyInputBase {
    private static final EventListeners EVENT_LISTENERS = new EventListeners();

    public EventKeyPress(int key, boolean down) {
        super(key, down);
    }

    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }

    @Override
    public boolean fire() {
        if (!miuki.su.module.none.ClientSettings.INSTANCE.isInputEnabled() && KeyboardInput.isKeyDown(9) && KeyboardInput.isKeyDown(114)) {
            boolean timingEnabled = EventBus.timingEnabled = !EventBus.timingEnabled;
        }
        if (!miuki.su.module.none.ClientSettings.INSTANCE.isInputEnabled() && this.getKey() != 27) {
            boolean handled = miuki.su.module.none.ClientSettings.INSTANCE.handleSearchShortcut(this);
            return handled;
        }
        if (this.getKey() > 0 && this.isDown() && Minecraft.currentScreen().getObject() == null) {
            for (Profile profile : MiukiClient.INSTANCE.getProfilesManager().getProfiles()) {
                if (!profile.activateIfMatched(this.getKey())) continue;
            }
        }
        for (Mod mod : MiukiClient.INSTANCE.getModManager().collectMods()) {
            mod.u(this);
        }
        OnlineConnectionManager.INSTANCE.getSettings().handleKeyPress(this);
        return super.fire();
    }

    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }

    public boolean isKeybinding(KeyBinding keyBinding) {
        return this.getKey() == ClientSettings.getPlatformKeyCode(keyBinding);
    }

}

