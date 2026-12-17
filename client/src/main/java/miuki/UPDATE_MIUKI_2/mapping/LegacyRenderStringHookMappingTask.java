package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.LegacyRenderStringEventRender3DCallback;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import javassist.CannotCompileException;
import javassist.CtBehavior;

public class LegacyRenderStringHookMappingTask
extends JavassistMappingTask {
    private static final String c = "#call($1);}";

    public LegacyRenderStringHookMappingTask() {
        super(MappedClasses.Vk);
    }

    @Override
    public void transform() {
        LegacyRenderStringHookMappingTask.p(LegacyRenderStringEventRender3DCallback.class);
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().C5.A;
        CtBehavior ctBehavior = this.F(mappingMethod);
        try {
            ctBehavior.insertBefore("{" + LegacyRenderStringEventRender3DCallback.class.getName() + c);
        }
        catch (CannotCompileException cannotCompileException) {
            MiukiClient.logThrowable(cannotCompileException);
        }
    }
}
