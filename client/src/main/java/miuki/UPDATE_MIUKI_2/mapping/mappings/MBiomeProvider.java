package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;

public class MBiomeProvider
extends Mapping {
    private static String[] controlFlowState;

    public static void setControlFlowState(String[] state) {
        controlFlowState = state;
    }

    public MBiomeProvider() {
        super(MappedClasses.lq);
    }

    public static String[] getControlFlowState() {
        return controlFlowState;
    }

    static {
        if (MBiomeProvider.getControlFlowState() != null) {
            MBiomeProvider.setControlFlowState(new String[4]);
        }
    }
}
