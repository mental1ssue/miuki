package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.asm.helper.DescUtils;
import miuki.su.asm.helper.TypedIndexedLocal;
import miuki.su.asm.transform.ClassTransformer;
import miuki.su.event.impl.EventScoreboardObjectiveRender;
import miuki.su.mapping.MappedClasses;
import miuki.su.wrapper.impl.ForgeVersion;

public class ScoreboardObjectiveRenderMappingTask
extends ClassTransformer {

    public ScoreboardObjectiveRenderMappingTask() {
        super(MappedClasses.Zj);
    }

    @Override
    public void transform() {
        if (ForgeVersion.MC_1_20_6.d()) {
            return;
        }
        if (ForgeVersion.MC_1_7_10.L()) {
            this.injectEventAtEntry(MiukiClient.INSTANCE.getMappings().titledScreen.renderScoreboardMethod, EventScoreboardObjectiveRender.class, new TypedIndexedLocal(1, DescUtils.getDescriptor(MappedClasses.Y)).setDescriptorClass(Object.class), new TypedIndexedLocal(2, "I"), new TypedIndexedLocal(3, "I"), new TypedIndexedLocal(4, DescUtils.getDescriptor(MappedClasses.uQ)).setDescriptorClass(Object.class));
        } else if (ForgeVersion.MC_1_16_5.d()) {
            this.injectEventAtEntry(MiukiClient.INSTANCE.getMappings().titledScreen.renderScoreboardMethod, EventScoreboardObjectiveRender.class, new TypedIndexedLocal(1, DescUtils.getDescriptor(MappedClasses.DQ)).setDescriptorClass(Object.class), new TypedIndexedLocal(2, DescUtils.getDescriptor(MappedClasses.Y)).setDescriptorClass(Object.class));
        } else {
            this.injectEventAtEntry(MiukiClient.INSTANCE.getMappings().titledScreen.renderScoreboardMethod, EventScoreboardObjectiveRender.class, new TypedIndexedLocal(1, DescUtils.getDescriptor(MappedClasses.Y)).setDescriptorClass(Object.class), new TypedIndexedLocal(2, DescUtils.getDescriptor(MappedClasses.Zz)).setDescriptorClass(Object.class));
        }
    }
}

