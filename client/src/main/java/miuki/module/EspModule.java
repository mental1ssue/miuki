package miuki.module;

import miuki.setting.Setting;
import miuki.ui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAmbientCreature;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;
import org.lwjgl.opengl.GL11;

import java.util.List;

/**
 * ESP: draws a shape around entities. Shape, colours and effects are all settings.
 * Everything is drawn in the world pass, so it follows the camera exactly.
 */
public final class EspModule extends Module {
    private static final String[] SHAPES = {"Box 3D", "Box 2D", "Corners", "Ring", "Cylinder"};
    private static final String[] COLOR_MODES = {"Custom", "Gradient", "Rainbow", "Health", "Theme"};

    // targets
    public final Setting.Bool players = add(new Setting.Bool("Players", true));
    public final Setting.Bool mobs = add(new Setting.Bool("Mobs", false));
    public final Setting.Bool animals = add(new Setting.Bool("Animals", false));
    public final Setting.Bool invisibles = add(new Setting.Bool("Invisibles", true));
    public final Setting.Num range = add(new Setting.Num("Range", 96, 8, 256, 1, "m"));
    public final Setting.Bool throughWalls = add(new Setting.Bool("Through walls", true));

    // shape
    public final Setting.Mode shape = add(new Setting.Mode("Shape", 0, SHAPES));

    // colour
    public final Setting.Mode colorMode = add(new Setting.Mode("Color mode", 1, COLOR_MODES));
    public final Setting.Color color = add(new Setting.Color("Color", 0.76f, 0.62f, 1f));
    public final Setting.Color color2 = add(new Setting.Color("Second color", 0.52f, 0.70f, 1f));
    public final Setting.Num colorSpeed = add(new Setting.Num("Color speed", 1.0, 0.1, 4.0, 0.1, "x"));

    // effects
    public final Setting.Bool outline = add(new Setting.Bool("Outline", true));
    public final Setting.Num lineWidth = add(new Setting.Num("Line width", 1.6, 0.5, 5.0, 0.1, "px"));
    public final Setting.Bool fill = add(new Setting.Bool("Fill", true));
    public final Setting.Num fillOpacity = add(new Setting.Num("Fill opacity", 0.22, 0.02, 0.8, 0.01, ""));
    public final Setting.Bool fadeFill = add(new Setting.Bool("Fade fill", true));
    public final Setting.Bool glow = add(new Setting.Bool("Glow", true));
    public final Setting.Num glowSize = add(new Setting.Num("Glow size", 1.0, 0.3, 2.5, 0.1, "x"));
    public final Setting.Bool pulse = add(new Setting.Bool("Pulse", false));
    public final Setting.Num pulseSpeed = add(new Setting.Num("Pulse speed", 1.0, 0.2, 4.0, 0.1, "x"));
    public final Setting.Bool healthBar = add(new Setting.Bool("Health bar", true));
    public final Setting.Bool distanceFade = add(new Setting.Bool("Distance fade", true));

    public EspModule() {
        super("ESP", "Draws shapes around entities", true);
        color2.showWhen(() -> colorMode.is("Gradient"));
        color.showWhen(() -> colorMode.is("Custom") || colorMode.is("Gradient"));
        colorSpeed.showWhen(() -> colorMode.is("Rainbow") || colorMode.is("Gradient"));
        lineWidth.showWhen(() -> outline.value);
        fillOpacity.showWhen(() -> fill.value);
        fadeFill.showWhen(() -> fill.value);
        glowSize.showWhen(() -> glow.value);
        pulseSpeed.showWhen(() -> pulse.value);
    }

    // ------------------------------------------------------------------ main

