package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.event.impl.EventClickMouse;
import miuki.su.event.impl.EventMouseOverUpdate;
import miuki.su.event.impl.EventPostTick;
import miuki.su.event.impl.EventPreTick;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.mapping.MinecraftTickCallbackExprEditor;
import miuki.su.wrapper.impl.ForgeVersion;
import javassist.CtBehavior;
import javassist.expr.MethodCall;

public class MinecraftTickEventMappingTask
extends JavassistMappingTask {
    private static Exception a(Exception exception) {
        return exception;
    }

    public MinecraftTickEventMappingTask() {
        super(MappedClasses.uP);
    }

    @Override
    public void transform() {
        try {
            MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().U.a;
            CtBehavior ctBehavior = this.F(MiukiClient.INSTANCE.getMappings().U.v);
            boolean[] blArray = new boolean[]{false};
            ctBehavior.instrument(new MinecraftTickCallbackExprEditor(this, mappingMethod, blArray));
            if (!blArray[0]) {
                this.O(mappingMethod, EventPreTick.class, "", "");
                this.j(mappingMethod, EventPostTick.class, "", "");
            }
            if (ForgeVersion.MC_1_20_6.d()) {
                MappingMethod mappingMethod2 = MiukiClient.INSTANCE.getMappings().U.q;
                this.O(mappingMethod2, EventClickMouse.class, "", "false");
                if (ForgeVersion.MC_26_1.d() && MiukiClient.INSTANCE.getMappings().U.i != null && !MiukiClient.INSTANCE.getMappings().U.i.hasResolutionFailed()) {
                    this.k(MiukiClient.INSTANCE.getMappings().U.i, EventMouseOverUpdate.class, "$1");
                }
            }
        }
        catch (Exception exception) {
            throw new RuntimeException("Failed to create hooks", exception);
        }
    }

    public static boolean y(MethodCall methodCall, MappingMethod mappingMethod) {
        return MinecraftTickEventMappingTask.c(methodCall, mappingMethod);
    }
}
