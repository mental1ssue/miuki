package miuki.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.opengl.GL11;

import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 2D drawing helpers: rounded shapes, gradients, scissor stack and anti-aliased text. */
public final class Gfx {
    /** Multiplies the alpha of everything drawn (used for fade in/out). */
    public static float fade = 1f;
    public static int scale = 2;

    private Gfx() {
    }

    // ------------------------------------------------------------------ state

    public static void begin2D() {
        ScaledResolution sr = new ScaledResolution(Minecraft.getMinecraft());
        scale = sr.getScaleFactor();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManager.disableTexture2D();
        GlStateManager.disableAlpha();
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        GlStateManager.disableCull();
    }

    public static void end2D() {
        GlStateManager.enableTexture2D();
        GlStateManager.enableAlpha();
        GlStateManager.enableDepth();
        GlStateManager.enableCull();
        GlStateManager.color(1f, 1f, 1f, 1f);
    }

    private static void color(int argb) {
        float a = ((argb >>> 24) & 255) / 255f * fade;
        GL11.glColor4f(((argb >> 16) & 255) / 255f, ((argb >> 8) & 255) / 255f, (argb & 255) / 255f, a);
    }

    // --------------------------------------------------------------- scissor

    private static final List<float[]> SCISSORS = new ArrayList<float[]>();

    public static void pushScissor(float x, float y, float w, float h) {
        float x1 = x;
        float y1 = y;
        float x2 = x + w;
        float y2 = y + h;
        if (!SCISSORS.isEmpty()) {
            float[] top = SCISSORS.get(SCISSORS.size() - 1);
            x1 = Math.max(x1, top[0]);
            y1 = Math.max(y1, top[1]);
            x2 = Math.min(x2, top[2]);
            y2 = Math.min(y2, top[3]);
        }
        SCISSORS.add(new float[]{x1, y1, Math.max(x1, x2), Math.max(y1, y2)});
        applyScissor();
    }

    public static void popScissor() {
        if (!SCISSORS.isEmpty()) {
            SCISSORS.remove(SCISSORS.size() - 1);
        }
        applyScissor();
    }

    public static void clearScissors() {
        SCISSORS.clear();
        GL11.glDisable(GL11.GL_SCISSOR_TEST);
    }

    private static void applyScissor() {
        if (SCISSORS.isEmpty()) {
            GL11.glDisable(GL11.GL_SCISSOR_TEST);
            return;
        }
        float[] s = SCISSORS.get(SCISSORS.size() - 1);
        Minecraft mc = Minecraft.getMinecraft();
        GL11.glEnable(GL11.GL_SCISSOR_TEST);
        int px = Math.round(s[0] * scale);
        int pw = Math.round((s[2] - s[0]) * scale);
        int ph = Math.round((s[3] - s[1]) * scale);
        int py = mc.displayHeight - Math.round(s[3] * scale);
        GL11.glScissor(px, py, Math.max(0, pw), Math.max(0, ph));
    }

    // ---------------------------------------------------------------- shapes

    public static void rect(float x, float y, float w, float h, int argb) {
        color(argb);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glVertex2f(x, y);
        GL11.glVertex2f(x, y + h);
        GL11.glVertex2f(x + w, y + h);
        GL11.glVertex2f(x + w, y);
        GL11.glEnd();
    }

    public static void rectGradientV(float x, float y, float w, float h, int top, int bottom) {
        GL11.glBegin(GL11.GL_QUADS);
        color(top);
        GL11.glVertex2f(x, y);
        GL11.glVertex2f(x + w, y);
        color(bottom);
        GL11.glVertex2f(x + w, y + h);
        GL11.glVertex2f(x, y + h);
        GL11.glEnd();
    }

    public static void rectGradientH(float x, float y, float w, float h, int left, int right) {
        GL11.glBegin(GL11.GL_QUADS);
        color(left);
        GL11.glVertex2f(x, y);
        GL11.glVertex2f(x, y + h);
        color(right);
        GL11.glVertex2f(x + w, y + h);
        GL11.glVertex2f(x + w, y);
        GL11.glEnd();
    }

    /** A strip whose colour follows a function of the position, 0..1 from left to right. */
    public static void strip(float x, float y, float w, float h, ColorAt colors) {
        int steps = Math.max(2, (int) (w / 3f));
        GL11.glBegin(GL11.GL_QUAD_STRIP);
        for (int i = 0; i <= steps; i++) {
            float t = i / (float) steps;
            color(colors.at(t));
            GL11.glVertex2f(x + w * t, y);
            GL11.glVertex2f(x + w * t, y + h);
        }
        GL11.glEnd();
    }

    public interface ColorAt {
        int at(float t);
    }

    public static void roundRect(float x, float y, float w, float h, float r, int argb) {
        roundRectGradient(x, y, w, h, r, argb, argb);
    }

