package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventVisGraphComputeVisibility;
import miuki.su.event.impl.EventVisGraphSetOpaqueCube;
import miuki.su.mapping.EventInjectionSpec;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;

public class VisGraphXRayVisibilityMappingTask
extends JavassistMappingTask {
    private static final String VISIBILITY_RETURN_EXPRESSION = "($r) $event.getVisibility()";

    @Override
    public void transform() {
        MappingMethod computeVisibilityMethod = MiukiClient.INSTANCE.getMappings().visGraph.computeVisibilityMethod;
        EventInjectionSpec computeVisibilityInjection = new EventInjectionSpec(computeVisibilityMethod, EventVisGraphComputeVisibility.class);
        computeVisibilityInjection.setReturnExpression(VISIBILITY_RETURN_EXPRESSION);
        this.registerEventInjection(computeVisibilityInjection);
        MappingMethod setOpaqueCubeMethod = MiukiClient.INSTANCE.getMappings().visGraph.setOpaqueCubeMethod;
        EventInjectionSpec setOpaqueCubeInjection = new EventInjectionSpec(setOpaqueCubeMethod, EventVisGraphSetOpaqueCube.class);
        setOpaqueCubeInjection.setInsertBefore(true);
        this.registerEventInjection(setOpaqueCubeInjection);
    }

    public VisGraphXRayVisibilityMappingTask() {
        super(MappedClasses.VIS_GRAPH);
    }
}
