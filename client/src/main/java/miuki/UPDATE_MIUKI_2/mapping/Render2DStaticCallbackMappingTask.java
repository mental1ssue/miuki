package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.mapping.EventRender2DStaticCallback;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import miuki.su.wrapper.impl.ForgeVersion;
import javassist.CannotCompileException;
import javassist.CtBehavior;

public class Render2DStaticCallbackMappingTask
extends JavassistMappingTask {
    private static final String c = "#call();}";

    private static CannotCompileException a(CannotCompileException cannotCompileException) {
        return cannotCompileException;
    }

    @Override
    public void transform() {
        if (ForgeVersion.MC_26_1.d()) {
            return;
        }
        Render2DStaticCallbackMappingTask.p(EventRender2DStaticCallback.class);
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().titledScreen.renderHudMethod;
        if (mappingMethod == null) {
            return;
        }
        CtBehavior ctBehavior = this.F(mappingMethod);
        try {
            ctBehavior.insertAfter("{" + EventRender2DStaticCallback.class.getName() + c);
        }
        catch (CannotCompileException cannotCompileException) {
            MiukiClient.logThrowable(cannotCompileException);
        }
    }

    public Render2DStaticCallbackMappingTask() {
        super(MappedClasses.Zj);
    }
}