    /** cos/sin of the four corner arcs for a given segment count; computed once per count. */
    private static final Map<Integer, float[]> TRIG = new HashMap<Integer, float[]>();

    private static float[] trig(int seg) {
        float[] t = TRIG.get(seg);
        if (t == null) {
            t = new float[4 * (seg + 1) * 2];
            int k = 0;
            for (int c = 0; c < 4; c++) {
                for (int i = 0; i <= seg; i++) {
                    double a = Math.PI + c * Math.PI / 2.0 + i * (Math.PI / 2.0) / seg;
                    t[k++] = (float) Math.cos(a);
                    t[k++] = (float) Math.sin(a);
                }
            }
            TRIG.put(seg, t);
        }
        return t;
    }

    public static void roundRectGradient(float x, float y, float w, float h, float r, int top, int bottom) {
        r = Math.max(0f, Math.min(r, Math.min(w, h) / 2f));
        if (r < 0.5f) {
            rectGradientV(x, y, w, h, top, bottom);
            return;
        }
        int seg = Math.max(4, (int) (r * 1.6f));
        float[] t = trig(seg);
        boolean flat = top == bottom;
        float[] cx = {x + r, x + w - r, x + w - r, x + r};
        float[] cy = {y + r, y + r, y + h - r, y + h - r};
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        color(flat ? top : lerpArgb(top, bottom, 0.5f));
        GL11.glVertex2f(x + w / 2f, y + h / 2f);
        int k = 0;
        for (int c = 0; c < 4; c++) {
            for (int i = 0; i <= seg; i++) {
                float px = cx[c] + t[k++] * r;
                float py = cy[c] + t[k++] * r;
                if (!flat) {
                    color(lerpArgb(top, bottom, (py - y) / h));
                }
                GL11.glVertex2f(px, py);
            }
        }
        if (!flat) {
            color(lerpArgb(top, bottom, r / h));
        }
        GL11.glVertex2f(x, y + r);
        GL11.glEnd();
    }

