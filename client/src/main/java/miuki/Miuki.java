package miuki;

import miuki.config.Config;
import miuki.inject.Log;
import miuki.module.EspModule;
import miuki.module.Module;
import miuki.ui.ClickGui;
import miuki.ui.Gfx;
import miuki.ui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The client. Created once on the game thread by the bootstrap, after injection. */
public final class Miuki {
    public static final String NAME = "miuki";
    public static final String VERSION = "1.0";
    public static final List<Module> modules = new ArrayList<Module>();
    public static EspModule esp;
    private static boolean openGuiOnTick;
    private static long startedAt;

    public Miuki() {
        modules.clear();
        esp = new EspModule();
        Collections.addAll(modules, esp);
        Config.load();
        startedAt = System.currentTimeMillis();
        // the menu appears as soon as the injector is done
        openGuiOnTick = true;
        Log.line("miuki " + VERSION + " ready");
    }

    public static synchronized void shutdown() {
        try {
            Minecraft mc = Minecraft.getMinecraft();
            if (mc.currentScreen instanceof ClickGui) {
                mc.displayGuiScreen(null);
            }
            Config.save();
            for (Module m : modules) {
                m.setEnabled(false);
            }
        } catch (Throwable t) {
            Log.swallowed(t);
        }
        modules.clear();
    }

    public static void openGui() {
        Minecraft mc = Minecraft.getMinecraft();
        if (!(mc.currentScreen instanceof ClickGui)) {
            mc.displayGuiScreen(new ClickGui());
        }
    }

    // ----------------------------------------------------------------- events

    public static void onTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (openGuiOnTick && mc.currentScreen != null || openGuiOnTick && mc.theWorld != null) {
            openGuiOnTick = false;
            openGui();
        } else if (openGuiOnTick && System.currentTimeMillis() - startedAt > 4000L) {
            openGuiOnTick = false;
            openGui();
        }
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onTick();
            }
        }
    }

    /** A key went down while no screen was open. */
    public static void onKey(int key) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.currentScreen != null || key <= 0) {
            return;
        }
        if (key == Theme.guiKey) {
            openGui();
            return;
        }
        for (Module m : modules) {
            if (m.key == key) {
                m.toggle();
            }
        }
    }

    /** A key went down inside a screen: only the menus where our key makes sense. */
    public static void onScreenKey(int key) {
        Minecraft mc = Minecraft.getMinecraft();
        if (key == Theme.guiKey && (mc.currentScreen instanceof GuiMainMenu
                || mc.currentScreen instanceof GuiIngameMenu)) {
            openGui();
        }
    }

    public static void onRender3D(float partialTicks) {
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onRender3D(partialTicks);
            }
        }
    }

    public static void onRender2D() {
        Minecraft mc = Minecraft.getMinecraft();
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onRender2D();
            }
        }
        if (Theme.watermark && !(mc.currentScreen instanceof ClickGui)) {
            Gfx.fade = 1f;
            Gfx.begin2D();
            float x = 6f;
            float y = 6f;
            float w = Gfx.width(NAME, 11f, 1) + 16f;
            Gfx.shadow(x, y, w, 17f, 5f, 5f, Theme.accent(), 0.8f);
            Gfx.roundRect(x, y, w, 17f, 5f, Theme.argb(Theme.panel(), 0.85f));
            Gfx.roundRect(x, y + 3f, 2f, 11f, 1f, Theme.argb(Theme.accent(), 1f));
            Gfx.text(NAME, x + 9f, y + 3.5f, 11f, Theme.argb(Theme.TEXT, 1f), 1);
            Gfx.end2D();
        }
    }
}
