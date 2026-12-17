package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventBlockFluidRender;
import miuki.su.event.impl.EventBlockRenderBounds;
import miuki.su.event.impl.EventLegacyXRayRenderFaceXNeg;
import miuki.su.event.impl.EventLegacyXRayRenderFaceXPos;
import miuki.su.event.impl.EventLegacyXRayRenderFaceYNeg;
import miuki.su.event.impl.EventLegacyXRayRenderFaceYPos;
import miuki.su.event.impl.EventLegacyXRayRenderFaceZNeg;
import miuki.su.event.impl.EventLegacyXRayRenderFaceZPos;
import miuki.su.mapping.EventInjectionSpec;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;

public class RenderBlocksEventMappingTask
extends JavassistMappingTask {
    public RenderBlocksEventMappingTask() {
        super(MappedClasses.q5);
    }

    @Override
    public void transform() {
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().renderBlocks.renderBlockByRenderTypeMethod;
        EventInjectionSpec eventInjectionSpec = new EventInjectionSpec(mappingMethod, EventBlockRenderBounds.class);
        eventInjectionSpec.setConstructorArguments("$0, $1");
        eventInjectionSpec.setReturnExpression("false");
        this.registerEventInjection(eventInjectionSpec);
        mappingMethod = MiukiClient.INSTANCE.getMappings().renderBlocks.renderStandardBlockMethod;
        eventInjectionSpec = new EventInjectionSpec(mappingMethod, EventBlockFluidRender.class);
        eventInjectionSpec.setConstructorArguments("$0, $1, $2, $3, $4");
        eventInjectionSpec.setReturnExpression("$event.isResult()");
        this.registerEventInjection(eventInjectionSpec);
        mappingMethod = MiukiClient.INSTANCE.getMappings().renderBlocks.renderFaceXNegMethod;
        eventInjectionSpec = new EventInjectionSpec(mappingMethod, EventLegacyXRayRenderFaceYNeg.class);
        eventInjectionSpec.setConstructorArguments("$1");
        this.registerEventInjection(eventInjectionSpec);
        mappingMethod = MiukiClient.INSTANCE.getMappings().renderBlocks.renderFaceXPosMethod;
        eventInjectionSpec = new EventInjectionSpec(mappingMethod, EventLegacyXRayRenderFaceYPos.class);
        eventInjectionSpec.setConstructorArguments("$1");
        this.registerEventInjection(eventInjectionSpec);
        mappingMethod = MiukiClient.INSTANCE.getMappings().renderBlocks.renderFaceYNegMethod;
        eventInjectionSpec = new EventInjectionSpec(mappingMethod, EventLegacyXRayRenderFaceZNeg.class);
        eventInjectionSpec.setConstructorArguments("$1");
        this.registerEventInjection(eventInjectionSpec);
        mappingMethod = MiukiClient.INSTANCE.getMappings().renderBlocks.renderFaceYPosMethod;
        eventInjectionSpec = new EventInjectionSpec(mappingMethod, EventLegacyXRayRenderFaceZPos.class);
        eventInjectionSpec.setConstructorArguments("$1");
        this.registerEventInjection(eventInjectionSpec);
        mappingMethod = MiukiClient.INSTANCE.getMappings().renderBlocks.renderFaceZNegMethod;
        eventInjectionSpec = new EventInjectionSpec(mappingMethod, EventLegacyXRayRenderFaceXNeg.class);
        eventInjectionSpec.setConstructorArguments("$1");
        this.registerEventInjection(eventInjectionSpec);
        mappingMethod = MiukiClient.INSTANCE.getMappings().renderBlocks.renderFaceZPosMethod;
        eventInjectionSpec = new EventInjectionSpec(mappingMethod, EventLegacyXRayRenderFaceXPos.class);
        eventInjectionSpec.setConstructorArguments("$1");
        this.registerEventInjection(eventInjectionSpec);
    }
}