    @Override
    @SuppressWarnings("unchecked")
    public void onRender3D(float pt) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null || mc.thePlayer == null) {
            return;
        }
        Entity view = mc.getRenderViewEntity();
        if (view == null) {
            view = mc.thePlayer;
        }
        double cx = view.lastTickPosX + (view.posX - view.lastTickPosX) * pt;
        double cy = view.lastTickPosY + (view.posY - view.lastTickPosY) * pt;
        double cz = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * pt;
        float viewYaw = mc.getRenderManager().playerViewY;

        List<Entity> all = mc.theWorld.loadedEntityList;
        boolean prepared = false;
        long now = System.currentTimeMillis();
        double maxDist = range.value;

        for (int i = 0; i < all.size(); i++) {
            Entity e = all.get(i);
            if (e == null || e == view || e == mc.thePlayer || !accepts(e)) {
                continue;
            }
            double ix = e.lastTickPosX + (e.posX - e.lastTickPosX) * pt - cx;
            double iy = e.lastTickPosY + (e.posY - e.lastTickPosY) * pt - cy;
            double iz = e.lastTickPosZ + (e.posZ - e.lastTickPosZ) * pt - cz;
            double dist = Math.sqrt(ix * ix + iy * iy + iz * iz);
            if (dist > maxDist) {
                continue;
            }
            if (!prepared) {
                prepare();
                prepared = true;
            }
            EntityLivingBase living = (EntityLivingBase) e;
            float alpha = 1f;
            if (distanceFade.value) {
                alpha *= (float) Math.max(0.25, 1.0 - Math.pow(dist / maxDist, 3.0) * 0.75);
            }
            if (pulse.value) {
                alpha *= 0.65f + 0.35f * (float) Math.sin(now / 1000.0 * 3.2 * pulseSpeed.value + i);
            }
            float hp = living.getMaxHealth() <= 0f ? 1f
                    : Math.max(0f, Math.min(1f, living.getHealth() / living.getMaxHealth()));
            int bottom = colorFor(false, hp, now, i);
            int top = colorFor(true, hp, now, i);

            float w = Math.max(0.25f, e.width / 2f);
            float h = Math.max(0.4f, e.height);

            GL11.glPushMatrix();
            GL11.glTranslated(ix, iy, iz);
            boolean billboard = shape.is("Box 2D") || shape.is("Corners");
            if (billboard) {
                GL11.glRotatef(-viewYaw, 0f, 1f, 0f);
            }
            drawShape(w, h, bottom, top, alpha);
            if (healthBar.value) {
                if (!billboard) {
                    GL11.glRotatef(-viewYaw, 0f, 1f, 0f);
                }
                drawHealthBar(w, h, hp, alpha);
            }
            GL11.glPopMatrix();
        }
        if (prepared) {
            restore();
        }
    }

    private boolean accepts(Entity e) {
        if (!(e instanceof EntityLivingBase) || e.isDead || e instanceof EntityArmorStand) {
            return false;
        }
        if (((EntityLivingBase) e).getHealth() <= 0f) {
            return false;
        }
        if (e.isInvisible() && !invisibles.value) {
            return false;
        }
        if (e instanceof EntityPlayer) {
            return players.value;
        }
        if (e instanceof IMob) {
            return mobs.value;
        }
        return animals.value && (e instanceof EntityAnimal || e instanceof EntityVillager
                || e instanceof EntityWaterMob || e instanceof EntityAmbientCreature);
    }

    // ---------------------------------------------------------------- colour

    private int colorFor(boolean top, float health, long now, int index) {
        double t = now / 1000.0 * colorSpeed.value;
        switch (colorMode.index) {
            case 0:
                return color.rgb();
            case 1: {
                // slow back-and-forth blend between the two colours, offset top vs bottom
                float k = (float) (0.5 + 0.5 * Math.sin(t * 1.4 + (top ? 1.2 : 0.0)));
                float base = top ? 1f : 0f;
                return Theme.mix(color.rgb(), color2.rgb(), Math.max(0f, Math.min(1f, base * 0.6f + k * 0.4f)));
            }
            case 2: {
                float hue = (float) ((t * 0.18 + (top ? 0.12 : 0.0) + index * 0.03) % 1.0);
                return java.awt.Color.HSBtoRGB(hue, 0.75f, 1f) & 0xFFFFFF;
            }
            case 3:
                return java.awt.Color.HSBtoRGB(health * 0.34f, 0.85f, 1f) & 0xFFFFFF;
            default:
                return top ? Theme.accent2() : Theme.accent();
        }
    }

    // --------------------------------------------------------------- drawing

    private void prepare() {
        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableLighting();
        GlStateManager.disableCull();
        GlStateManager.disableAlpha();
        GlStateManager.depthMask(false);
        if (throughWalls.value) {
            GlStateManager.disableDepth();
        }
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glHint(GL11.GL_LINE_SMOOTH_HINT, GL11.GL_NICEST);
    }

    private void restore() {
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(1f);
        GlStateManager.enableDepth();
        GlStateManager.depthMask(true);
        GlStateManager.enableAlpha();
        GlStateManager.enableCull();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    private static void col(int rgb, float a) {
        GL11.glColor4f(((rgb >> 16) & 255) / 255f, ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f,
                Math.max(0f, Math.min(1f, a)));
    }

    private void drawShape(float w, float h, int bottom, int top, float alpha) {
        if (fill.value) {
            float fa = (float) fillOpacity.value * alpha;
            float topA = fadeFill.value ? fa * 0.12f : fa;
            fillShape(w, h, bottom, top, fa, topA);
        }
        if (glow.value) {
            float g = (float) glowSize.value;
            for (int pass = 3; pass >= 1; pass--) {
                float width = (float) lineWidth.value + pass * 2.2f * g;
                outlineShape(w, h, bottom, top, width, 0.10f * alpha / pass * (outline.value ? 1f : 1.6f));
            }
        }
        if (outline.value) {
            outlineShape(w, h, bottom, top, (float) lineWidth.value, alpha);
        }
    }

    private void fillShape(float w, float h, int cb, int ct, float ab, float at) {
        if (shape.is("Box 3D")) {
            GL11.glBegin(GL11.GL_QUADS);
            float[][] corners = {{-w, -w}, {w, -w}, {w, w}, {-w, w}};
            for (int i = 0; i < 4; i++) {
                float[] p = corners[i];
                float[] q = corners[(i + 1) % 4];
                col(cb, ab);
                GL11.glVertex3f(p[0], 0f, p[1]);
                GL11.glVertex3f(q[0], 0f, q[1]);
                col(ct, at);
                GL11.glVertex3f(q[0], h, q[1]);
                GL11.glVertex3f(p[0], h, p[1]);
            }
            col(ct, at);
            GL11.glVertex3f(-w, h, -w);
            GL11.glVertex3f(w, h, -w);
            GL11.glVertex3f(w, h, w);
            GL11.glVertex3f(-w, h, w);
            col(cb, ab);
            GL11.glVertex3f(-w, 0f, -w);
            GL11.glVertex3f(w, 0f, -w);
            GL11.glVertex3f(w, 0f, w);
            GL11.glVertex3f(-w, 0f, w);
            GL11.glEnd();
        } else if (shape.is("Box 2D") || shape.is("Corners")) {
            GL11.glBegin(GL11.GL_QUADS);
            col(cb, ab);
            GL11.glVertex3f(-w, 0f, 0f);
            GL11.glVertex3f(w, 0f, 0f);
            col(ct, at);
            GL11.glVertex3f(w, h, 0f);
            GL11.glVertex3f(-w, h, 0f);
            GL11.glEnd();
        } else if (shape.is("Ring")) {
            float r = w * 1.45f;
            GL11.glBegin(GL11.GL_TRIANGLE_FAN);
            col(cb, ab * 0.5f);
            GL11.glVertex3f(0f, 0.01f, 0f);
            col(cb, ab);
            for (int i = 0; i <= 48; i++) {
                double a = i * Math.PI * 2.0 / 48.0;
                GL11.glVertex3f((float) Math.cos(a) * r, 0.01f, (float) Math.sin(a) * r);
            }
            GL11.glEnd();
        } else {
            float r = w * 1.1f;
            GL11.glBegin(GL11.GL_QUAD_STRIP);
            for (int i = 0; i <= 32; i++) {
                double a = i * Math.PI * 2.0 / 32.0;
                float x = (float) Math.cos(a) * r;
                float z = (float) Math.sin(a) * r;
                col(cb, ab);
                GL11.glVertex3f(x, 0f, z);
                col(ct, at);
                GL11.glVertex3f(x, h, z);
            }
            GL11.glEnd();
        }
    }

    private void outlineShape(float w, float h, int cb, int ct, float width, float a) {
        GL11.glLineWidth(width);
        if (shape.is("Box 3D")) {
            float[][] c = {{-w, -w}, {w, -w}, {w, w}, {-w, w}};
            GL11.glBegin(GL11.GL_LINES);
            for (int i = 0; i < 4; i++) {
                float[] p = c[i];
                float[] q = c[(i + 1) % 4];
                col(cb, a);
                GL11.glVertex3f(p[0], 0f, p[1]);
                GL11.glVertex3f(q[0], 0f, q[1]);
                col(ct, a);
                GL11.glVertex3f(p[0], h, p[1]);
                GL11.glVertex3f(q[0], h, q[1]);
                col(cb, a);
                GL11.glVertex3f(p[0], 0f, p[1]);
                col(ct, a);
                GL11.glVertex3f(p[0], h, p[1]);
            }
            GL11.glEnd();
        } else if (shape.is("Box 2D")) {
            GL11.glBegin(GL11.GL_LINES);
            col(cb, a);
            GL11.glVertex3f(-w, 0f, 0f);
            GL11.glVertex3f(w, 0f, 0f);
            col(cb, a);
            GL11.glVertex3f(w, 0f, 0f);
            col(ct, a);
            GL11.glVertex3f(w, h, 0f);
            col(ct, a);
            GL11.glVertex3f(w, h, 0f);
            GL11.glVertex3f(-w, h, 0f);
            col(ct, a);
            GL11.glVertex3f(-w, h, 0f);
            col(cb, a);
            GL11.glVertex3f(-w, 0f, 0f);
            GL11.glEnd();
        } else if (shape.is("Corners")) {
            float lx = w * 0.75f;
            float ly = Math.min(h * 0.25f, 0.45f);
            GL11.glBegin(GL11.GL_LINES);
            for (int sx = -1; sx <= 1; sx += 2) {
                for (int sy = 0; sy <= 1; sy++) {
                    float x = sx * w;
                    float y = sy == 0 ? 0f : h;
                    int c = sy == 0 ? cb : ct;
                    float dy = sy == 0 ? ly : -ly;
                    col(c, a);
                    GL11.glVertex3f(x, y, 0f);
                    GL11.glVertex3f(x - sx * lx, y, 0f);
                    GL11.glVertex3f(x, y, 0f);
                    GL11.glVertex3f(x, y + dy, 0f);
                }
            }
            GL11.glEnd();
        } else if (shape.is("Ring")) {
            float r = w * 1.45f;
            GL11.glBegin(GL11.GL_LINE_LOOP);
            col(cb, a);
            for (int i = 0; i < 48; i++) {
                double an = i * Math.PI * 2.0 / 48.0;
                GL11.glVertex3f((float) Math.cos(an) * r, 0.01f, (float) Math.sin(an) * r);
            }
            GL11.glEnd();
        } else {
            float r = w * 1.1f;
            for (int ring = 0; ring < 2; ring++) {
                GL11.glBegin(GL11.GL_LINE_LOOP);
                col(ring == 0 ? cb : ct, a);
                for (int i = 0; i < 32; i++) {
                    double an = i * Math.PI * 2.0 / 32.0;
                    GL11.glVertex3f((float) Math.cos(an) * r, ring == 0 ? 0f : h, (float) Math.sin(an) * r);
                }
                GL11.glEnd();
            }
            GL11.glBegin(GL11.GL_LINES);
            for (int i = 0; i < 8; i++) {
                double an = i * Math.PI * 2.0 / 8.0;
                float x = (float) Math.cos(an) * r;
                float z = (float) Math.sin(an) * r;
                col(cb, a);
                GL11.glVertex3f(x, 0f, z);
                col(ct, a);
                GL11.glVertex3f(x, h, z);
            }
            GL11.glEnd();
        }
    }

    private void drawHealthBar(float w, float h, float hp, float alpha) {
        float x2 = -w - 0.09f;
        float x1 = x2 - 0.05f;
        GL11.glBegin(GL11.GL_QUADS);
        col(0x000000, 0.55f * alpha);
        GL11.glVertex3f(x1 - 0.015f, -0.015f, 0f);
        GL11.glVertex3f(x2 + 0.015f, -0.015f, 0f);
        GL11.glVertex3f(x2 + 0.015f, h + 0.015f, 0f);
        GL11.glVertex3f(x1 - 0.015f, h + 0.015f, 0f);
        int low = java.awt.Color.HSBtoRGB(hp * 0.34f, 0.85f, 1f) & 0xFFFFFF;
        col(low, alpha);
        GL11.glVertex3f(x1, 0f, 0f);
        GL11.glVertex3f(x2, 0f, 0f);
        col(Theme.mix(low, 0xFFFFFF, 0.25f), alpha);
        GL11.glVertex3f(x2, h * hp, 0f);
        GL11.glVertex3f(x1, h * hp, 0f);
        GL11.glEnd();
    }
}
