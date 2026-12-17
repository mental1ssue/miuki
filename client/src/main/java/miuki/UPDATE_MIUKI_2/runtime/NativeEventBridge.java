package miuki.su.runtime;

import miuki.su.Vape;

public class NativeEventBridge {
    public static void reg(Class<?> eventClass, int eventId) {
    }

    public static void call(Object event) {
        if (Vape.INSTANCE == null) {
            return;
        }
    }

}

