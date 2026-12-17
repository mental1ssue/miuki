package miuki.su.reflect;

import miuki.su.reflect.ParameterResolver;

public class Parameters {
    public static boolean checkParameterTypes(Class<?>[] parameterTypes, Class<?> returnType, String descriptor) {
        return ParameterResolver.matchesDescriptor(parameterTypes, returnType, descriptor);
    }
}
