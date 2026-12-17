package miuki.module;

import miuki.setting.Setting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityAmbientCreature;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWaterMob;
import net.minecraft.entity.player.EntityPlayer;

/** Shared target selection (who is shown, how far) for modules that mark entities. */
public abstract class TargetModule extends Module {
    public final Setting.Bool players = add(new Setting.Bool("Players", true));
    public final Setting.Bool mobs = add(new Setting.Bool("Mobs", false));
    public final Setting.Bool animals = add(new Setting.Bool("Animals", false));
    public final Setting.Bool invisibles = add(new Setting.Bool("Invisibles", true));
    public final Setting.Num range;

    protected TargetModule(String name, String description, boolean enabled) {
        this(name, description, enabled, 96, 8, 256, 1);
    }

    protected TargetModule(String name, String description, boolean enabled,
                           double def, double min, double max, double step) {
        super(name, description, enabled);
        range = add(new Setting.Num("Range", def, min, max, step, "m"));
    }

    protected boolean accepts(Entity e) {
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

    protected static float health01(EntityLivingBase e) {
        float max = e.getMaxHealth();
        return max <= 0f ? 1f : Math.max(0f, Math.min(1f, e.getHealth() / max));
    }
}
