package miuki.su.mapping;

import miuki.su.Vape;
import miuki.su.event.impl.EventPlayerTabOverlayDisplayNameLegacy;
import miuki.su.mapping.EventInjectionSpec;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;

public class PlayerTabOverlayDisplayNameLegacyMappingTask
extends JavassistMappingTask {
    public PlayerTabOverlayDisplayNameLegacyMappingTask() {
        super(MappedClasses.lF);
    }

    @Override
    public void transform() {
        EventInjectionSpec eventInjectionSpec = new EventInjectionSpec(Vape.INSTANCE.getMappings().hP.O, EventPlayerTabOverlayDisplayNameLegacy.class);
        eventInjectionSpec.setConstructorArguments("$0, $1");
        eventInjectionSpec.setReturnExpression("$event.getDisplayName()");
        this.registerEventInjection(eventInjectionSpec);
    }
}
