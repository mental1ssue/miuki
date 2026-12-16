package miuki.ui;

/** Small outline icons for the menu, drawn with GL lines so no textures are needed. */
public final class Icons {
    public static final int DOT = 0;
    public static final int EYE = 1;
    public static final int GEAR = 2;
    public static final int GRID = 3;
    public static final int SLIDERS = 4;

    private Icons() {
    }

    public static int forModule(String name) {
        return "ESP".equalsIgnoreCase(name) ? EYE : DOT;
    }

    /** s is the icon's half size in GUI pixels. */
    public static void draw(int type, float cx, float cy, float s, int argb) {
        switch (type) {
            case EYE:
                eye(cx, cy, s, argb);
                break;
            case GEAR:
                gear(cx, cy, s, argb);
                break;
            case GRID:
                grid(cx, cy, s, argb);
                break;
            case SLIDERS:
                sliders(cx, cy, s, argb);
                break;
            default:
                Gfx.circle(cx, cy, s * 0.35f, argb);
                break;
        }
    }

    private static void eye(float cx, float cy, float s, int argb) {
        int n = 10;
        float[] pts = new float[(n + 1) * 4];
        int k = 0;
        for (int i = 0; i <= n; i++) {
            float t = -1f + 2f * i / n;
            pts[k++] = cx + t * s * 1.25f;
            pts[k++] = cy - (1f - t * t) * s * 0.72f;
        }
        for (int i = n; i >= 0; i--) {
            float t = -1f + 2f * i / n;
            pts[k++] = cx + t * s * 1.25f;
            pts[k++] = cy + (1f - t * t) * s * 0.72f;
        }
        Gfx.polyline(pts, true, 1.15f, argb);
        Gfx.circle(cx, cy, s * 0.38f, argb);
    }

    private static void gear(float cx, float cy, float s, int argb) {
        float r = s * 0.62f;
        Gfx.ring(cx, cy, r, 1.2f, argb);
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4.0;
            float c = (float) Math.cos(a);
            float n = (float) Math.sin(a);
            Gfx.line(cx + c * r, cy + n * r, cx + c * (r + s * 0.36f), cy + n * (r + s * 0.36f), 1.7f, argb);
        }
        Gfx.circle(cx, cy, s * 0.2f, argb);
    }

    private static void grid(float cx, float cy, float s, int argb) {
        float side = s * 0.82f;
        float off = s * 0.1f;
        Gfx.roundRect(cx - off - side, cy - off - side, side, side, 1.2f, argb);
        Gfx.roundRect(cx + off, cy - off - side, side, side, 1.2f, argb);
        Gfx.roundRect(cx - off - side, cy + off, side, side, 1.2f, argb);
        Gfx.roundRect(cx + off, cy + off, side, side, 1.2f, argb);
    }

    private static void sliders(float cx, float cy, float s, int argb) {
        float[] ys = {-0.72f, 0f, 0.72f};
        float[] ks = {-0.35f, 0.4f, -0.05f};
        for (int i = 0; i < 3; i++) {
            float y = cy + ys[i] * s;
            Gfx.line(cx - s, y, cx + s, y, 1.1f, argb);
            Gfx.circle(cx + ks[i] * s, y, s * 0.3f, argb);
        }
    }
}
