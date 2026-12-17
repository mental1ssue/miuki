package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventScoreboardScores;
import miuki.su.mapping.EventInjectionSpec;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;

public class ScoreboardScoresEventMappingTask
extends JavassistMappingTask {
    private static final String SCORES_RETURN_EXPRESSION = "$event.getScores();";

    @Override
    public void transform() {
        EventInjectionSpec eventInjectionSpec = new EventInjectionSpec(MiukiClient.INSTANCE.getMappings().scoreboard.listPlayerScoresMethod, EventScoreboardScores.class);
        eventInjectionSpec.setReturnExpression(SCORES_RETURN_EXPRESSION);
        this.registerEventInjection(eventInjectionSpec);
    }

    public ScoreboardScoresEventMappingTask() {
        super(MappedClasses.F6);
    }
}
