package miuki.ui;

import miuki.Miuki;
import miuki.config.Config;
import miuki.module.Module;
import miuki.setting.Setting;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The menu, styled like a dropdown: a header bar with a triangle, and under it a list card whose
 * rows are "icon badge + label (+ chevron)". Two draggable panels: the module list and a settings
 * panel with pages.
 *
 * Input note: Minecraft hands mouse events to a GuiScreen once per game tick (20 Hz), so dragging
 * driven by mouseClickMove looks like 20 fps. Dragging here reads the live mouse position every
 * rendered frame instead, as a float, so it follows the cursor at the real frame rate.
 */
public final class ClickGui extends GuiScreen {
    private static final float PW = 190f;
    private static final float HEAD_H = 28f;
    private static final float GAP = 6f;
    private static final float ROW = 28f;
    private static final float SROW = 22f;
    private static final float SW = 26f;
    private static final float SL = 36f;
    private static final float BTN = 28f;
    private static final float PAD = 6f;
    private static final float CIRCLE = 18f;
    private static final float TEXT = 10f;
    private static final float THEME_BODY = 3 * 34f + 6f;

    // ---------------------------------------------------------------- state

    private static final class Panel {
        final String id;
        float x;
        float y;
        final float w;
        float scroll;
        float contentHeight;
        float viewHeight;
        float openAmt = 1f;
        boolean collapsed;

        Panel(String id, float x, float y, float w) {
            this.id = id;
            this.x = x;
            this.y = y;
            this.w = w;
        }
    }

    private interface Click {
        void run(int button);
    }

    private interface Drag {
        void run(float mouseX);
    }

    private static final class Hit {
        final float x;
        final float y;
        final float w;
        final float h;
        final Click click;
        final Drag drag;

        Hit(float x, float y, float w, float h, Click click, Drag drag) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.click = click;
            this.drag = drag;
        }

