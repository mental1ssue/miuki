package miuki.su.mapping;

import miuki.su.event.impl.EventPlayerUseItem;
import miuki.su.mapping.InsertedEventCallback;
import miuki.su.wrapper.impl.EntityPlayer;
import miuki.su.wrapper.impl.EnumHand;
import miuki.su.wrapper.impl.ItemStack;

public class PlayerUseItemCallback
implements InsertedEventCallback {
    private final EntityPlayer h;
    private final EnumHand r;

    @Override
    public boolean fire() {
        ItemStack itemStack = this.h.i(this.r);
        EventPlayerUseItem eventPlayerUseItem = new EventPlayerUseItem(itemStack.getObject());
        return eventPlayerUseItem.fire();
    }

    public PlayerUseItemCallback(Object object, Object object2) {
        this.h = new EntityPlayer(object);
        this.r = new EnumHand(object2);
    }
}

