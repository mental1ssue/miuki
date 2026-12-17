package miuki.su.utils;

import miuki.su.mapping.MappedClasses;
import miuki.su.utils.ItemStackScoreUtil;
import miuki.su.wrapper.impl.Entity;
import miuki.su.wrapper.impl.EntityPlayer;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.PotionEffect;
import miuki.su.wrapper.impl.PotionRegistry;
import java.util.Comparator;

public class EntityArmorValueComparator
implements Comparator<Entity> {
    @Override
    public int compare(Entity firstEntity, Entity secondEntity) {
        return this.compareByArmorValue(firstEntity, secondEntity);
    }

    public int compareByArmorValue(Entity firstEntity, Entity secondEntity) {
        if (firstEntity.isInstance(MappedClasses.Yl) && secondEntity.isInstance(MappedClasses.Yl)) {
            return Float.compare(this.calculateArmorValue(firstEntity), this.calculateArmorValue(secondEntity));
        }
        EntityPlayerSP player = Minecraft.thePlayer();
        return Float.compare(player.getDistanceToEntity(firstEntity), player.getDistanceToEntity(secondEntity));
    }


    private float calculateArmorValue(Entity entity) {
        float armorValue = 0.0f;
        EntityPlayer player = new EntityPlayer(entity.getObject());
        if (player.B$src$Lgg_vape_wrapper_impl_ItemStack_$impdvt().isNotNull()) {
            PotionEffect potionEffect;
            armorValue += ItemStackScoreUtil.I$src$F$dh3k81(player.B$src$Lgg_vape_wrapper_impl_ItemStack_$impdvt());
            if (player.i(PotionRegistry.t) && (potionEffect = player.b(PotionRegistry.t)).k() > 0) {
                armorValue = (float)((double)armorValue * (1.375 * (double)potionEffect.L()));
            }
        }
        return armorValue;
    }
}
