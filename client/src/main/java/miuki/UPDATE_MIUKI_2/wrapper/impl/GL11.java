package miuki.su.wrapper.impl;

import miuki.su.MiukiClient;
import miuki.su.mapping.mappings.MGL11;
import miuki.su.wrapper.Wrapper;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

public class GL11
extends Wrapper {
    public GL11(Object object) {
        super(object);
    }

    public static void G(int n, FloatBuffer floatBuffer) {
        MGL11.Y(MiukiClient.INSTANCE.getMappingsMapperCompat().k, n, floatBuffer);
    }

    public static void c(FloatBuffer floatBuffer) {
        MGL11.J(MiukiClient.INSTANCE.getMappingsMapperCompat().k, floatBuffer);
    }

    public static void X(int n, IntBuffer intBuffer) {
        MGL11.X(MiukiClient.INSTANCE.getMappingsMapperCompat().k, n, intBuffer);
    }

    public static void f(int n, int n2, FloatBuffer floatBuffer) {
        MGL11.H(MiukiClient.INSTANCE.getMappingsMapperCompat().k, n, 5126, n2, floatBuffer);
    }
}

