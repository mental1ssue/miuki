package miuki.module;

import miuki.setting.Setting;
import miuki.ui.Gfx;
import miuki.ui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import java.util.List;

/** Tracers: a line from the crosshair (or the bottom of the screen) to every target. */
public final class TracersModule extends TargetModule {
    private static final String[] COLOR_MODES = {"Custom", "Distance", "Health", "Rainbow", "Theme"};
    private static final String[] ORIGINS = {"Crosshair", "Bottom"};
    private static final String[] TARGETS = {"Feet", "Body", "Head"};

    public final Setting.Mode origin = add(new Setting.Mode("Origin", 0, ORIGINS));
    public final Setting.Mode target = add(new Setting.Mode("Target", 1, TARGETS));
    public final Setting.Mode colorMode = add(new Setting.Mode("Color mode", 1, COLOR_MODES));
    public final Setting.Color color = add(new Setting.Color("Color", 0.76f, 0.62f, 1f));
    public final Setting.Num lineWidth = add(new Setting.Num("Line width", 1.0, 0.5, 4.0, 0.1, "px"));
    public final Setting.Num opacity = add(new Setting.Num("Opacity", 0.85, 0.1, 1.0, 0.05, ""));
    public final Setting.Bool behind = add(new Setting.Bool("Behind you", true));
    public final Setting.Bool distanceFade = add(new Setting.Bool("Distance fade", true));

    private final double[] rel = new double[3];
    private final float[] scr = new float[3];

    public TracersModule() {
        super("Tracers", "Lines pointing at entities", false);
        color.showWhen(() -> colorMode.is("Custom"));
    }

    @Override
    @SuppressWarnings("unchecked")
    public void onRender2D() {
        Minecraft mc = Minecraft.getMinecraft();
        if (!Projection.valid || mc.theWorld == null || mc.thePlayer == null) {
            return;
        }
        float pt = Projection.partial;
        Entity view = mc.getRenderViewEntity() == null ? mc.thePlayer : mc.getRenderViewEntity();
        float w = Projection.width;
        float h = Projection.height;
        float cx = w / 2f;
        float cy = h / 2f;
        float ox = cx;
        float oy = origin.is("Bottom") ? h : cy;
        long now = System.currentTimeMillis();

        List<Entity> all = mc.theWorld.loadedEntityList;
        boolean began = false;
        for (int i = 0; i < all.size(); i++) {
            Entity e = all.get(i);
            if (e == null || e == view || e == mc.thePlayer || !accepts(e)) {
                continue;
            }
            Projection.relative(e, pt, rel);
            double dist = Math.sqrt(rel[0] * rel[0] + rel[1] * rel[1] + rel[2] * rel[2]);
            if (dist > range.value) {
                continue;
            }
            double dy = target.is("Feet") ? 0.0 : target.is("Head") ? e.height : e.height * 0.5;
            Projection.project(rel[0], rel[1] + dy, rel[2], scr);

            float ex = scr[0];
            float ey = scr[1];
            float alpha = (float) opacity.value;
            if (scr[2] < 0.5f) {
                if (!behind.value) {
                    continue;
                }
                // behind the camera: stop at the screen edge, pointing the way to turn
                float dx = scr[0];
                float dyy = scr[1];
                float len = (float) Math.sqrt(dx * dx + dyy * dyy);
                if (len < 1e-4f) {
                    dx = 0f;
                    dyy = 1f;
                } else {
                    dx /= len;
                    dyy /= len;
                }
                float margin = 14f;
                float tx = Math.abs(dx) < 1e-4f ? Float.MAX_VALUE : (cx - margin) / Math.abs(dx);
                float ty = Math.abs(dyy) < 1e-4f ? Float.MAX_VALUE : (cy - margin) / Math.abs(dyy);
                float k = Math.min(tx, ty);
                ex = cx + dx * k;
                ey = cy + dyy * k;
                alpha *= 0.6f;
            }
            if (distanceFade.value) {
                alpha *= (float) Math.max(0.25, 1.0 - Math.pow(dist / range.value, 3.0) * 0.75);
            }
            if (!began) {
                Gfx.fade = 1f;
                Gfx.begin2D();
                began = true;
            }
            int rgb = colorFor((EntityLivingBase) e, dist, now, i);
            Gfx.line(ox, oy, ex, ey, (float) lineWidth.value, Theme.argb(rgb, alpha));
        }
        if (began) {
            Gfx.end2D();
        }
    }

    private int colorFor(EntityLivingBase e, double dist, long now, int index) {
        switch (colorMode.index) {
            case 0:
                return color.rgb();
            case 1: {
                float k = (float) Math.max(0.0, Math.min(1.0, dist / range.value));
                return java.awt.Color.HSBtoRGB((1f - k) * 0.34f, 0.85f, 1f) & 0xFFFFFF;
            }
            case 2:
                return java.awt.Color.HSBtoRGB(health01(e) * 0.34f, 0.85f, 1f) & 0xFFFFFF;
            case 3: {
                float hue = (float) ((now / 1000.0 * 0.18 + index * 0.03) % 1.0);
                return java.awt.Color.HSBtoRGB(hue, 0.75f, 1f) & 0xFFFFFF;
            }
            default:
                return Theme.accent();
        }
    }
}
