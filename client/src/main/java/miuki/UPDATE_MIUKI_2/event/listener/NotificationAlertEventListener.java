package miuki.su.event.listener;

import miuki.su.MiukiClient;
import miuki.su.event.EventHandler;
import miuki.su.event.EventListener;
import miuki.su.event.EventPriority;
import miuki.su.event.impl.EventPostRenderTick;
import miuki.su.notification.NotificationType;
import org.lwjgl.opengl.GL11;

public class NotificationAlertEventListener
implements EventListener {
    private boolean errorReported = false;
    private static int obfuscationState;

    public static void setObfuscationState(int state) {
        obfuscationState = state;
    }

    public static int getObfuscationState() {
        return obfuscationState;
    }

    public static int getObfuscationConstant() {
        int state = NotificationAlertEventListener.getObfuscationState();
        return 0;
    }


    static {
        NotificationAlertEventListener.setObfuscationState(77);
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onPostRenderTick(EventPostRenderTick eventPostRenderTick) {
        int errorCode;
        if (!this.errorReported && (errorCode = GL11.glGetError()) != 0) {
            MiukiClient.INSTANCE.getNotificationManager().show("GL Error " + errorCode, "Please contact support and report this error code", NotificationType.ALERT, 10000L);
            this.errorReported = true;
        }
    }
}

