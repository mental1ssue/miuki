package miuki.config;

import miuki.Miuki;
import miuki.inject.Log;
import miuki.module.Module;
import miuki.setting.Setting;
import miuki.ui.Theme;
import net.minecraft.client.Minecraft;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

/** Saves the menu theme and every module setting as a plain properties file. */
public final class Config {
    private Config() {
    }

    private static File file() {
        File dir;
        try {
            dir = new File(Minecraft.getMinecraft().mcDataDir, "miuki");
        } catch (Throwable t) {
            dir = new File(System.getProperty("java.io.tmpdir"), "miuki");
        }
        if (!dir.isDirectory() && !dir.mkdirs()) {
            dir = new File(System.getProperty("java.io.tmpdir"), "miuki");
            dir.mkdirs();
        }
        return new File(dir, "config.properties");
    }

    public static void save() {
        try {
            Properties p = new Properties();
            p.setProperty("theme.hue", String.valueOf(Theme.hue));
            p.setProperty("theme.saturation", String.valueOf(Theme.saturation));
            p.setProperty("theme.vibrance", String.valueOf(Theme.vibrance));
            p.setProperty("theme.opacity", String.valueOf(Theme.opacity));
            p.setProperty("theme.radius", String.valueOf(Theme.radius));
            p.setProperty("theme.rainbow", String.valueOf(Theme.rainbow));
            p.setProperty("theme.glow", String.valueOf(Theme.glow));
            p.setProperty("theme.dim", String.valueOf(Theme.dim));
            p.setProperty("theme.watermark", String.valueOf(Theme.watermark));
            p.setProperty("theme.saveOnClose", String.valueOf(Theme.saveOnClose));
            p.setProperty("gui.key", String.valueOf(Theme.guiKey));
            for (Module m : Miuki.modules) {
                p.setProperty(m.name + ".enabled", String.valueOf(m.isEnabled()));
                p.setProperty(m.name + ".key", String.valueOf(m.key));
                for (Setting s : m.settings) {
                    p.setProperty(m.name + "." + s.name, s.save());
                }
            }
            FileOutputStream out = new FileOutputStream(file());
            try {
                p.store(out, "miuki config");
            } finally {
                out.close();
            }
        } catch (Throwable t) {
            Log.swallowed(t);
        }
    }

    public static void load() {
        File f = file();
        if (!f.isFile()) {
            return;
        }
        try {
            Properties p = new Properties();
            FileInputStream in = new FileInputStream(f);
            try {
                p.load(in);
            } finally {
                in.close();
            }
            Theme.hue = f(p, "theme.hue", Theme.hue);
            Theme.saturation = f(p, "theme.saturation", Theme.saturation);
            Theme.vibrance = f(p, "theme.vibrance", Theme.vibrance);
            Theme.opacity = f(p, "theme.opacity", Theme.opacity);
            Theme.radius = f(p, "theme.radius", Theme.radius);
            Theme.rainbow = b(p, "theme.rainbow", Theme.rainbow);
            Theme.glow = b(p, "theme.glow", Theme.glow);
            Theme.dim = b(p, "theme.dim", Theme.dim);
            Theme.watermark = b(p, "theme.watermark", Theme.watermark);
            Theme.saveOnClose = b(p, "theme.saveOnClose", Theme.saveOnClose);
            Theme.guiKey = (int) f(p, "gui.key", Theme.guiKey);
            for (Module m : Miuki.modules) {
                m.setEnabled(b(p, m.name + ".enabled", m.isEnabled()));
                m.key = (int) f(p, m.name + ".key", m.key);
                for (Setting s : m.settings) {
                    String v = p.getProperty(m.name + "." + s.name);
                    if (v != null) {
                        s.load(v);
                    }
                }
            }
        } catch (Throwable t) {
            Log.swallowed(t);
        }
    }

    private static float f(Properties p, String key, float def) {
        try {
            String v = p.getProperty(key);
            return v == null ? def : Float.parseFloat(v);
        } catch (NumberFormatException e) {
            return def;
        }
    }

    private static boolean b(Properties p, String key, boolean def) {
        String v = p.getProperty(key);
        return v == null ? def : Boolean.parseBoolean(v);
    }
}
