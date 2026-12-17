package miuki.module;

import miuki.inject.Log;
import miuki.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;

import java.lang.reflect.Field;

/** FastPlace: shortens the pause between two right clicks (vanilla: 4 ticks). */
public final class FastPlaceModule extends Module {
    public final Setting.Num delay = add(new Setting.Num("Delay", 0, 0, 3, 1, " t"));
    public final Setting.Bool blocksOnly = add(new Setting.Bool("Blocks only", true));

    private final Field timer = findTimer();

    public FastPlaceModule() {
        super("FastPlace", "Places blocks faster", false);
    }

    /** The field is private and named differently in dev, Forge and vanilla runtimes. */
    private static Field findTimer() {
        for (String name : new String[]{"field_71467_ac", "rightClickDelayTimer", "ap"}) {
            try {
                Field f = Minecraft.class.getDeclaredField(name);
                if (f.getType() == int.class) {
                    f.setAccessible(true);
                    return f;
                }
            } catch (NoSuchFieldException ignored) {
            }
        }
        Log.line("FastPlace: rightClickDelayTimer not found");
        return null;
    }

    @Override
    public void onTick() {
        Minecraft mc = Minecraft.getMinecraft();
        if (timer == null || mc.thePlayer == null || mc.theWorld == null) {
            return;
        }
        ItemStack held = mc.thePlayer.getHeldItem();
        if (blocksOnly.value && (held == null || !(held.getItem() instanceof ItemBlock))) {
            return;
        }
        try {
            // runs at the start of runTick: the game decrements the timer right after this
            if (timer.getInt(mc) > delay.value) {
                timer.setInt(mc, (int) delay.value);
            }
        } catch (IllegalAccessException e) {
            Log.swallowed(e);
        }
    }
}
