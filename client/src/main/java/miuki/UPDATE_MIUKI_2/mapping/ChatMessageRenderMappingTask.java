package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventChatMessageRender;
import miuki.su.mapping.EventInjectionSpec;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;

public class ChatMessageRenderMappingTask
extends JavassistMappingTask {
    @Override
    public void transform() {
        this.registerChatMessageRenderEvent();
    }

    public ChatMessageRenderMappingTask() {
        super(MappedClasses.d);
    }

    private void registerChatMessageRenderEvent() {
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().chatMessageRenderTarget.addMessageMethod;
        if (mappingMethod != null && !mappingMethod.hasResolutionFailed()) {
            EventInjectionSpec eventInjectionSpec = new EventInjectionSpec(mappingMethod, EventChatMessageRender.class);
            eventInjectionSpec.setConstructorArguments("$0, $1, $2, $3");
            eventInjectionSpec.setAfterCode("$1 = (" + MappedClasses.Yr.getName() + ") $event.getOutputContentComponent();");
            this.registerEventInjection(eventInjectionSpec);
        }
    }

}

