package miuki.ui;

import miuki.Miuki;
import miuki.config.Config;
import miuki.module.Module;
import miuki.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The menu. Two draggable panels: the module list and a Settings panel that follows the
 * look of a phone-style settings page (pages, hue / saturation / vibrance sliders, rebind).
 * Drawing is immediate mode; every frame records the clickable areas it drew.
 */
public final class ClickGui extends GuiScreen {
    private static final float ROW = 22f;
    private static final float HEAD = 26f;
    private static final float TEXT = 10f;

    // ---------------------------------------------------------------- state

    private static final class Panel {
        float x;
        float y;
        final float w;
        float scroll;
        float contentHeight;
        float viewHeight;

        Panel(float x, float y, float w) {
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
        final Panel panel;

        Hit(Panel panel, float x, float y, float w, float h, Click click, Drag drag) {
            this.panel = panel;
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

    private static Panel modulesPanel = new Panel(40, 40, 176);
    private static Panel settingsPanel = new Panel(232, 40, 176);
    private static int page; // 0 root, 1 general, 2 gui, 3 config
    private static boolean themeOpen = true;

    private final List<Hit> hits = new ArrayList<Hit>();
    private final Map<Object, Float> anim = new HashMap<Object, Float>();
    private Drag dragging;
    private Panel draggingPanel;
    private float dragOffX;
    private float dragOffY;
    private Hit pressedHit;
    private Setting.Color openColor;
    private Module bindingModule;
    private boolean bindingGui;
    private long openedAt;
    private long lastFrame;
    private float mx;
    private float my;

    // ----------------------------------------------------------- lifecycle

    @Override
    public void initGui() {
        openedAt = System.currentTimeMillis();
        lastFrame = openedAt;
        ScaledResolution sr = new ScaledResolution(Minecraft.getMinecraft());
        if (modulesPanel.x > sr.getScaledWidth() - 60) {
            modulesPanel.x = 40;
        }
        if (settingsPanel.x > sr.getScaledWidth() - 60) {
            settingsPanel.x = 232;
        }
    }

    @Override
    public void onGuiClosed() {
        if (Theme.saveOnClose) {
            Config.save();
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    // -------------------------------------------------------------- helpers

    private float smooth(Object key, float target, float speed) {
        Float cur = anim.get(key);
        float value = cur == null ? target : cur;
        value += (target - value) * Math.min(1f, speed * dt);
        if (Math.abs(target - value) < 0.002f) {
            value = target;
        }
        anim.put(key, value);
        return value;
    }

    private float dt = 0.016f;

    private boolean over(float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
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
        mx = mouseX;
        my = mouseY;
        hits.clear();

        float open = Math.min(1f, (now - openedAt) / 220f);
        open = 1f - (1f - open) * (1f - open);
        Gfx.fade = open;
        Gfx.begin2D();
        Gfx.clearScissors();
        if (Theme.dim) {
            Gfx.rectGradientV(0, 0, width, height, Theme.argb(0x000000, 0.28f), Theme.argb(Theme.mix(0x000000, Theme.accent(), 0.25f), 0.42f));
        }

        drawModulesPanel();
        drawSettingsPanel();

        Gfx.clearScissors();
        Gfx.fade = 1f;
        Gfx.end2D();
    }

    private void panelFrame(Panel p, float height) {
        float r = Theme.radius;
        if (Theme.glow) {
            Gfx.shadow(p.x, p.y, p.w, height, r, 12f, Theme.accent(), 0.9f);
        }
        Gfx.roundRect(p.x, p.y, p.w, height, r, Theme.argb(Theme.panel(), Theme.opacity));
        Gfx.roundOutline(p.x, p.y, p.w, height, r, 0.6f, Theme.argb(0xFFFFFF, 0.07f));
    }

    private float viewHeightFor(Panel p, float content) {
        float max = height - p.y - 14f;
        return Math.max(60f, Math.min(content, max - HEAD));
    }

    // ---------------------------------------------------------- modules panel

    private void drawModulesPanel() {
        Panel p = modulesPanel;
        float content = 6f;
        for (Module m : Miuki.modules) {
            content += ROW + moduleDrawerHeight(m) * smoothOpen(m);
        }
        content += 6f;
        p.contentHeight = content;
        p.viewHeight = viewHeightFor(p, content);
        float total = HEAD + p.viewHeight;
        panelFrame(p, total);

        // header
        Gfx.circle(p.x + 13f, p.y + HEAD / 2f, 3.2f, Theme.argb(Theme.accent(), 1f));
        Gfx.text(Miuki.NAME, p.x + 22f, p.y + 8f, 11f, Theme.argb(Theme.TEXT, 1f), 1);
        Gfx.textRight("Visuals", p.x + p.w - 10f, p.y + 9f, 9f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
        Gfx.rect(p.x + 8f, p.y + HEAD - 0.5f, p.w - 16f, 0.5f, Theme.argb(0xFFFFFF, 0.08f));
        final Panel pp = p;
        hits.add(new Hit(p, p.x, p.y, p.w, HEAD, b -> startPanelDrag(pp), null));

        float vx = p.x;
        float vy = p.y + HEAD;
        Gfx.pushScissor(vx, vy, p.w, p.viewHeight);
        float y = vy + 6f - p.scroll;
        for (Module m : Miuki.modules) {
            y = drawModule(p, m, vx, y);
        }
        Gfx.popScissor();
        clampScroll(p);
        scrollbar(p, vx + p.w - 4f, vy, p.viewHeight);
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
        return h + ROW + 6f; // bind row + padding
    }

    private float settingHeight(Setting s) {
        if (s instanceof Setting.Num) {
            return 30f;
        }
        if (s instanceof Setting.Color) {
            Float a = anim.get(s);
            float open = a == null ? 0f : a;
            return 22f + 58f * open;
        }
        return 22f;
    }

    private float drawModule(Panel p, Module m, float x, float y) {
        float open = smoothOpen(m);
        float on = smooth(m.name + "#on", m.isEnabled() ? 1f : 0f, 14f);
        float hover = smooth(m.name + "#hover", over(x + 6f, y, p.w - 12f, ROW) && inView(p) ? 1f : 0f, 18f);

        Gfx.roundRect(x + 6f, y + 1f, p.w - 12f, ROW - 2f, 5f,
                Theme.argb(0xFFFFFF, 0.05f * hover + 0.07f * on));
        Gfx.text(m.name, x + 15f, y + 6.5f, TEXT, Theme.argb(Theme.mix(Theme.TEXT_DIM, Theme.TEXT, Math.max(on, hover * 0.8f)), 1f), 0);
        // chevron
        Gfx.chevron(x + p.w - 42f, y + ROW / 2f, 7f, open > 0.5f ? 3 : 2, 1.1f, Theme.argb(Theme.TEXT_DIM, 1f));
        toggle(x + p.w - 32f, y + 6f, on);
        final Module mod = m;
        if (inView(p)) {
            hits.add(new Hit(p, x + p.w - 36f, y, 30f, ROW, b -> mod.toggle(), null));
            hits.add(new Hit(p, x + 6f, y, p.w - 42f, ROW, b -> mod.expanded = !mod.expanded, null));
        }
        y += ROW;

        float drawer = moduleDrawerHeight(m) * open;
        if (drawer > 0.5f) {
            Gfx.pushScissor(x, y, p.w, drawer);
            float sy = y + 2f;
            Gfx.rect(x + 14f, y, 1f, Math.max(0f, moduleDrawerHeight(m) - 8f), Theme.argb(Theme.accent(), 0.35f * open));
            float fade = Gfx.fade;
            Gfx.fade = fade * open;
            for (Setting s : m.settings) {
                if (!s.isVisible()) {
                    continue;
                }
                sy = drawSetting(p, s, x + 22f, sy, p.w - 34f);
            }
            sy = drawBindRow(p, m, x + 22f, sy, p.w - 34f);
            Gfx.fade = fade;
            Gfx.popScissor();
        }
        return y + drawer;
    }

    private boolean inView(Panel p) {
        return my >= p.y + HEAD && my <= p.y + HEAD + p.viewHeight;
    }

    private float drawBindRow(Panel p, Module m, float x, float y, float w) {
        boolean listening = bindingModule == m;
        Gfx.text("Bind", x, y + 6f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
        String label = listening ? "press a key..." : keyName(m.key);
        float bw = Gfx.width(label, 9f) + 14f;
        float bx = x + w - bw;
        Gfx.roundRect(bx, y + 3f, bw, 15f, 4f, Theme.argb(listening ? Theme.accent() : Theme.panelLight(), listening ? 0.35f : 1f));
        Gfx.textCentered(label, bx + bw / 2f, y + 6.3f, 9f, Theme.argb(Theme.TEXT, 1f), 0);
        final Module mod = m;
        if (inView(p)) {
            hits.add(new Hit(p, bx, y + 3f, bw, 15f, b -> {
                bindingModule = mod;
                bindingGui = false;
            }, null));
        }
        return y + ROW;
    }

    private float drawSetting(Panel p, Setting s, float x, float y, float w) {
        float h = settingHeight(s);
        if (s instanceof Setting.Bool) {
            final Setting.Bool b = (Setting.Bool) s;
            float on = smooth(b, b.value ? 1f : 0f, 16f);
            Gfx.text(b.name, x, y + 6f, 9.5f, Theme.argb(Theme.mix(Theme.TEXT_DIM, Theme.TEXT, on), 1f), 0);
            toggle(x + w - 22f, y + 5f, on);
            if (inView(p)) {
                hits.add(new Hit(p, x, y, w, 22f, c -> b.value = !b.value, null));
            }
        } else if (s instanceof Setting.Num) {
            final Setting.Num n = (Setting.Num) s;
            Gfx.text(n.name, x, y + 4f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
            Gfx.textRight(n.display(), x + w, y + 4f, 9.5f, Theme.argb(Theme.TEXT, 1f), 0);
            slider(p, x, y + 19f, w, (float) n.ratio(), null, v -> n.set(n.min + (n.max - n.min) * v), n);
        } else if (s instanceof Setting.Mode) {
            final Setting.Mode md = (Setting.Mode) s;
            Gfx.text(md.name, x, y + 6f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
            String label = md.get();
            float bw = Gfx.width(label, 9f) + 22f;
            float bx = x + w - bw;
            boolean hv = over(bx, y + 3f, bw, 15f) && inView(p);
            Gfx.roundRect(bx, y + 3f, bw, 15f, 4f, Theme.argb(Theme.panelLight(), 1f));
            if (hv) {
                Gfx.roundOutline(bx, y + 3f, bw, 15f, 4f, 0.8f, Theme.argb(Theme.accent(), 0.7f));
            }
            Gfx.chevron(bx + 6f, y + 10.5f, 5f, 1, 1f, Theme.argb(Theme.TEXT_DIM, 1f));
            Gfx.chevron(bx + bw - 6f, y + 10.5f, 5f, 0, 1f, Theme.argb(Theme.TEXT_DIM, 1f));
            Gfx.textCentered(label, bx + bw / 2f, y + 6.3f, 9f, Theme.argb(Theme.TEXT, 1f), 0);
            if (inView(p)) {
                hits.add(new Hit(p, bx, y + 3f, bw, 15f, c -> {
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
                hits.add(new Hit(p, x, y, w, 22f, b -> openColor = openColor == c ? null : c, null));
            }
            if (open > 0.02f) {
                float fade = Gfx.fade;
                Gfx.fade = fade * open;
                float sy = y + 22f;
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
        float content = pageHeight() + themeHeight();
        p.contentHeight = content;
        p.viewHeight = viewHeightFor(p, content);
        panelFrame(p, HEAD + p.viewHeight);

        // header: back / logo, title, close
        String title = page == 0 ? "Settings" : page == 1 ? "General" : page == 2 ? "GUI" : "Config";
        float bx = p.x + 8f;
        boolean back = page != 0;
        boolean hvBack = over(bx, p.y + 4f, 18f, 18f);
        Gfx.roundRect(bx, p.y + 4f, 18f, 18f, 5f, Theme.argb(0xFFFFFF, hvBack ? 0.12f : 0.06f));
        if (back) {
            Gfx.chevron(bx + 9f, p.y + 13f, 8f, 1, 1.3f, Theme.argb(Theme.TEXT, 1f));
            hits.add(new Hit(p, bx, p.y + 4f, 18f, 18f, b -> page = 0, null));
        } else {
            Gfx.chevron(bx + 9f, p.y + 13f, 8f, 1, 1.3f, Theme.argb(Theme.TEXT_DIM, 0.6f));
        }
        Gfx.text(title, p.x + 32f, p.y + 8f, 11f, Theme.argb(Theme.TEXT, 1f), 1);
        float cx = p.x + p.w - 17f;
        boolean hvX = over(cx - 9f, p.y + 4f, 18f, 18f);
        Gfx.cross(cx, p.y + 13f, 7f, 1.2f, Theme.argb(hvX ? Theme.TEXT : Theme.TEXT_DIM, 1f));
        hits.add(new Hit(p, cx - 9f, p.y + 4f, 18f, 18f, b -> mc.displayGuiScreen(null), null));
        Gfx.rect(p.x + 8f, p.y + HEAD - 0.5f, p.w - 16f, 0.5f, Theme.argb(0xFFFFFF, 0.08f));
        hits.add(new Hit(p, p.x + 28f, p.y, p.w - 58f, HEAD, b -> startPanelDrag(settingsPanel), null));

        float vx = p.x;
        float vy = p.y + HEAD;
        Gfx.pushScissor(vx, vy, p.w, p.viewHeight);
        float y = vy - p.scroll;
        y = drawPage(p, vx, y);
        drawTheme(p, vx, y);
        Gfx.popScissor();
        clampScroll(p);
        scrollbar(p, vx + p.w - 4f, vy, p.viewHeight);
    }

    private float pageHeight() {
        switch (page) {
            case 0:
                return 4f + 3 * ROW + 6f;
            case 1:
                return 4f + 4 * ROW + 6f;
            case 2:
                return 4f + 30f + 30f + 3 * ROW + 6f;
            default:
                return 4f + 3 * ROW + 6f;
        }
    }

    private float themeHeight() {
        float open = themeOpen ? 1f : 0f;
        Float a = anim.get("themeOpen");
        if (a != null) {
            open = a;
        }
        return 12f + ROW + (3 * 32f + 8f) * open + ROW + 8f;
    }

    private float navRow(Panel p, float x, float y, String label, final int target) {
        boolean hv = over(x + 6f, y, p.w - 12f, ROW) && inView(p);
        float k = smooth("nav" + label, hv ? 1f : 0f, 18f);
        Gfx.roundRect(x + 6f, y + 1f, p.w - 12f, ROW - 2f, 5f, Theme.argb(0xFFFFFF, 0.06f * k));
        Gfx.text(label, x + 14f, y + 6.5f, TEXT, Theme.argb(Theme.mix(Theme.TEXT_DIM, Theme.TEXT, 0.4f + 0.6f * k), 1f), 0);
        Gfx.chevron(x + p.w - 18f, y + ROW / 2f, 7f, 0, 1.1f, Theme.argb(Theme.TEXT_DIM, 1f));
        if (inView(p)) {
            hits.add(new Hit(p, x + 6f, y, p.w - 12f, ROW, b -> page = target, null));
        }
        return y + ROW;
    }

    private float switchRow(Panel p, float x, float y, String label, final boolean[] value, final Runnable after) {
        float on = smooth("sw" + label, value[0] ? 1f : 0f, 16f);
        Gfx.text(label, x + 14f, y + 6.5f, 9.5f + 0.5f, Theme.argb(Theme.mix(Theme.TEXT_DIM, Theme.TEXT, 0.4f + 0.6f * on), 1f), 0);
        toggle(x + p.w - 36f, y + 6f, on);
        if (inView(p)) {
            hits.add(new Hit(p, x + 6f, y, p.w - 12f, ROW, b -> {
                value[0] = !value[0];
                after.run();
            }, null));
        }
        return y + ROW;
    }

    private float drawPage(Panel p, float x, float y) {
        y += 4f;
        if (page == 0) {
            y = navRow(p, x, y, "General", 1);
            y = navRow(p, x, y, "GUI", 2);
            y = navRow(p, x, y, "Config", 3);
        } else if (page == 1) {
            y = switchRow(p, x, y, "Watermark", new boolean[]{Theme.watermark}, () -> Theme.watermark = !Theme.watermark);
            y = switchRow(p, x, y, "Dim background", new boolean[]{Theme.dim}, () -> Theme.dim = !Theme.dim);
            y = switchRow(p, x, y, "Save on close", new boolean[]{Theme.saveOnClose}, () -> Theme.saveOnClose = !Theme.saveOnClose);
            Gfx.text("miuki " + Miuki.VERSION, x + 14f, y + 7f, 9f, Theme.argb(Theme.TEXT_DIM, 0.7f), 0);
            y += ROW;
        } else if (page == 2) {
            y = labeledSlider(p, x, y, "Panel opacity", Theme.opacity, 0.35f, 1f, v -> Theme.opacity = v, "op");
            y = labeledSlider(p, x, y, "Corner radius", Theme.radius, 0f, 14f, v -> Theme.radius = v, "rad");
            y = switchRow(p, x, y, "Glow", new boolean[]{Theme.glow}, () -> Theme.glow = !Theme.glow);
            y = switchRow(p, x, y, "Animated hue", new boolean[]{Theme.rainbow}, () -> Theme.rainbow = !Theme.rainbow);
            y = switchRow(p, x, y, "Dim background", new boolean[]{Theme.dim}, () -> Theme.dim = !Theme.dim);
        } else {
            y = buttonRow(p, x, y, "Save config", () -> Config.save());
            y = buttonRow(p, x, y, "Load config", () -> Config.load());
            y = buttonRow(p, x, y, "Reset menu theme", () -> {
                Theme.resetColor();
                Theme.opacity = 0.94f;
                Theme.radius = 8f;
            });
        }
        return y + 6f;
    }

    private float buttonRow(Panel p, float x, float y, String label, final Runnable action) {
        boolean hv = over(x + 8f, y + 1f, p.w - 16f, ROW - 2f) && inView(p);
        float k = smooth("btn" + label, hv ? 1f : 0f, 18f);
        Gfx.roundRect(x + 8f, y + 1f, p.w - 16f, ROW - 2f, 5f, Theme.argb(Theme.mix(0x2A2C34, Theme.accent(), 0.35f * k), 1f));
        Gfx.textCentered(label, x + p.w / 2f, y + 6.5f, 9.5f, Theme.argb(Theme.TEXT, 1f), 0);
        if (inView(p)) {
            hits.add(new Hit(p, x + 8f, y + 1f, p.w - 16f, ROW - 2f, b -> action.run(), null));
        }
        return y + ROW;
    }

    private interface FloatSink {
        void set(float v);
    }

    private float labeledSlider(Panel p, float x, float y, String label, float value, float min, float max,
                                final FloatSink sink, String id) {
        Gfx.text(label, x + 14f, y + 3f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
        String shown = max <= 1f ? Math.round(value * 100f) + "%" : String.valueOf(Math.round(value));
        Gfx.textRight(shown, x + p.w - 14f, y + 3f, 9.5f, Theme.argb(Theme.TEXT, 1f), 0);
        final float lo = min;
        final float hi = max;
        slider(p, x + 14f, y + 19f, p.w - 28f, (value - min) / (max - min), null, v -> sink.set(lo + (hi - lo) * v), id);
        return y + 30f;
    }

    private void drawTheme(Panel p, float x, float y) {
        y += 4f;
        Gfx.rect(x + 8f, y, p.w - 16f, 0.5f, Theme.argb(0xFFFFFF, 0.08f));
        y += 8f;
        // "GUI Theme" row with the gradient line and a swatch, like the reference
        float open = smooth("themeOpen", themeOpen ? 1f : 0f, 12f);
        Gfx.text("GUI Theme", x + 14f, y + 6.5f, TEXT, Theme.argb(Theme.TEXT, 1f), 0);
        Gfx.chevron(x + 70f, y + ROW / 2f, 6f, open > 0.5f ? 3 : 2, 1.1f, Theme.argb(Theme.TEXT_DIM, 1f));
        float lx = x + 84f;
        float lw = p.w - 84f - 34f;
        Gfx.strip(lx, y + ROW / 2f - 1f, lw, 2f, t -> Theme.argb(Theme.mix(Theme.accentDark(), Theme.accent2(), t), 1f));
        float knob = lx + lw * Math.max(0f, Math.min(1f, Theme.hue));
        Gfx.circle(knob, y + ROW / 2f, 4f, Theme.argb(0xFFFFFF, 1f));
        Gfx.circle(knob, y + ROW / 2f, 2.4f, Theme.argb(Theme.accent(), 1f));
        Gfx.roundRect(x + p.w - 26f, y + 5f, 12f, 12f, 3f, Theme.argb(Theme.accent(), 1f));
        if (inView(p)) {
            hits.add(new Hit(p, x + 8f, y, 70f, ROW, b -> themeOpen = !themeOpen, null));
        }
        y += ROW;

        if (open > 0.02f) {
            float h = (3 * 32f + 8f) * open;
            Gfx.pushScissor(x, y, p.w, h);
            float fade = Gfx.fade;
            Gfx.fade = fade * open;
            float sx = x + 14f;
            float sw = p.w - 28f;
            Gfx.text("Custom color", sx, y + 2f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
            boolean hvReset = over(x + p.w - 56f, y, 44f, 14f) && inView(p);
            Gfx.textRight("RESET", x + p.w - 14f, y + 2.5f, 8.5f, Theme.argb(hvReset ? Theme.TEXT : Theme.TEXT_DIM, 1f), 0);
            if (inView(p)) {
                hits.add(new Hit(p, x + p.w - 56f, y, 44f, 14f, b -> Theme.resetColor(), null));
            }
            slider(p, sx, y + 19f, sw, Theme.hue, t -> java.awt.Color.HSBtoRGB(t, 1f, 1f) & 0xFFFFFF, v -> Theme.hue = v, "th");
            y += 32f;
            Gfx.text("Saturation", sx, y + 2f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
            slider(p, sx, y + 19f, sw, Theme.saturation, t -> Theme.mix(0xE8E8EE, java.awt.Color.HSBtoRGB(Theme.hue, 1f, Theme.vibrance) & 0xFFFFFF, t), v -> Theme.saturation = v, "ts");
            y += 32f;
            Gfx.text("Vibrance", sx, y + 2f, 9.5f, Theme.argb(Theme.TEXT_DIM, 1f), 0);
            slider(p, sx, y + 19f, sw, Theme.vibrance, t -> Theme.mix(0x101014, java.awt.Color.HSBtoRGB(Theme.hue, Theme.saturation, 1f) & 0xFFFFFF, t), v -> Theme.vibrance = Math.max(0.15f, v), "tv");
            y += 32f + 8f;
            Gfx.fade = fade;
            Gfx.popScissor();
            y = y - (3 * 32f + 8f) + h;
        }

        // rebind GUI
        boolean listening = bindingGui;
        Gfx.text("Rebind GUI", x + 14f, y + 6.5f, TEXT, Theme.argb(Theme.TEXT, 1f), 0);
        String label = listening ? "press a key..." : keyName(Theme.guiKey);
        float bw = Math.max(54f, Gfx.width(label, 9f) + 16f);
        float bx = x + p.w - 12f - bw;
        boolean hv = over(bx, y + 3f, bw, 16f) && inView(p);
        Gfx.roundRect(bx, y + 3f, bw, 16f, 4f, Theme.argb(listening ? Theme.accent() : Theme.panelLight(), listening ? 0.4f : 1f));
        if (hv) {
            Gfx.roundOutline(bx, y + 3f, bw, 16f, 4f, 0.8f, Theme.argb(Theme.accent(), 0.8f));
        }
        Gfx.textCentered(label, bx + bw / 2f, y + 6.8f, 9f, Theme.argb(listening ? Theme.TEXT : Theme.TEXT_DIM, 1f), 0);
        if (inView(p)) {
            hits.add(new Hit(p, bx, y + 3f, bw, 16f, b -> {
                bindingGui = true;
                bindingModule = null;
            }, null));
        }
    }

    // ------------------------------------------------------------ components

    private void toggle(float x, float y, float on) {
        float w = 22f;
        float h = 10f;
        int off = Theme.argb(0x3A3D47, 1f);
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
        float v = Math.max(0f, Math.min(1f, value));
        final String sid = String.valueOf(id);
        boolean hv = over(x - 4f, y - 6f, w + 8f, 16f) && inView(p) || (dragging != null && sid.equals(pressedKey));
        float k = smooth("sl" + sid, hv ? 1f : 0f, 18f);
        if (track == null) {
            Gfx.roundRect(x, y, w, h, h / 2f, Theme.argb(0x34363F, 1f));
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
            hits.add(new Hit(p, x - 4f, y - 6f, w + 8f, 16f, b -> pressedKey = sid, m -> {
                setter.set(Math.max(0f, Math.min(1f, (m - fx) / fw)));
            }));
        }
    }

    private String pressedKey;

    private void scrollbar(Panel p, float x, float y, float h) {
        if (p.contentHeight <= p.viewHeight + 1f) {
            return;
        }
        float ratio = p.viewHeight / p.contentHeight;
        float th = Math.max(16f, h * ratio);
        float maxScroll = p.contentHeight - p.viewHeight;
        float ty = y + (h - th) * (maxScroll <= 0f ? 0f : p.scroll / maxScroll);
        Gfx.roundRect(x, ty + 2f, 2f, th - 4f, 1f, Theme.argb(Theme.accent(), 0.55f));
    }

    private void clampScroll(Panel p) {
        float max = Math.max(0f, p.contentHeight - p.viewHeight);
        p.scroll = Math.max(0f, Math.min(max, p.scroll));
    }

    // ----------------------------------------------------------------- input

    private void startPanelDrag(final Panel p) {
        draggingPanel = p;
        dragOffX = mx - p.x;
        dragOffY = my - p.y;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        mx = mouseX;
        my = mouseY;
        if (bindingModule != null || bindingGui) {
            // any mouse click cancels the key capture
            bindingModule = null;
            bindingGui = false;
            return;
        }
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.contains(mouseX, mouseY)) {
                if (h.click != null) {
                    h.click.run(button);
                }
                if (h.drag != null && button == 0) {
                    dragging = h.drag;
                    pressedHit = h;
                    h.drag.run(mouseX);
                }
                return;
            }
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
        mx = mouseX;
        my = mouseY;
        if (draggingPanel != null) {
            draggingPanel.x = Math.max(0, Math.min(width - 40, mouseX - dragOffX));
            draggingPanel.y = Math.max(0, Math.min(height - 30, mouseY - dragOffY));
        } else if (dragging != null) {
            dragging.run(mouseX);
        }
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        dragging = null;
        pressedHit = null;
        pressedKey = null;
        draggingPanel = null;
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) {
            Panel target = null;
            if (mx >= modulesPanel.x && mx <= modulesPanel.x + modulesPanel.w
                    && my >= modulesPanel.y && my <= modulesPanel.y + HEAD + modulesPanel.viewHeight) {
                target = modulesPanel;
            } else if (mx >= settingsPanel.x && mx <= settingsPanel.x + settingsPanel.w
                    && my >= settingsPanel.y && my <= settingsPanel.y + HEAD + settingsPanel.viewHeight) {
                target = settingsPanel;
            }
            if (target != null) {
                target.scroll -= Math.signum(wheel) * 22f;
                clampScroll(target);
            }
        }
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
        if (code == Keyboard.KEY_ESCAPE || code == Theme.guiKey) {
            mc.displayGuiScreen(null);
        }
    }
}
