package miuki.su.mapping.mappings;

import miuki.su.mapping.MappedClasses;
import miuki.su.mapping.Mapping;

public class MLanguageStateBridge
extends Mapping {
    private static int[] controlFlowState;

    public static void setLanguageControlFlowState(int[] state) {
        controlFlowState = state;
    }

    public MLanguageStateBridge() {
        super(MappedClasses.FN);
    }

    public static int[] getLanguageControlFlowState() {
        return controlFlowState;
    }

    static {
        if (MLanguageStateBridge.getLanguageControlFlowState() == null) {
            MLanguageStateBridge.setLanguageControlFlowState(new int[3]);
        }
    }
}
