package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.asm.ITramsformNode;
import miuki.su.asm.helper.DescUtils;
import miuki.su.asm.helper.TypedIndexedLocal;
import miuki.su.asm.transform.ClassTransformer;
import miuki.su.event.impl.EventPostRenderTick;
import miuki.su.event.impl.EventPreRenderTick;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.wrapper.impl.ForgeVersion;

public class RenderTickEventMappingTask
extends ClassTransformer {

    @Override
    public void transform() {
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().RY.J;
        if (ForgeVersion.MC_1_21_4.d()) {
            this.injectEventAtEntry(mappingMethod, EventPreRenderTick.class, new TypedIndexedLocal(1, DescUtils.getDescriptor(MappedClasses.uy)).setDescriptorClass(Object.class));
            this.injectEventAtExit(mappingMethod, EventPostRenderTick.class, new ITramsformNode[0]);
        }
    }

    public RenderTickEventMappingTask() {
        super(MappedClasses.FW);
    }
}

