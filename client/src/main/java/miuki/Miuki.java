package miuki;

import miuki.config.Config;
import miuki.inject.Log;
import miuki.module.EspModule;
import miuki.module.FastPlaceModule;
import miuki.module.SilentAuraModule;
import miuki.module.Module;
import miuki.module.NametagsModule;
import miuki.module.Projection;
import miuki.module.ScaffoldModule;
import miuki.module.SprintModule;
import miuki.module.TracersModule;
import net.minecraft.util.MovementInput;
import miuki.ui.ClickGui;
import miuki.ui.Gfx;
import miuki.ui.Theme;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import org.lwjgl.input.Keyboard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The client. Created once on the game thread by the bootstrap, after injection. */
public final class Miuki {
    public static final String NAME = "miuki";
    public static final String VERSION = "1.0";
    public static final List<Module> modules = new ArrayList<Module>();
    public static EspModule esp;
    public static ScaffoldModule scaffold;
    public static NametagsModule nametags;
    public static TracersModule tracers;
    public static SprintModule sprint;
    public static SilentAuraModule silentAura;
    public static FastPlaceModule fastPlace;
    /** Set while the client itself changes a key binding state, so key hooks ignore it. */
    public static volatile boolean internalKeys;
    private static boolean openGuiOnTick;
    private static long startedAt;
    /** When the menu was last closed; used so the key press that closes it cannot reopen it. */
    public static volatile long guiClosedAt;
    private static boolean guiKeyWasDown;

    public Miuki() {
        modules.clear();
        esp = new EspModule();
        scaffold = new ScaffoldModule();
        nametags = new NametagsModule();
        tracers = new TracersModule();
        sprint = new SprintModule();
        silentAura = new SilentAuraModule();
        fastPlace = new FastPlaceModule();
        Collections.addAll(modules, esp, scaffold, nametags, tracers, sprint, silentAura, fastPlace);
        Config.load();
        // build the font atlases now, on the game thread, so the first open of the menu does not hitch
        try {
            Gfx.warmUp();
        } catch (Throwable t) {
            Log.swallowed(t);
        }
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

    /**
     * Opens the menu on a fresh press of the GUI key. Runs every rendered frame and every tick, so a
     * short tap is never missed (key events alone are only handled once per 50 ms tick, and the
     * KeyBinding hook is not reached for every key event on every launcher).
     */
    private static void pollGuiKey() {
        Minecraft mc = Minecraft.getMinecraft();
        boolean down = Theme.guiKey > 0 && Keyboard.isKeyDown(Theme.guiKey);
        boolean fresh = down && !guiKeyWasDown;
        guiKeyWasDown = down;
        if (fresh && mc.currentScreen == null && System.currentTimeMillis() - guiClosedAt > 350L) {
            openGui();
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
        pollGuiKey();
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
            // the press that just closed the menu is still being dispatched: do not bounce it back open
            if (System.currentTimeMillis() - guiClosedAt > 350L) {
                openGui();
            }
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

    // ------------------------------------------------------------ scaffold hooks

    public static void onMoveInput(MovementInput input) {
        if (scaffold != null && scaffold.isEnabled()) {
            scaffold.onMoveInput(input);
        }
    }

    public static void onWalkPre() {
        if (scaffold != null && scaffold.isEnabled()) {
            scaffold.onWalkPre();
        }
        if (silentAura != null && silentAura.isEnabled()) {
            silentAura.onWalkPre();
        }
    }

    public static void onWalkPost() {
        if (scaffold != null && scaffold.isEnabled()) {
            scaffold.onWalkPost();
        }
        if (silentAura != null && silentAura.isEnabled()) {
            silentAura.onWalkPost();
        }
    }

    public static void onRenderEntityPre(Object entity) {
        if (scaffold != null) {
            scaffold.onRenderEntityPre(entity);
        }
        if (silentAura != null) {
            silentAura.onRenderEntityPre(entity);
        }
    }

    public static void onRenderEntityPost() {
        if (scaffold != null) {
            scaffold.onRenderEntityPost();
        }
        if (silentAura != null) {
            silentAura.onRenderEntityPost();
        }
    }

    public static void onRender3D(float partialTicks) {
        // the 2D modules (nametags, tracers) project world points with this frame's matrices
        if (nametags.isEnabled() || tracers.isEnabled()) {
            Projection.capture(partialTicks);
        }
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onRender3D(partialTicks);
            }
        }
    }

    public static void onRender2D() {
        Minecraft mc = Minecraft.getMinecraft();
        pollGuiKey();
        for (Module m : modules) {
            if (m.isEnabled()) {
                m.onRender2D();
            }
        }
        Projection.invalidate();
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
