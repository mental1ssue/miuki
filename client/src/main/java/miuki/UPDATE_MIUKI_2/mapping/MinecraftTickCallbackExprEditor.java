package miuki.su.mapping;

import miuki.su.mapping.EventPostTickCallback;
import miuki.su.mapping.EventPreTickCallback;
import miuki.su.mapping.MappingMethod;
import miuki.su.mapping.MinecraftTickEventMappingTask;
import javassist.CannotCompileException;
import javassist.expr.ExprEditor;
import javassist.expr.MethodCall;

public class MinecraftTickCallbackExprEditor
extends ExprEditor {
    final MinecraftTickEventMappingTask a;
    final MappingMethod m;
    final boolean[] W;

    public MinecraftTickCallbackExprEditor(MinecraftTickEventMappingTask minecraftTickEventMappingTask, MappingMethod mappingMethod, boolean[] blArray) {
        this.a = minecraftTickEventMappingTask;
        this.m = mappingMethod;
        this.W = blArray;
    }

    @Override
    public void edit(MethodCall methodCall) throws CannotCompileException {
        if (MinecraftTickEventMappingTask.y(methodCall, this.m)) {
            this.W[0] = true;
            methodCall.replace("{" + EventPreTickCallback.class.getName() + "#call();$_ = $proceed($$);" + EventPostTickCallback.class.getName() + "#call();}");
        }
    }

    private static CannotCompileException a(CannotCompileException cannotCompileException) {
        return cannotCompileException;
    }
}

