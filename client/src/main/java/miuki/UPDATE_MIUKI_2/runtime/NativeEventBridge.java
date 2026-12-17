package miuki.su.runtime;

import miuki.su.MiukiClient;

public class NativeEventBridge {
    public static void reg(Class<?> eventClass, int eventId) {
    }

    public static void call(Object event) {
        if (MiukiClient.INSTANCE == null) {
            return;
        }
    }

}

