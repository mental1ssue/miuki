package miuki.su.module.blatant.speed;

import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPreMove;
import miuki.su.module.Mod;
import miuki.su.module.SubModule;
import miuki.su.module.blatant.Speed;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.PotionRegistry;

public class MineplexSpeed
extends SubModule<Speed> {
    private final Speed parentSpeed = (Speed)this.getParent();


    public MineplexSpeed(Mod mod, String string) {
        super(mod, string);
    }

    @EventHandler
    public void onMove(EventPreMove eventPreMove) {
        EntityPlayerSP entityPlayerSP = Minecraft.thePlayer();
        if (entityPlayerSP.h$src$Z$ftwoya()) {
            return;
        }
        if ((entityPlayerSP.F() != 0.0f || entityPlayerSP.N$src$F$14ypudi() != 0.0f) && entityPlayerSP.u$src$Z$g120nz()) {
            double jumpMotion = 0.42f;
            if (entityPlayerSP.i(PotionRegistry.Z)) {
                jumpMotion += (double)((float)(entityPlayerSP.b(PotionRegistry.Z).L() + 1) * 0.1f);
            }
            eventPreMove.setY(jumpMotion);
            entityPlayerSP.k(jumpMotion);
        }
        this.parentSpeed.strafe(eventPreMove, 0.4199999976158142, entityPlayerSP);
    }
}

