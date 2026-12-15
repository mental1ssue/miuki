package miuki.setting;

import java.util.function.BooleanSupplier;

/** One user-adjustable value of a module. Every kind knows how to save and load itself as text. */
public abstract class Setting {
    public final String name;
    private BooleanSupplier visible;

    protected Setting(String name) {
        this.name = name;
    }

    public Setting showWhen(BooleanSupplier condition) {
        this.visible = condition;
        return this;
    }

    public boolean isVisible() {
        return visible == null || visible.getAsBoolean();
    }

    public abstract String save();

    public abstract void load(String text);

    public abstract void reset();

    /** On / off. */
    public static final class Bool extends Setting {
        public final boolean def;
        public boolean value;

        public Bool(String name, boolean def) {
            super(name);
            this.def = def;
            this.value = def;
        }

        public String save() {
            return String.valueOf(value);
        }

        public void load(String text) {
            value = Boolean.parseBoolean(text);
        }

        public void reset() {
            value = def;
        }
    }

    /** A number inside a range. */
    public static final class Num extends Setting {
        public final double def;
        public final double min;
        public final double max;
        public final double step;
        public double value;
        public final String suffix;

        public Num(String name, double def, double min, double max, double step, String suffix) {
            super(name);
            this.def = def;
            this.min = min;
            this.max = max;
            this.step = step;
            this.suffix = suffix;
            this.value = def;
        }

        public void set(double v) {
            if (step > 0) {
                v = Math.round(v / step) * step;
            }
            value = Math.max(min, Math.min(max, v));
        }

        public float get() {
            return (float) value;
        }

        public double ratio() {
            return (value - min) / (max - min);
        }

        public String display() {
            String body = step >= 1 ? String.valueOf((int) Math.round(value))
                    : String.format(java.util.Locale.ROOT, "%.2f", value);
            return body + suffix;
        }

        public String save() {
            return String.valueOf(value);
        }

        public void load(String text) {
            try {
                set(Double.parseDouble(text));
            } catch (NumberFormatException ignored) {
            }
        }

        public void reset() {
            value = def;
        }
    }

    /** One choice out of a list. */
    public static final class Mode extends Setting {
        public final String[] modes;
        public final int def;
        public int index;

        public Mode(String name, int def, String... modes) {
            super(name);
            this.modes = modes;
            this.def = def;
            this.index = def;
        }

        public String get() {
            return modes[index];
        }

        public boolean is(String mode) {
            return modes[index].equalsIgnoreCase(mode);
        }

        public void next() {
            index = (index + 1) % modes.length;
        }

        public void previous() {
            index = (index + modes.length - 1) % modes.length;
        }

        public String save() {
            return modes[index];
        }

        public void load(String text) {
            for (int i = 0; i < modes.length; i++) {
                if (modes[i].equalsIgnoreCase(text)) {
                    index = i;
                    return;
                }
            }
        }

        public void reset() {
            index = def;
        }
    }

    /** A colour, kept as hue / saturation / brightness so the GUI can edit it directly. */
    public static final class Color extends Setting {
        public final float dh;
        public final float ds;
        public final float db;
        public float h;
        public float s;
        public float b;

        public Color(String name, float h, float s, float b) {
            super(name);
            this.dh = this.h = h;
            this.ds = this.s = s;
            this.db = this.b = b;
        }

        public int rgb() {
            return java.awt.Color.HSBtoRGB(h, s, b) & 0xFFFFFF;
        }

        public String save() {
            return h + "," + s + "," + b;
        }

        public void load(String text) {
            try {
                String[] p = text.split(",");
                h = Float.parseFloat(p[0]);
                s = Float.parseFloat(p[1]);
                b = Float.parseFloat(p[2]);
            } catch (Exception ignored) {
            }
        }

        public void reset() {
            h = dh;
            s = ds;
            b = db;
        }
    }
}
