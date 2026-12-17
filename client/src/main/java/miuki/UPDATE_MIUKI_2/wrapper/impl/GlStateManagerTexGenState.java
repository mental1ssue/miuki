package miuki.su.wrapper.impl;

import miuki.su.MiukiClient;
import miuki.su.wrapper.Wrapper;

public class GlStateManagerTexGenState
extends Wrapper {
    public static final int F;

    public static boolean p() {
        return MiukiClient.INSTANCE.getMappings().hs != null;
    }

    static {
        long l2 = -7022238366481794461L;
        F = (int)l2;
    }


    public static void I(int n, int n2) {
        if (MiukiClient.INSTANCE.getMappings().hs != null) {
            MiukiClient.INSTANCE.getMappings().hs.K(n, n2);
        }
    }

    public GlStateManagerTexGenState(Object object) {
        super(object);
    }

    public static int J(int n) {
        if (MiukiClient.INSTANCE.getMappings().hs != null) {
            return MiukiClient.INSTANCE.getMappings().hs.F(n);
        }
        return 0;
    }
}