    public static void roundOutline(float x, float y, float w, float h, float r, float width, int argb) {
        r = Math.max(0f, Math.min(r, Math.min(w, h) / 2f));
        int seg = Math.max(4, (int) (r * 1.6f));
        float[] t = trig(seg);
        float[] cx = {x + r, x + w - r, x + w - r, x + r};
        float[] cy = {y + r, y + r, y + h - r, y + h - r};
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(width * scale);
        color(argb);
        GL11.glBegin(GL11.GL_LINE_LOOP);
        int k = 0;
        for (int c = 0; c < 4; c++) {
            for (int i = 0; i <= seg; i++) {
                GL11.glVertex2f(cx[c] + t[k++] * r, cy[c] + t[k++] * r);
            }
        }
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void circle(float cx, float cy, float r, int argb) {
        int seg = Math.max(10, (int) (r * 3f));
        color(argb);
        GL11.glBegin(GL11.GL_TRIANGLE_FAN);
        GL11.glVertex2f(cx, cy);
        for (int i = 0; i <= seg; i++) {
            double a = i * Math.PI * 2.0 / seg;
            GL11.glVertex2f(cx + (float) Math.cos(a) * r, cy + (float) Math.sin(a) * r);
        }
        GL11.glEnd();
    }

    /** Soft shadow made of a few growing translucent rounded rectangles. */
    public static void shadow(float x, float y, float w, float h, float r, float spread, int rgb, float alpha) {
        int layers = 4;
        for (int i = layers; i >= 1; i--) {
            float grow = spread * i / layers;
            float a = alpha * (1f - i / (float) (layers + 1)) * 0.22f;
            roundRect(x - grow, y - grow, w + grow * 2, h + grow * 2, r + grow, Theme.argb(rgb, a));
        }
    }

    public static void line(float x1, float y1, float x2, float y2, float width, int argb) {
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(width * scale);
        color(argb);
        GL11.glBegin(GL11.GL_LINES);
        GL11.glVertex2f(x1, y1);
        GL11.glVertex2f(x2, y2);
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    /** dir: 0 right, 1 left, 2 down, 3 up. */
    public static void chevron(float cx, float cy, float size, int dir, float width, int argb) {
        float s = size / 2f;
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(width * scale);
        color(argb);
        GL11.glBegin(GL11.GL_LINE_STRIP);
        switch (dir) {
            case 0:
                GL11.glVertex2f(cx - s / 2f, cy - s);
                GL11.glVertex2f(cx + s / 2f, cy);
                GL11.glVertex2f(cx - s / 2f, cy + s);
                break;
            case 1:
                GL11.glVertex2f(cx + s / 2f, cy - s);
                GL11.glVertex2f(cx - s / 2f, cy);
                GL11.glVertex2f(cx + s / 2f, cy + s);
                break;
            case 2:
                GL11.glVertex2f(cx - s, cy - s / 2f);
                GL11.glVertex2f(cx, cy + s / 2f);
                GL11.glVertex2f(cx + s, cy - s / 2f);
                break;
            default:
                GL11.glVertex2f(cx - s, cy + s / 2f);
                GL11.glVertex2f(cx, cy - s / 2f);
                GL11.glVertex2f(cx + s, cy + s / 2f);
                break;
        }
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void cross(float cx, float cy, float size, float width, int argb) {
        float s = size / 2f;
        line(cx - s, cy - s, cx + s, cy + s, width, argb);
        line(cx - s, cy + s, cx + s, cy - s, width, argb);
    }

    /** Open or closed polyline through x0,y0,x1,y1,... */
    public static void polyline(float[] xy, boolean loop, float width, int argb) {
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(width * scale);
        color(argb);
        GL11.glBegin(loop ? GL11.GL_LINE_LOOP : GL11.GL_LINE_STRIP);
        for (int i = 0; i + 1 < xy.length; i += 2) {
            GL11.glVertex2f(xy[i], xy[i + 1]);
        }
        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
    }

    public static void ring(float cx, float cy, float r, float width, int argb) {
        int seg = Math.max(14, (int) (r * 4f));
        float[] pts = new float[seg * 2];
        for (int i = 0; i < seg; i++) {
            double a = i * Math.PI * 2.0 / seg;
            pts[i * 2] = cx + (float) Math.cos(a) * r;
            pts[i * 2 + 1] = cy + (float) Math.sin(a) * r;
        }
        polyline(pts, true, width, argb);
    }

    /** Filled triangle. rotDeg 0 points down, -90 points right, 90 points left, 180 points up. */
    public static void triangle(float cx, float cy, float size, float rotDeg, int argb) {
        double a = Math.toRadians(rotDeg);
        float cs = (float) Math.cos(a);
        float sn = (float) Math.sin(a);
        float[] px = {-size, size, 0f};
        float[] py = {-size * 0.55f, -size * 0.55f, size * 0.75f};
        color(argb);
        GL11.glBegin(GL11.GL_TRIANGLES);
        for (int i = 0; i < 3; i++) {
            GL11.glVertex2f(cx + px[i] * cs - py[i] * sn, cy + px[i] * sn + py[i] * cs);
        }
        GL11.glEnd();
    }

    public static int lerpArgb(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (int) (((a >>> 24) & 255) * (1 - t) + ((b >>> 24) & 255) * t);
        int rr = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int gg = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bb = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return (aa << 24) | (rr << 16) | (gg << 8) | bb;
    }

    // ------------------------------------------------------------------ text

    private static final int ATLAS_PX = 44;
    private static final int PAD = 3;
    private static final Map<Integer, Atlas> ATLASES = new HashMap<Integer, Atlas>();
    private static boolean fontBroken;

    private static final class Glyph {
        float u0;
        float v0;
        float u1;
        float v1;
        float adv;
        float cw;
        float ch;
    }

    private static final class Atlas {
        final Map<Character, Glyph> glyphs = new HashMap<Character, Glyph>();
        int texture;
        float lineHeight;
    }

    /** weight 0 = regular, 1 = medium. */
    private static Atlas atlas(int weight) {
        Atlas existing = ATLASES.get(weight);
        if (existing != null) {
            return existing;
        }
        try {
            String file = weight == 1 ? "product_sans_medium.ttf" : "product_sans_regular.ttf";
            InputStream in = Gfx.class.getResourceAsStream("/miuki/font/" + file);
            Font base = Font.createFont(Font.TRUETYPE_FONT, in);
            in.close();
            Font font = base.deriveFont((float) ATLAS_PX);
            StringBuilder chars = new StringBuilder();
            for (char c = 32; c < 127; c++) {
                chars.append(c);
            }
            for (char c = 0x401; c <= 0x451; c++) {
                chars.append(c);
            }
            chars.append("°·•");

            BufferedImage probe = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
            Graphics2D pg = probe.createGraphics();
            pg.setFont(font);
            java.awt.FontMetrics fm = pg.getFontMetrics();
            FontRenderContext frc = new FontRenderContext(null, true, true);
            int cellH = fm.getHeight() + PAD * 2;
            int size = 1024;
            BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setFont(font);
            g.setColor(java.awt.Color.WHITE);
            Atlas result = new Atlas();
            result.lineHeight = fm.getHeight();
            int x = 0;
            int y = 0;
            for (int i = 0; i < chars.length(); i++) {
                char c = chars.charAt(i);
                if (!font.canDisplay(c)) {
                    continue;
                }
                float adv = (float) font.getStringBounds(String.valueOf(c), frc).getWidth();
                int cw = (int) Math.ceil(adv) + PAD * 2;
                if (x + cw >= size) {
                    x = 0;
                    y += cellH;
                }
                if (y + cellH >= size) {
                    break;
                }
                g.drawString(String.valueOf(c), x + PAD, y + PAD + fm.getAscent());
                Glyph gl = new Glyph();
                gl.u0 = x / (float) size;
                gl.v0 = y / (float) size;
                gl.u1 = (x + cw) / (float) size;
                gl.v1 = (y + cellH) / (float) size;
                gl.adv = adv;
                gl.cw = cw;
                gl.ch = cellH;
                result.glyphs.put(c, gl);
                x += cw;
            }
            g.dispose();
            pg.dispose();
            int[] pixels = new int[size * size];
            image.getRGB(0, 0, size, size, pixels, 0, size);
            java.nio.ByteBuffer buffer = org.lwjgl.BufferUtils.createByteBuffer(size * size * 4);
            for (int px : pixels) {
                buffer.put((byte) 255).put((byte) 255).put((byte) 255).put((byte) (px >>> 24));
            }
            buffer.flip();
            result.texture = GL11.glGenTextures();
            GlStateManager.bindTexture(result.texture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, size, size, 0, GL11.GL_RGBA,
                    GL11.GL_UNSIGNED_BYTE, buffer);
            ATLASES.put(weight, result);
            return result;
        } catch (Throwable t) {
            fontBroken = true;
            miuki.inject.Log.swallowed(t);
            return null;
        }
    }

    /** Builds both font atlases now (needs the GL context), so opening the menu never stalls on it. */
    public static void warmUp() {
        if (!fontBroken) {
            atlas(0);
            atlas(1);
        }
    }

    public static float width(String text, float size) {
        return width(text, size, 0);
    }

    public static float width(String text, float size, int weight) {
        if (text == null || text.isEmpty()) {
            return 0f;
        }
        Atlas a = fontBroken ? null : atlas(weight);
        if (a == null) {
            return Minecraft.getMinecraft().fontRendererObj.getStringWidth(text) * (size / 9f);
        }
        float k = size / ATLAS_PX;
        float w = 0f;
        for (int i = 0; i < text.length(); i++) {
            Glyph g = a.glyphs.get(text.charAt(i));
            w += (g == null ? ATLAS_PX * 0.4f : g.adv) * k;
        }
        return w;
    }

    public static float height(float size) {
        return size;
    }

    public static void text(String text, float x, float y, float size, int argb) {
        text(text, x, y, size, argb, 0);
    }

    /** Draws text with its top at y. */
    public static void text(String text, float x, float y, float size, int argb, int weight) {
        if (text == null || text.isEmpty()) {
            return;
        }
        Atlas a = fontBroken ? null : atlas(weight);
        if (a == null) {
            float k = size / 9f;
            GL11.glPushMatrix();
            GL11.glTranslatef(x, y, 0f);
            GL11.glScalef(k, k, 1f);
            GlStateManager.enableTexture2D();
            int alpha = (int) (((argb >>> 24) & 255) * fade);
            Minecraft.getMinecraft().fontRendererObj.drawString(text, 0, 0, (argb & 0xFFFFFF) | (alpha << 24));
            GlStateManager.disableTexture2D();
            GL11.glPopMatrix();
            return;
        }
        float k = size / ATLAS_PX;
        GlStateManager.enableTexture2D();
        GlStateManager.bindTexture(a.texture);
        color(argb);
        GL11.glBegin(GL11.GL_QUADS);
        float pen = x;
        float top = y - PAD * k;
        for (int i = 0; i < text.length(); i++) {
            Glyph g = a.glyphs.get(text.charAt(i));
            if (g == null) {
                pen += ATLAS_PX * 0.4f * k;
                continue;
            }
            float left = pen - PAD * k;
            float right = left + g.cw * k;
            float bottom = top + g.ch * k;
            GL11.glTexCoord2f(g.u0, g.v0);
            GL11.glVertex2f(left, top);
            GL11.glTexCoord2f(g.u0, g.v1);
            GL11.glVertex2f(left, bottom);
            GL11.glTexCoord2f(g.u1, g.v1);
            GL11.glVertex2f(right, bottom);
            GL11.glTexCoord2f(g.u1, g.v0);
            GL11.glVertex2f(right, top);
            pen += g.adv * k;
        }
        GL11.glEnd();
        GlStateManager.disableTexture2D();
    }

    public static void textRight(String text, float right, float y, float size, int argb, int weight) {
        text(text, right - width(text, size, weight), y, size, argb, weight);
    }

    public static void textCentered(String text, float cx, float y, float size, int argb, int weight) {
        text(text, cx - width(text, size, weight) / 2f, y, size, argb, weight);
    }
}
