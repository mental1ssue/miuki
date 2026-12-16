package miuki.ui;

import java.awt.Color;

/** Everything about how the menu looks. All of it is editable from the Settings panel. */
public final class Theme {
    public static final float DEF_HUE = 0.76f;
    public static final float DEF_SAT = 0.62f;
    public static final float DEF_VIB = 0.95f;

    public static float hue = DEF_HUE;
    public static float saturation = DEF_SAT;
    public static float vibrance = DEF_VIB;
    public static float opacity = 0.94f;
    public static float radius = 6f;
    public static boolean rainbow = false;
    public static boolean glow = false;
    public static boolean dim = true;
    public static boolean watermark = true;
    public static boolean saveOnClose = true;
    public static int guiKey = org.lwjgl.input.Keyboard.KEY_RSHIFT;

    private Theme() {
    }

    public static void resetColor() {
        hue = DEF_HUE;
        saturation = DEF_SAT;
        vibrance = DEF_VIB;
    }

    private static float liveHue() {
        if (!rainbow) {
            return hue;
        }
        return (hue + (System.currentTimeMillis() % 12000L) / 12000f) % 1f;
    }

    /** Main accent colour, opaque RGB. */
    public static int accent() {
        return Color.HSBtoRGB(liveHue(), saturation, vibrance) & 0xFFFFFF;
    }

    /** Second accent used for gradients. */
    public static int accent2() {
        return Color.HSBtoRGB((liveHue() + 0.09f) % 1f, saturation, Math.min(1f, vibrance)) & 0xFFFFFF;
    }

    public static int accentDark() {
        return Color.HSBtoRGB(liveHue(), Math.min(1f, saturation + 0.1f), vibrance * 0.55f) & 0xFFFFFF;
    }

    public static int argb(int rgb, float alpha) {
        int a = (int) (Math.max(0f, Math.min(1f, alpha)) * 255f + 0.5f);
        return (a << 24) | (rgb & 0xFFFFFF);
    }

    public static int mix(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (r << 16) | (g << 8) | bl;
    }

    /** Panel background: neutral near black with a trace of the accent. */
    public static int panel() {
        return mix(0x1B1B1D, accent(), 0.02f);
    }

    public static int panelLight() {
        return mix(0x2C2C2F, accent(), 0.03f);
    }

    // neutral palette of the dropdown-style menu
    public static final int HEADER = 0x252527;
    public static final int LIST_BG = 0x1D1D1F;
    public static final int INSET = 0x161618;
    public static final int ROW_HOVER = 0x38383B;
    public static final int CIRCLE = 0x39393C;
    public static final int CIRCLE_HOVER = 0x47474B;
    public static final int ICON = 0xD4D4D8;
    public static final int TRACK = 0x3A3A3E;

    public static final int TEXT = 0xE6E6EA;
    public static final int TEXT_DIM = 0xA2A2A9;
}
