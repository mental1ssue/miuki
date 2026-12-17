package miuki.su.module.none;

import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPreTick;
import miuki.su.module.Category;
import miuki.su.module.Mod;

public class SelfDestruct
extends Mod {
    @EventHandler
    public void onTick(EventPreTick eventPreTick) {
    }

    public SelfDestruct() {
        super("SelfDestruct", 1, Category.NONE, "You can press LEFT CONTROL + HOME on your keyboard to self destruct at any time, including while in a portal, GUI, or menu");
    }

    @Override
    public void onEnable() {
    }
}
