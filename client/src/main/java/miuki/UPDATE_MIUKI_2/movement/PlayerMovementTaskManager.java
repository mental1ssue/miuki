package miuki.su.movement;

import miuki.su.MiukiClient;
import miuki.su.event.EventHandler;
import miuki.su.event.EventListener;
import miuki.su.event.EventPriority;
import miuki.su.event.impl.EventPreLocalPlayerTick;
import miuki.su.event.impl.EventPreTick;
import miuki.su.wrapper.impl.Minecraft;

public class PlayerMovementTaskManager
implements EventListener {
    private static String controlFlowMarker;
    public static PlayerMovementTaskManager INSTANCE;
    private PlayerMovementTask activeTask;

    private static RuntimeException propagateRuntimeException(RuntimeException exception) {
        return exception;
    }

    public static void setControlFlowMarker(String marker) {
        controlFlowMarker = marker;
    }

    public void cancel(PlayerMovementTask task) {
        if (this.activeTask != null && this.activeTask.equals(task)) {
            this.activeTask.setCompleted(true);
        }
    }

    private PlayerMovementTaskManager() {
        INSTANCE = this;
    }

    public boolean e$src$Z$17ayaq9() {
        return this.activeTask != null && !this.activeTask.isCompleted();
    }

    @EventHandler(priority=EventPriority.HIGH)
    public void onPreLocalPlayerTick(EventPreLocalPlayerTick event) {
        if (this.activeTask == null && Minecraft.thePlayer().isNotNull()) {
            return;
        }
        this.activeTask.updateCompletion();
        if (this.activeTask.isCompleted()) {
            if (this.activeTask.shouldRestoreInputOnCompletion()) {
                MovementInputHelper.restorePhysicalInput();
            } else {
                MovementInputHelper.releaseMovementKeys();
            }
            this.activeTask = null;
        }
    }

    public PlayerMovementTask getActiveTask() {
        return this.activeTask;
    }

    public static String getControlFlowMarker() {
        return controlFlowMarker;
    }

    @EventHandler
    public void onTick(EventPreTick eventPreTick) {
        if (this.activeTask != null && Minecraft.thePlayer().isNotNull()) {
            try {
                this.activeTask.applyMovementInput(eventPreTick);
            }
            catch (NullPointerException nullPointerException) {
                MiukiClient.logThrowable(nullPointerException);
            }
        }
    }

    public void submit(PlayerMovementTask task) {
        this.activeTask = task;
    }

    static {
        INSTANCE = new PlayerMovementTaskManager();
        PlayerMovementTaskManager.setControlFlowMarker(null);
    }
}
