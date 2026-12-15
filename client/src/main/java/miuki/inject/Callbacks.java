package miuki.inject;

import miuki.Miuki;

/** Static entry points that the rewritten vanilla methods call. Never throws. */
public final class Callbacks {
    public static final String OWNER = "miuki/inject/Callbacks";
    private static float worldPartialTicks;

    private Callbacks() {
    }

    public static void tickPre() {
        try {
            Bootstrap.tick();
            NativeBridge.flushTransformLog();
            if (Bootstrap.isStarted()) {
                Miuki.onTick();
            }
        } catch (Throwable swallowed) {
            Log.swallowed(swallowed);
        }
    }

    public static void tickPost() {
    }

    public static void keyState(int key, boolean pressed) {
        try {
            if (pressed && Bootstrap.isStarted()) {
                Miuki.onKey(key);
            }
        } catch (Throwable swallowed) {
            Log.swallowed(swallowed);
        }
    }

    public static void guiKeyboardInput() {
        try {
            if (!Bootstrap.isStarted() || !org.lwjgl.input.Keyboard.getEventKeyState()) {
                return;
            }
            Miuki.onScreenKey(org.lwjgl.input.Keyboard.getEventKey());
        } catch (Throwable swallowed) {
            Log.swallowed(swallowed);
        }
    }

    public static void render2D() {
        try {
            if (Bootstrap.isStarted() && GameState.inGame()) {
                Miuki.onRender2D();
            }
        } catch (Throwable swallowed) {
            Log.swallowed(swallowed);
        }
    }

    public static void render3DPre(float partialTicks) {
        worldPartialTicks = partialTicks;
    }

    public static void render3DPost() {
        try {
            if (Bootstrap.isStarted() && GameState.inGame()) {
                Miuki.onRender3D(worldPartialTicks);
            }
        } catch (Throwable swallowed) {
            Log.swallowed(swallowed);
        }
    }
}
