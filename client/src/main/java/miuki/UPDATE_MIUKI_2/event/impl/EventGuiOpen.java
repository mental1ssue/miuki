package miuki.su.event.impl;

import miuki.su.MiukiClient;
import miuki.su.config.ClientSettings;
import miuki.su.event.Event;
import miuki.su.event.EventListeners;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.module.render.hud.HudModule;
import miuki.su.wrapper.impl.GuiScreen;

public class EventGuiOpen
extends Event {
    private GuiScreen guiScreen;
    private static final EventListeners EVENT_LISTENERS = new EventListeners();

    @Override
    public boolean fire() {
        if (ClientSettings.pendingSanityReset && MiukiClient.INSTANCE.getClientSettings().sanityCheck.getEffectiveValue().booleanValue()) {
            ClientSettings.pendingSanityReset = false;
            boolean modulesDisabled = false;
            if (this.guiScreen.isInstance(MappedClasses.u5) || this.guiScreen.isInstance(MappedClasses.D6) || this.guiScreen.isInstance(MappedClasses.F_)) {
                for (Mod mod : MiukiClient.INSTANCE.getModManager().collectMods()) {
                    if (mod instanceof HudModule || mod.getCategory() == Category.NONE || !mod.isEnabled()) continue;
                    mod.setEnabled(false);
                    modulesDisabled = true;
                }
            }
            if (modulesDisabled) {
                MiukiClient.INSTANCE.getNotificationManager().showInfo("Sanity Check", "All modules have been disabled!", 5000L);
            }
        }
        return super.fire();
    }

    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }


    public GuiScreen getGuiScreen() {
        return this.guiScreen;
    }

    public Object getGuiScreenObject() {
        return this.guiScreen.getObject();
    }

    public EventGuiOpen(Object guiScreenHandle) {
        this.guiScreen = new GuiScreen(guiScreenHandle);
    }

    public void setGuiScreen(GuiScreen guiScreen) {
        this.guiScreen = guiScreen;
    }

    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }
}

