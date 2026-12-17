package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.mapping.EventInjectionSpec;
import miuki.su.mapping.ItemStackTooltipCallback;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.wrapper.impl.ForgeVersion;

public class ItemStackTooltipMappingTask
extends JavassistMappingTask {

    public ItemStackTooltipMappingTask() {
        super(MappedClasses.VK);
    }

    @Override
    public void transform() {
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().q8.J;
        EventInjectionSpec eventInjectionSpec = new EventInjectionSpec(mappingMethod, ItemStackTooltipCallback.class);
        eventInjectionSpec.setConstructorArguments("$0, $1, $2");
        eventInjectionSpec.setReturnExpression("($r) $event.getTooltip()");
        if (ForgeVersion.MC_1_17.v()) {
            this.registerEventInjection(eventInjectionSpec);
            try {
                this.F(mappingMethod).getMethodInfo().rebuildStackMap(e);
            }
            catch (Exception exception) {
                throw new IllegalStateException("Could not rebuild ItemStack tooltip stack map", exception);
            }
        }
    }
}

