package miuki.su.mapping;

import miuki.su.MiukiClient;
import miuki.su.mapping.InsertedCallbackLockMarker;
import miuki.su.mapping.JavassistMappingTask;
import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.MappingMethod;
import javassist.CannotCompileException;
import javassist.CtBehavior;

public class GlStateManagerBlendFuncMappingTask
extends JavassistMappingTask {
    @Override
    public void transform() {
        MappingMethod mappingMethod = MiukiClient.INSTANCE.getMappings().Dt.O;
        CtBehavior ctBehavior = this.F(mappingMethod);
        try {
            String string = "{if(" + InsertedCallbackLockMarker.class.getName() + "#check($1, $2)) {   return;}}";
            ctBehavior.insertBefore(string);
        }
        catch (CannotCompileException cannotCompileException) {
            MiukiClient.logThrowable(cannotCompileException);
        }
    }

    public GlStateManagerBlendFuncMappingTask() {
        super(MappedClasses.K);
    }
}
