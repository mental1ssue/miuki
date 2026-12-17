package miuki.su.event.impl;

import miuki.su.MiukiClient;
import miuki.su.config.ClientSettings;
import miuki.su.event.Event;
import miuki.su.event.EventListeners;
import miuki.su.input.KeyboardInput;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.utils.ThreadBoundExecutor;
import miuki.su.utils.render.shader.ShaderProgram;
import miuki.su.wrapper.impl.Minecraft;

public class EventTickBase
extends Event {
    private static final EventListeners EVENT_LISTENERS;
    private static GuiComponent[] obfuscationState;
    public static final ThreadBoundExecutor POST_TICK_EXECUTOR;
    public static final ThreadBoundExecutor PRE_TICK_EXECUTOR;

    public static void setTickObfuscationState(GuiComponent[] state) {
        obfuscationState = state;
    }

    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }

    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }

    static {
        PRE_TICK_EXECUTOR = new ThreadBoundExecutor();
        POST_TICK_EXECUTOR = new ThreadBoundExecutor();
        EventTickBase.setTickObfuscationState(null);
        EVENT_LISTENERS = new EventListeners();
    }

    private static Exception identityException(Exception exception) {
        return exception;
    }

    @Override
    public boolean fire() {
        try {
            if (MiukiClient.INSTANCE.isTickActionPending()) {
                miuki.su.module.none.ClientSettings.INSTANCE.openGui();
                MiukiClient.INSTANCE.setPendingTickAction(false);
            }
            if (Minecraft.theWorld().isNotNull()) {
                ClientSettings.pendingSanityReset = true;
            }
            if ((KeyboardInput.isKeyDown(163) || KeyboardInput.isKeyDown(162) || KeyboardInput.isKeyDown(161)) && KeyboardInput.isKeyDown(36) && this instanceof EventPostTick && Minecraft.currentScreen().isNull()) {
                MiukiClient.INSTANCE.getModManager().getMod(miuki.su.module.none.ClientSettings.class).toggle();
            }
            ShaderProgram.setCurrentProgramId(-1);
        }
        catch (Exception exception) {
            MiukiClient.logThrowable(exception);
        }
        return super.fire();
    }

    public static GuiComponent[] getTickObfuscationState() {
        return obfuscationState;
    }
}
