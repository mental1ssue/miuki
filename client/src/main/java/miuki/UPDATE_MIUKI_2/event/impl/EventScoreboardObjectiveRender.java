package miuki.su.event.impl;

import miuki.su.MiukiClient;
import miuki.su.event.Event;
import miuki.su.event.EventListeners;
import miuki.su.module.render.hud.ScoreboardHudModule;
import miuki.su.wrapper.impl.ForgeVersion;
import miuki.su.wrapper.impl.ScoreObjective;

public class EventScoreboardObjectiveRender
extends Event {
    private static final EventListeners EVENT_LISTENERS = new EventListeners();

    @Override
    public EventListeners getListeners() {
        return EVENT_LISTENERS;
    }


    public EventScoreboardObjectiveRender(Object objectiveOrMatrixStackHandle, Object objectiveOrRenderContextHandle) {
        ScoreboardHudModule scoreboardHudModule = MiukiClient.INSTANCE.getModManager().getMod(ScoreboardHudModule.class);
        if (ForgeVersion.MC_1_16_5.d()) {
            scoreboardHudModule.updateObjective(new ScoreObjective(objectiveOrRenderContextHandle));
        } else {
            scoreboardHudModule.updateObjective(new ScoreObjective(objectiveOrMatrixStackHandle));
        }
    }

    public EventScoreboardObjectiveRender(Object objectiveHandle, int x, int y, Object scoreboardHandle) {
        ScoreboardHudModule scoreboardHudModule = MiukiClient.INSTANCE.getModManager().getMod(ScoreboardHudModule.class);
        scoreboardHudModule.updateObjective(new ScoreObjective(objectiveHandle));
    }

    public static EventListeners getEventListeners() {
        return EVENT_LISTENERS;
    }

    @Override
    public boolean fire() {
        ScoreboardHudModule scoreboardHudModule = MiukiClient.INSTANCE.getModManager().getMod(ScoreboardHudModule.class);
        this.setCancelled(scoreboardHudModule.boolean_r());
        return super.fire();
    }
}

