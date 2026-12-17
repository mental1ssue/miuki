package miuki.su.event.impl;

import miuki.su.MiukiClient;
import miuki.su.event.Event;
import miuki.su.event.EventListeners;
import miuki.su.module.none.ClientSettings;
import miuki.su.utils.render.GuiRenderPrimitives;
import miuki.su.wrapper.impl.ForgeVersion;
import miuki.su.wrapper.impl.GlStateManager;
import miuki.su.wrapper.impl.Minecraft;

public class EventRender2D
extends Event {
    private static final EventListeners EVENT_LISTENERS = new EventListeners();
    private static int displayHeight;
    private static int displayWidth;

    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }

    public static void create() {
        if (ForgeVersion.MC_1_17.d() && Minecraft.thePlayer().isNull()) {
            return;
        }
        displayWidth = Minecraft.J();
        displayHeight = Minecraft.h();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GuiRenderPrimitives.o(displayWidth, displayHeight);
        MiukiClient.INSTANCE.getModManager().getMod(ClientSettings.class).renderHudOverlay();
        EventRender2D eventRender2D = new EventRender2D();
        eventRender2D.fire();
        GuiRenderPrimitives.L(displayWidth, displayHeight);
    }


    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }

    public int getDisplayWidth() {
        return displayWidth;
    }

    public int getDisplayHeight() {
        return displayHeight;
    }
}