        boolean contains(float mx, float my) {
            return mx >= x && mx <= x + w && my >= y && my <= y + h;
        }
    }

    private static final class Anim {
        float v;
        int frame;
    }

    private static final Panel modulesPanel = new Panel("mod", 40, 40, PW);
    private static final Panel settingsPanel = new Panel("set", 40 + PW + 16, 40, PW);
    private static int page; // 0 root, 1 general, 2 gui, 3 config
    private static boolean themeOpen = true;

    private final List<Hit> hits = new ArrayList<Hit>();
    private final Map<Object, Anim> anim = new HashMap<Object, Anim>();
    private int frameNo;
    private Drag dragging;
    private Panel draggingPanel;
    private float dragOffX;
    private float dragOffY;
    private Setting.Color openColor;
    private Module bindingModule;
    private boolean bindingGui;
    private String pressedKey;
    private long openedAt;
    private long lastFrame;
    private float dt = 0.016f;
    private float mx;
    private float my;

    // ----------------------------------------------------------- lifecycle

    @Override
    public void initGui() {
        openedAt = System.currentTimeMillis();
        lastFrame = openedAt;
        if (modulesPanel.x > width - 60) {
            modulesPanel.x = 40;
        }
        if (settingsPanel.x > width - 60) {
            settingsPanel.x = 40 + PW + 16;
        }
    }

    @Override
    public void onGuiClosed() {
        Miuki.guiClosedAt = System.currentTimeMillis();
        if (Theme.saveOnClose) {
            Config.save();
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    // -------------------------------------------------------------- helpers

    /** Eases towards target once per frame, no matter how often it is asked within a frame. */
    private float smooth(Object key, float target, float speed) {
        Anim a = anim.get(key);
        if (a == null) {
            a = new Anim();
            a.v = target;
            a.frame = frameNo;
            anim.put(key, a);
            return target;
        }
        if (a.frame != frameNo) {
            a.frame = frameNo;
            a.v += (target - a.v) * Math.min(1f, speed * dt);
            if (Math.abs(target - a.v) < 0.002f) {
                a.v = target;
            }
        }
        return a.v;
    }

    private float peek(Object key, float fallback) {
        Anim a = anim.get(key);
        return a == null ? fallback : a.v;
    }

    private boolean over(float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private static float textY(float centerY, float size) {
        return centerY - size * 0.5f - 0.5f;
    }

    private static float clamp(float v, float lo, float hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private static String keyName(int key) {
        if (key <= 0) {
            return "None";
        }
        switch (key) {
            case Keyboard.KEY_RSHIFT:
                return "Right Shift";
            case Keyboard.KEY_LSHIFT:
                return "Left Shift";
            case Keyboard.KEY_RCONTROL:
                return "Right Ctrl";
            case Keyboard.KEY_LCONTROL:
                return "Left Ctrl";
            case Keyboard.KEY_RMENU:
                return "Right Alt";
            case Keyboard.KEY_LMENU:
                return "Left Alt";
            case Keyboard.KEY_INSERT:
                return "Insert";
            case Keyboard.KEY_DELETE:
                return "Delete";
            case Keyboard.KEY_HOME:
                return "Home";
            case Keyboard.KEY_END:
                return "End";
            default:
                String n = Keyboard.getKeyName(key);
                if (n == null || n.isEmpty()) {
                    return "Key " + key;
                }
                return n.length() == 1 ? n : n.substring(0, 1) + n.substring(1).toLowerCase();
        }
    }

    // ----------------------------------------------------------------- draw

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        long now = System.currentTimeMillis();
        dt = Math.min(0.1f, (now - lastFrame) / 1000f);
        lastFrame = now;
        frameNo++;

        Gfx.begin2D();
        Gfx.clearScissors();
        // live cursor position in GUI units, as a float (the int mouseX is rounded to GUI-scale steps)
        mx = Mouse.getX() / (float) Gfx.scale;
        my = (mc.displayHeight - Mouse.getY()) / (float) Gfx.scale;
        pollDrag();
        hits.clear();

        float open = Math.min(1f, (now - openedAt) / 220f);
        open = 1f - (1f - open) * (1f - open);
        Gfx.fade = open;
        if (Theme.dim) {
            Gfx.rectGradientV(0, 0, width, height, Theme.argb(0x000000, 0.28f),
                    Theme.argb(Theme.mix(0x000000, Theme.accent(), 0.2f), 0.4f));
        }

        drawModulesPanel();
        drawSettingsPanel();

        Gfx.clearScissors();
        Gfx.fade = 1f;
        Gfx.end2D();
    }

    /** Header bar, list card, title and the collapse triangle. Returns how open the list is (0..1). */
    private float beginPanel(Panel p, String title, float titleX, float content) {
        p.contentHeight = content;
        float maxView = Math.max(50f, height - (p.y + HEAD_H + GAP) - 10f);
        p.viewHeight = Math.min(content, maxView);
        float open = smooth(p.id + "#open", p.collapsed ? 0f : 1f, 14f);
        p.openAmt = open;
        float r = Theme.radius;
        float listH = p.viewHeight * open;
        float ly = p.y + HEAD_H + GAP;

        if (Theme.glow) {
            Gfx.shadow(p.x, p.y, p.w, HEAD_H, r, 8f, Theme.accent(), 0.8f);
            if (listH > 2f) {
                Gfx.shadow(p.x, ly, p.w, listH, r, 8f, Theme.accent(), 0.8f);
            }
        }
        Gfx.roundRect(p.x, p.y, p.w, HEAD_H, r, Theme.argb(Theme.HEADER, Theme.opacity));
        Gfx.roundOutline(p.x, p.y, p.w, HEAD_H, r, 0.6f, Theme.argb(0xFFFFFF, 0.06f));
        if (listH > 2f) {
            Gfx.roundRect(p.x, ly, p.w, listH, r, Theme.argb(Theme.LIST_BG, Theme.opacity));
            Gfx.roundOutline(p.x, ly, p.w, listH, r, 0.6f, Theme.argb(0xFFFFFF, 0.05f));
        }

        float cy = p.y + HEAD_H / 2f;
        Gfx.text(title, titleX, textY(cy, 11f), 11f, Theme.argb(Theme.mix(Theme.TEXT_DIM, Theme.TEXT, 0.6f), 1f), 1);
        boolean hvTri = over(p.x + p.w - 32f, p.y, 32f, HEAD_H);
        Gfx.triangle(p.x + p.w - 17f, cy, 4.4f, -90f * (1f - open),
                Theme.argb(hvTri ? 0xFFFFFF : Theme.TEXT, 0.92f));

        final Panel pp = p;
        hits.add(new Hit(p.x, p.y, p.w - 32f, HEAD_H, b -> {
            if (b == 0) {
                startPanelDrag(pp);
            }
        }, null));
        hits.add(new Hit(p.x + p.w - 32f, p.y, 32f, HEAD_H, b -> pp.collapsed = !pp.collapsed, null));
        return open;
    }

    private boolean inView(Panel p) {
        float top = p.y + HEAD_H + GAP;
        return p.openAmt > 0.95f && my >= top && my <= top + p.viewHeight;
    }

    private void badge(float cx, float cy, int icon, float hover, float on) {
        int base = Theme.mix(Theme.CIRCLE, Theme.CIRCLE_HOVER, hover);
        int col = Theme.mix(base, Theme.accent(), 0.88f * on);
        Gfx.circle(cx, cy, CIRCLE / 2f, Theme.argb(col, 1f));
        Icons.draw(icon, cx, cy, 5.1f, Theme.argb(Theme.mix(Theme.ICON, 0xFFFFFF, on), 1f));
    }

    private void rowHover(float x, float y, float w, float h, float k) {
        if (k > 0.01f) {
            Gfx.roundRect(x, y, w, h, Math.min(6f, Theme.radius), Theme.argb(Theme.ROW_HOVER, k));
        }
    }

    // ---------------------------------------------------------- modules panel

    private void drawModulesPanel() {
        Panel p = modulesPanel;
        float content = PAD * 2f;
        for (Module m : Miuki.modules) {
            content += ROW + moduleDrawerHeight(m) * smoothOpen(m);
        }
        float open = beginPanel(p, "Visuals", p.x + 12f, content);
        if (open > 0.01f) {
            float vy = p.y + HEAD_H + GAP;
            float vh = p.viewHeight * open;
            Gfx.pushScissor(p.x, vy, p.w, vh);
            float y = vy + PAD - p.scroll;
            for (Module m : Miuki.modules) {
                y = drawModule(p, m, y);
            }
            Gfx.popScissor();
            clampScroll(p);
            scrollbar(p, p.x + p.w - 4f, vy, vh);
        }
    }

    private float smoothOpen(Module m) {
        return smooth(m, m.expanded ? 1f : 0f, 14f);
    }

    private float moduleDrawerHeight(Module m) {
        float h = 0f;
        for (Setting s : m.settings) {
            if (s.isVisible()) {
                h += settingHeight(s);
            }
        }
        return h + SROW + 10f; // bind row + padding
    }

    private float settingHeight(Setting s) {
        if (s instanceof Setting.Num) {
            return 30f;
        }
        if (s instanceof Setting.Color) {
            return SROW + 58f * peek(s, 0f);
        }
        return SROW;
    }

    private float drawModule(Panel p, Module m, float y) {
        float x0 = p.x + PAD;
        float w = p.w - PAD * 2f;
        float open = smoothOpen(m);
        boolean shown = inView(p);
        float hover = smooth(m.name + "#hover", shown && over(x0, y, w, ROW) ? 1f : 0f, 18f);
        float on = smooth(m.name + "#on", m.isEnabled() ? 1f : 0f, 14f);
        float cy = y + ROW / 2f;

        rowHover(x0, y, w, ROW, hover);
        badge(x0 + 6f + CIRCLE / 2f, cy, Icons.forModule(m.name), hover, on);
        int tc = Theme.mix(Theme.TEXT_DIM, Theme.TEXT, Math.max(hover * 0.85f, on * 0.75f));
        Gfx.text(m.name, x0 + 6f + CIRCLE + 9f, textY(cy, TEXT), TEXT, Theme.argb(tc, 1f), 0);
        Gfx.chevron(x0 + w - 13f, cy, 7f, open > 0.5f ? 2 : 0, 1.2f, Theme.argb(Theme.TEXT_DIM, 1f));

        if (shown) {
            final Module mod = m;
            // row = toggle the module (left click) / open its settings (right click)
            hits.add(new Hit(x0, y, w - 26f, ROW, b -> {
                if (b == 1) {
                    mod.expanded = !mod.expanded;
                } else {
                    mod.toggle();
                }
            }, null));
            // chevron = open its settings
            hits.add(new Hit(x0 + w - 26f, y, 26f, ROW, b -> mod.expanded = !mod.expanded, null));
        }
        y += ROW;

        float full = moduleDrawerHeight(m);
        float drawer = full * open;
        if (drawer > 0.5f) {
            Gfx.pushScissor(p.x, y, p.w, drawer);
            float fade = Gfx.fade;
            Gfx.fade = fade * open;
            Gfx.roundRect(x0 + 2f, y, w - 4f, full - 4f, Math.min(6f, Theme.radius), Theme.argb(Theme.INSET, 0.85f));
            float sy = y + 5f;
            for (Setting s : m.settings) {
                if (!s.isVisible()) {
                    continue;
                }
                sy = drawSetting(p, s, x0 + 14f, sy, w - 28f);
            }
            drawBindRow(p, m, x0 + 14f, sy, w - 28f);
            Gfx.fade = fade;
            Gfx.popScissor();
        }
        return y + drawer;
    }

    private float drawBindRow(Panel p, Module m, float x, float y, float w) {
        boolean listening = bindingModule == m;
        Gfx.text("Bind", x, y + 6f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
        String label = listening ? "press a key..." : keyName(m.key);
        float bw = Gfx.width(label, 9f) + 14f;
        float bx = x + w - bw;
        Gfx.roundRect(bx, y + 3f, bw, 15f, 4f, Theme.argb(listening ? Theme.accent() : Theme.CIRCLE, listening ? 0.4f : 1f));
        Gfx.textCentered(label, bx + bw / 2f, y + 6.3f, 9f, Theme.argb(Theme.TEXT, 1f), 0);
        final Module mod = m;
        if (inView(p)) {
            hits.add(new Hit(bx, y + 3f, bw, 15f, b -> {
                bindingModule = mod;
                bindingGui = false;
            }, null));
        }
        return y + SROW;
    }

    private float drawSetting(Panel p, Setting s, float x, float y, float w) {
        float h = settingHeight(s);
        if (s instanceof Setting.Bool) {
            final Setting.Bool b = (Setting.Bool) s;
            float on = smooth(b, b.value ? 1f : 0f, 16f);
            Gfx.text(b.name, x, y + 6f, 9.5f, Theme.argb(Theme.mix(Theme.TEXT_DIM, Theme.TEXT, on), 1f), 0);
            toggle(x + w - 22f, y + 6f, on);
            if (inView(p)) {
                hits.add(new Hit(x, y, w, SROW, c -> b.value = !b.value, null));
            }
        } else if (s instanceof Setting.Num) {
            final Setting.Num n = (Setting.Num) s;
            Gfx.text(n.name, x, y + 4f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
            Gfx.textRight(n.display(), x + w, y + 4f, 9.5f, Theme.argb(Theme.TEXT, 1f), 0);
            slider(p, x, y + 21f, w, (float) n.ratio(), null, v -> n.set(n.min + (n.max - n.min) * v), n);
        } else if (s instanceof Setting.Mode) {
            final Setting.Mode md = (Setting.Mode) s;
            Gfx.text(md.name, x, y + 6f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
            String label = md.get();
            float bw = Gfx.width(label, 9f) + 22f;
            float bx = x + w - bw;
            boolean hv = over(bx, y + 3f, bw, 15f) && inView(p);
            Gfx.roundRect(bx, y + 3f, bw, 15f, 4f, Theme.argb(Theme.CIRCLE, 1f));
            if (hv) {
                Gfx.roundOutline(bx, y + 3f, bw, 15f, 4f, 0.8f, Theme.argb(Theme.accent(), 0.7f));
            }
            Gfx.chevron(bx + 6f, y + 10.5f, 5f, 1, 1f, Theme.argb(Theme.TEXT_DIM, 1f));
            Gfx.chevron(bx + bw - 6f, y + 10.5f, 5f, 0, 1f, Theme.argb(Theme.TEXT_DIM, 1f));
            Gfx.textCentered(label, bx + bw / 2f, y + 6.3f, 9f, Theme.argb(Theme.TEXT, 1f), 0);
            if (inView(p)) {
                hits.add(new Hit(bx, y + 3f, bw, 15f, c -> {
                    if (c == 1) {
                        md.previous();
                    } else {
                        md.next();
                    }
                }, null));
            }
        } else if (s instanceof Setting.Color) {
            final Setting.Color c = (Setting.Color) s;
            float open = smooth(c, openColor == c ? 1f : 0f, 14f);
            Gfx.text(c.name, x, y + 6f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
            Gfx.roundRect(x + w - 26f, y + 4f, 26f, 13f, 4f, Theme.argb(c.rgb(), 1f));
            Gfx.roundOutline(x + w - 26f, y + 4f, 26f, 13f, 4f, 0.7f, Theme.argb(0xFFFFFF, 0.25f));
            if (inView(p)) {
                hits.add(new Hit(x, y, w, SROW, b -> openColor = openColor == c ? null : c, null));
            }
            if (open > 0.02f) {
                float fade = Gfx.fade;
                Gfx.fade = fade * open;
                float sy = y + SROW;
                slider(p, x, sy + 4f, w, c.h, t -> java.awt.Color.HSBtoRGB(t, 1f, 1f) & 0xFFFFFF, v -> c.h = v, c.name + "h");
                slider(p, x, sy + 22f, w, c.s, t -> Theme.mix(0xFFFFFF, java.awt.Color.HSBtoRGB(c.h, 1f, 1f) & 0xFFFFFF, t), v -> c.s = v, c.name + "s");
                slider(p, x, sy + 40f, w, c.b, t -> Theme.mix(0x000000, java.awt.Color.HSBtoRGB(c.h, c.s, 1f) & 0xFFFFFF, t), v -> c.b = v, c.name + "b");
                Gfx.fade = fade;
            }
        }
        return y + h;
    }

    // ----------------------------------------------------------- settings panel

    private void drawSettingsPanel() {
        Panel p = settingsPanel;
        String title = page == 0 ? "Settings" : page == 1 ? "General" : page == 2 ? "GUI" : "Config";
        float content = pageHeight() + themeHeight();
        float open = beginPanel(p, title, p.x + (page == 0 ? 12f : 38f), content);

        if (page != 0) {
            float bx = p.x + 12f + CIRCLE / 2f;
            float cy = p.y + HEAD_H / 2f;
            boolean hv = over(bx - CIRCLE / 2f, cy - CIRCLE / 2f, CIRCLE, CIRCLE);
            Gfx.circle(bx, cy, CIRCLE / 2f, Theme.argb(hv ? Theme.CIRCLE_HOVER : Theme.CIRCLE, 1f));
            Gfx.chevron(bx - 0.5f, cy, 7f, 1, 1.3f, Theme.argb(Theme.TEXT, 1f));
            hits.add(new Hit(bx - 11f, cy - 11f, 22f, 22f, b -> {
                page = 0;
                settingsPanel.scroll = 0f;
            }, null));
        }

        if (open > 0.01f) {
            float vy = p.y + HEAD_H + GAP;
            float vh = p.viewHeight * open;
            Gfx.pushScissor(p.x, vy, p.w, vh);
            float y = vy - p.scroll;
            y = drawPage(p, y);
            drawTheme(p, y);
            Gfx.popScissor();
            clampScroll(p);
            scrollbar(p, p.x + p.w - 4f, vy, vh);
        }
    }

    private float pageHeight() {
        switch (page) {
            case 0:
                return PAD * 2f + 3 * ROW;
            case 1:
                return PAD * 2f + 3 * SW + 20f;
            case 2:
                return PAD * 2f + 2 * SL + 3 * SW;
            default:
                return PAD * 2f + 3 * BTN;
        }
    }

    private float themeHeight() {
        float open = peek("themeOpen", themeOpen ? 1f : 0f);
        return 10f + ROW + THEME_BODY * open + ROW + PAD;
    }

    private float navRow(Panel p, float y, String label, int icon, final int target) {
        float x0 = p.x + PAD;
        float w = p.w - PAD * 2f;
        boolean shown = inView(p);
        float hover = smooth("nav" + label, shown && over(x0, y, w, ROW) ? 1f : 0f, 18f);
        float cy = y + ROW / 2f;
        rowHover(x0, y, w, ROW, hover);
        badge(x0 + 6f + CIRCLE / 2f, cy, icon, hover, 0f);
        Gfx.text(label, x0 + 6f + CIRCLE + 9f, textY(cy, TEXT), TEXT,
                Theme.argb(Theme.mix(Theme.TEXT_DIM, Theme.TEXT, 0.35f + 0.65f * hover), 1f), 0);
        Gfx.chevron(x0 + w - 13f, cy, 7f, 0, 1.2f, Theme.argb(Theme.TEXT_DIM, 1f));
        if (shown) {
            hits.add(new Hit(x0, y, w, ROW, b -> {
                page = target;
                settingsPanel.scroll = 0f;
            }, null));
        }
        return y + ROW;
    }

    private float switchRow(Panel p, float y, String label, boolean current, final Runnable toggle) {
        float x0 = p.x + PAD;
        float w = p.w - PAD * 2f;
        boolean shown = inView(p);
        float hover = smooth("swh" + label, shown && over(x0, y, w, SW) ? 1f : 0f, 18f);
        float on = smooth("sw" + label, current ? 1f : 0f, 16f);
        float cy = y + SW / 2f;
        rowHover(x0, y, w, SW, hover * 0.8f);
        Gfx.text(label, x0 + 12f, textY(cy, 9.5f), 9.5f,
                Theme.argb(Theme.mix(Theme.TEXT_DIM, Theme.TEXT, Math.max(on * 0.6f, hover)), 1f), 0);
        toggle(x0 + w - 12f - 22f, cy - 5f, on);
        if (shown) {
            hits.add(new Hit(x0, y, w, SW, b -> toggle.run(), null));
        }
        return y + SW;
    }

    private float buttonRow(Panel p, float y, String label, final Runnable action) {
        float x0 = p.x + PAD;
        float w = p.w - PAD * 2f;
        boolean shown = inView(p);
        float k = smooth("btn" + label, shown && over(x0, y + 2f, w, BTN - 4f) ? 1f : 0f, 18f);
        Gfx.roundRect(x0, y + 2f, w, BTN - 4f, Math.min(6f, Theme.radius),
                Theme.argb(Theme.mix(Theme.CIRCLE, Theme.accent(), 0.4f * k), 1f));
        Gfx.textCentered(label, x0 + w / 2f, textY(y + BTN / 2f, 9.5f), 9.5f, Theme.argb(Theme.TEXT, 1f), 0);
        if (shown) {
            hits.add(new Hit(x0, y + 2f, w, BTN - 4f, b -> action.run(), null));
        }
        return y + BTN;
    }

    private interface FloatSink {
        void set(float v);
    }

    private float labeledSlider(Panel p, float y, String label, float value, float min, float max,
                                final FloatSink sink, String id) {
        float x0 = p.x + PAD;
        float w = p.w - PAD * 2f;
        Gfx.text(label, x0 + 12f, y + 5f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
        String shown = max <= 1f ? Math.round(value * 100f) + "%" : String.valueOf(Math.round(value));
        Gfx.textRight(shown, x0 + w - 12f, y + 5f, 9.5f, Theme.argb(Theme.TEXT, 1f), 0);
        final float lo = min;
        final float hi = max;
        slider(p, x0 + 12f, y + 25f, w - 24f, (value - min) / (max - min), null, v -> sink.set(lo + (hi - lo) * v), id);
        return y + SL;
    }

    private float drawPage(Panel p, float y) {
        y += PAD;
        if (page == 0) {
            y = navRow(p, y, "General", Icons.GEAR, 1);
            y = navRow(p, y, "GUI", Icons.GRID, 2);
            y = navRow(p, y, "Config", Icons.SLIDERS, 3);
        } else if (page == 1) {
            y = switchRow(p, y, "Watermark", Theme.watermark, () -> Theme.watermark = !Theme.watermark);
            y = switchRow(p, y, "Dim background", Theme.dim, () -> Theme.dim = !Theme.dim);
            y = switchRow(p, y, "Save on close", Theme.saveOnClose, () -> Theme.saveOnClose = !Theme.saveOnClose);
            Gfx.text("miuki " + Miuki.VERSION, p.x + PAD + 12f, y + 7f, 9f, Theme.argb(Theme.TEXT_DIM, 0.7f), 0);
            y += 20f;
        } else if (page == 2) {
            y = labeledSlider(p, y, "Panel opacity", Theme.opacity, 0.35f, 1f, v -> Theme.opacity = v, "op");
            y = labeledSlider(p, y, "Corner radius", Theme.radius, 0f, 14f, v -> Theme.radius = v, "rad");
            y = switchRow(p, y, "Glow", Theme.glow, () -> Theme.glow = !Theme.glow);
            y = switchRow(p, y, "Animated hue", Theme.rainbow, () -> Theme.rainbow = !Theme.rainbow);
            y = switchRow(p, y, "Dim background", Theme.dim, () -> Theme.dim = !Theme.dim);
        } else {
            y = buttonRow(p, y, "Save config", () -> Config.save());
            y = buttonRow(p, y, "Load config", () -> Config.load());
            y = buttonRow(p, y, "Reset menu theme", () -> {
                Theme.resetColor();
                Theme.opacity = 0.94f;
                Theme.radius = 6f;
            });
        }
        return y + PAD;
    }

    private void drawTheme(Panel p, float y) {
        float x0 = p.x + PAD;
        float w = p.w - PAD * 2f;
        boolean shown = inView(p);
        Gfx.rect(x0 + 4f, y + 2f, w - 8f, 0.5f, Theme.argb(0xFFFFFF, 0.08f));
        y += 10f;

        // "GUI Theme" row: label, hue strip with a knob, current colour, chevron
        float open = smooth("themeOpen", themeOpen ? 1f : 0f, 12f);
        float hover = smooth("themeHover", shown && over(x0, y, w, ROW) ? 1f : 0f, 18f);
        float cy = y + ROW / 2f;
        rowHover(x0, y, w, ROW, hover);
        Gfx.text("GUI Theme", x0 + 12f, textY(cy, TEXT), TEXT,
                Theme.argb(Theme.mix(Theme.TEXT_DIM, Theme.TEXT, 0.45f + 0.55f * hover), 1f), 0);
        float lx = x0 + 78f;
        float lw = w - 78f - 38f;
        Gfx.strip(lx, cy - 1f, lw, 2f, t -> Theme.argb(Theme.mix(Theme.accentDark(), Theme.accent2(), t), 1f));
        float knob = lx + lw * clamp(Theme.hue, 0f, 1f);
        Gfx.circle(knob, cy, 4f, Theme.argb(0xFFFFFF, 1f));
        Gfx.circle(knob, cy, 2.4f, Theme.argb(Theme.accent(), 1f));
        Gfx.roundRect(x0 + w - 32f, cy - 5f, 10f, 10f, 3f, Theme.argb(Theme.accent(), 1f));
        Gfx.chevron(x0 + w - 13f, cy, 7f, open > 0.5f ? 2 : 0, 1.2f, Theme.argb(Theme.TEXT_DIM, 1f));
        if (shown) {
            hits.add(new Hit(x0, y, w, ROW, b -> themeOpen = !themeOpen, null));
        }
        y += ROW;

        if (open > 0.02f) {
            float h = THEME_BODY * open;
            Gfx.pushScissor(p.x, y, p.w, h);
            float fade = Gfx.fade;
            Gfx.fade = fade * open;
            float sx = x0 + 12f;
            float sw = w - 24f;
            float by = y;
            Gfx.text("Custom color", sx, by + 5f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
            boolean hvReset = over(x0 + w - 56f, by, 44f, 16f) && shown;
            Gfx.textRight("RESET", x0 + w - 12f, by + 5.5f, 8.5f, Theme.argb(hvReset ? Theme.TEXT : Theme.TEXT_DIM, 1f), 0);
            if (shown) {
                hits.add(new Hit(x0 + w - 56f, by, 44f, 16f, b -> Theme.resetColor(), null));
            }
            slider(p, sx, by + 25f, sw, Theme.hue, t -> java.awt.Color.HSBtoRGB(t, 1f, 1f) & 0xFFFFFF, v -> Theme.hue = v, "th");
            by += 34f;
            Gfx.text("Saturation", sx, by + 5f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
            slider(p, sx, by + 25f, sw, Theme.saturation,
                    t -> Theme.mix(0xE8E8EE, java.awt.Color.HSBtoRGB(Theme.hue, 1f, Theme.vibrance) & 0xFFFFFF, t),
                    v -> Theme.saturation = v, "ts");
            by += 34f;
            Gfx.text("Vibrance", sx, by + 5f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
            slider(p, sx, by + 25f, sw, Theme.vibrance,
                    t -> Theme.mix(0x101014, java.awt.Color.HSBtoRGB(Theme.hue, Theme.saturation, 1f) & 0xFFFFFF, t),
                    v -> Theme.vibrance = Math.max(0.15f, v), "tv");
            Gfx.fade = fade;
            Gfx.popScissor();
            y += h;
        }

        // rebind GUI
        boolean listening = bindingGui;
        cy = y + ROW / 2f;
        Gfx.text("Rebind GUI", x0 + 12f, textY(cy, TEXT), TEXT, Theme.argb(Theme.TEXT_DIM, 1f), 0);
        String label = listening ? "press a key..." : keyName(Theme.guiKey);
        float bw = Math.max(54f, Gfx.width(label, 9f) + 16f);
        float bx = x0 + w - 8f - bw;
        boolean hv = over(bx, cy - 8f, bw, 16f) && shown;
        Gfx.roundRect(bx, cy - 8f, bw, 16f, 4f, Theme.argb(listening ? Theme.accent() : Theme.CIRCLE, listening ? 0.4f : 1f));
        if (hv) {
            Gfx.roundOutline(bx, cy - 8f, bw, 16f, 4f, 0.8f, Theme.argb(Theme.accent(), 0.8f));
        }
        Gfx.textCentered(label, bx + bw / 2f, textY(cy, 9f), 9f, Theme.argb(listening ? Theme.TEXT : Theme.TEXT_DIM, 1f), 0);
        if (shown) {
            hits.add(new Hit(bx, cy - 8f, bw, 16f, b -> {
                bindingGui = true;
                bindingModule = null;
            }, null));
        }
    }

    // ------------------------------------------------------------ components

    private void toggle(float x, float y, float on) {
        float w = 22f;
        float h = 10f;
        int off = Theme.argb(Theme.TRACK, 1f);
        int onc = Theme.argb(Theme.accent(), 1f);
        Gfx.roundRect(x, y, w, h, h / 2f, Gfx.lerpArgb(off, onc, on));
        float kx = x + 5f + (w - 10f) * on;
        Gfx.circle(kx, y + h / 2f, 3.4f, Theme.argb(0xFFFFFF, 1f));
    }

    private interface Shade {
        int at(float t);
    }

    private interface FloatSetter {
        void set(float v);
    }

    /** A horizontal slider. track == null draws a plain accent-filled track. */
    private void slider(Panel p, float x, float y, float w, float value, final Shade track,
                        final FloatSetter setter, Object id) {
        float h = 4f;
        float v = clamp(value, 0f, 1f);
        final String sid = String.valueOf(id);
        boolean hv = (over(x - 4f, y - 6f, w + 8f, 16f) && inView(p)) || (dragging != null && sid.equals(pressedKey));
        float k = smooth("sl" + sid, hv ? 1f : 0f, 18f);
        if (track == null) {
            Gfx.roundRect(x, y, w, h, h / 2f, Theme.argb(Theme.TRACK, 1f));
            if (v > 0.001f) {
                Gfx.roundRectGradient(x, y, Math.max(h, w * v), h, h / 2f, Theme.argb(Theme.accent(), 1f), Theme.argb(Theme.accent2(), 1f));
            }
        } else {
            Gfx.strip(x, y, w, h, t -> Theme.argb(track.at(t), 1f));
        }
        float kx = x + w * v;
        Gfx.circle(kx, y + h / 2f, 5.2f + 1f * k, Theme.argb(0x000000, 0.35f));
        Gfx.circle(kx, y + h / 2f, 4.4f + 0.8f * k, Theme.argb(0xFFFFFF, 1f));
        final float fx = x;
        final float fw = w;
        if (inView(p)) {
            hits.add(new Hit(x - 4f, y - 6f, w + 8f, 16f, b -> pressedKey = sid,
                    m -> setter.set(clamp((m - fx) / fw, 0f, 1f))));
        }
    }

    private void scrollbar(Panel p, float x, float y, float h) {
        if (p.contentHeight <= p.viewHeight + 1f || h < 20f) {
            return;
        }
        float ratio = p.viewHeight / p.contentHeight;
        float th = Math.max(16f, h * ratio);
        float maxScroll = p.contentHeight - p.viewHeight;
        float ty = y + (h - th) * (maxScroll <= 0f ? 0f : p.scroll / maxScroll);
        Gfx.roundRect(x, ty + 2f, 2f, th - 4f, 1f, Theme.argb(0xFFFFFF, 0.25f));
    }

    private void clampScroll(Panel p) {
        float max = Math.max(0f, p.contentHeight - p.viewHeight);
        p.scroll = clamp(p.scroll, 0f, max);
    }

    // ----------------------------------------------------------------- input

    private void startPanelDrag(Panel p) {
        draggingPanel = p;
        dragOffX = mx - p.x;
        dragOffY = my - p.y;
    }

    /** Runs every frame: follows the live cursor and ends the drag the moment the button is up. */
    private void pollDrag() {
        if (draggingPanel == null && dragging == null) {
            return;
        }
        if (!Mouse.isButtonDown(0)) {
            endDrag();
            return;
        }
        if (draggingPanel != null) {
            draggingPanel.x = clamp(mx - dragOffX, 0f, width - 40f);
            draggingPanel.y = clamp(my - dragOffY, 0f, height - 30f);
        } else {
            dragging.run(mx);
        }
    }

    private void endDrag() {
        dragging = null;
        draggingPanel = null;
        pressedKey = null;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        if (bindingModule != null || bindingGui) {
            // any mouse click cancels the key capture
            bindingModule = null;
            bindingGui = false;
            return;
        }
        // hit-test against the cursor position of this event (hits were recorded last frame)
        float cx = mouseX;
        float cy = mouseY;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.contains(cx, cy)) {
                if (h.click != null) {
                    h.click.run(button);
                }
                if (h.drag != null && button == 0) {
                    dragging = h.drag;
                    h.drag.run(mx);
                }
                return;
            }
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        endDrag();
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            Panel target = null;
            if (scrollArea(modulesPanel)) {
                target = modulesPanel;
            } else if (scrollArea(settingsPanel)) {
                target = settingsPanel;
            }
            if (target != null) {
                target.scroll -= Math.signum(wheel) * 22f;
                clampScroll(target);
            }
        }
    }

    private boolean scrollArea(Panel p) {
        float top = p.y + HEAD_H + GAP;
        return mx >= p.x && mx <= p.x + p.w && my >= top && my <= top + p.viewHeight * p.openAmt;
    }

    @Override
    protected void keyTyped(char typed, int code) throws IOException {
        if (bindingGui) {
            if (code != Keyboard.KEY_ESCAPE) {
                Theme.guiKey = code;
            }
            bindingGui = false;
            return;
        }
        if (bindingModule != null) {
            if (code == Keyboard.KEY_ESCAPE || code == Keyboard.KEY_BACK || code == Keyboard.KEY_DELETE) {
                bindingModule.key = 0;
            } else {
                bindingModule.key = code;
            }
            bindingModule = null;
            return;
        }
        if (code == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(null);
        } else if (code == Theme.guiKey) {
            // The very key press that opened the menu is delivered to the new screen as well (and a held
            // key repeats): ignore those, otherwise the menu closes again at once and "rarely opens".
            if (Keyboard.isRepeatEvent() || System.currentTimeMillis() - openedAt < 250L) {
                return;
            }
            mc.displayGuiScreen(null);
        }
    }
}
