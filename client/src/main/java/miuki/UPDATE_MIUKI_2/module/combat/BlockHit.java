package miuki.su.module.combat;

import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPacketSend;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.unmap.ItemLimitData;
import miuki.su.value.LimitValue;
import miuki.su.wrapper.impl.CPacketPlayerDigging;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.Packet;

public class BlockHit
extends Mod {
    public final LimitValue allowedItems = LimitValue.create(this, "noitemrelease-alloweditems", "Allowed items", LimitValue.ALLOW_LIST_COLOR, new ItemLimitData("swords"), new ItemLimitData("food"), new ItemLimitData("potions"));
    private static final long MODULE_ID = -2073545794591715018L;


    public BlockHit() {
        super("NoItemRelease", (int)MODULE_ID, Category.OTHER);
        this.addValue(this.allowedItems);
    }

    @EventHandler
    public void onPacketSend(EventPacketSend event) {
        Packet packet = event.getPacket();
        boolean inGui = Minecraft.l$src$Z$b9uwii();
        if (inGui) {
            if (packet.isInstance(MappedClasses.DN)
                    && new CPacketPlayerDigging(packet).isReleaseUseItem()) {
                event.setCancelled(true);
            }
            return;
        }
        if (packet.isInstance(MappedClasses.DN)
                && new CPacketPlayerDigging(packet).isReleaseUseItem()
                && this.allowedItems.matches(Minecraft.thePlayer().B$src$Lgg_vape_wrapper_impl_ItemStack_$impdvt())) {
            event.setCancelled(true);
        }
    }
}

