package miuki.su.module.blatant;

import miuki.su.MiukiClient;
import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventStepHeightOverride;
import miuki.su.event.impl.EventStepSnapshot;
import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.threads.ResetTimerThread;
import miuki.su.wrapper.impl.CPacketPlayerPosition;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.Minecraft;
import java.awt.Color;

public class Step
extends Mod {
    private static final String NAME = "Step";


    @EventHandler
    public void onStepHeightOverride(EventStepHeightOverride eventStepHeightOverride) {
        EntityPlayerSP localPlayer = Minecraft.thePlayer();
        if (eventStepHeightOverride.getRealHeight() > 0.5 && eventStepHeightOverride.getStepHeight() > 0.0 && !localPlayer.movementInput().G() && localPlayer.u$src$Z$g120nz()) {
            MiukiClient.INSTANCE.getModManager().getMod(Speed.class).setStage(-4);
            if (eventStepHeightOverride.getRealHeight() >= 0.87) {
                double stepHeight = eventStepHeightOverride.getRealHeight();
                double firstOffset = stepHeight * 0.42;
                double secondOffset = stepHeight * 0.75;
                localPlayer.sendQueue().addToSendQueue(CPacketPlayerPosition.newInstance(localPlayer.z(), localPlayer.N() + firstOffset, localPlayer.h(), localPlayer.b$src$Z$fqlxe4()));
                localPlayer.sendQueue().addToSendQueue(CPacketPlayerPosition.newInstance(localPlayer.z(), localPlayer.N() + secondOffset, localPlayer.h(), localPlayer.b$src$Z$fqlxe4()));
            }
            Minecraft.getTimer().setTimerSpeed(0.45f);
            ResetTimerThread resetTimerThread = new ResetTimerThread(this);
            resetTimerThread.start();
        }
    }

    public Step() {
        super(NAME, new Color(42, 175, 224).getRGB(), Category.OTHER);
    }

    @Override
    public boolean isBlatantMod() {
        return true;
    }

    @EventHandler
    public void onStepSnapshot(EventStepSnapshot eventStepSnapshot) {
        EntityPlayerSP localPlayer = Minecraft.thePlayer();
        if (!localPlayer.movementInput().G() && localPlayer.u$src$Z$g120nz()) {
            eventStepSnapshot.setStepHeight(1.0);
        }
    }
}

