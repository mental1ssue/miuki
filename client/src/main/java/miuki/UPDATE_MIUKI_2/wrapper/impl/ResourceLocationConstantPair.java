package miuki.su.wrapper.impl;

import miuki.su.MiukiClient;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.wrapper.impl.ResourceLocation;

public class ResourceLocationConstantPair {
    private static GuiComponent[] controlFlowState;

    public static void setControlFlowState(GuiComponent[] state) {
        controlFlowState = state;
    }

    public static ResourceLocation getItems() {
        return new ResourceLocation(MiukiClient.INSTANCE.getMappingsMapperCompat().resourceLocationConstants.getItems());
    }

    public static GuiComponent[] getControlFlowState() {
        return controlFlowState;
    }

    public static ResourceLocation getGui() {
        return new ResourceLocation(MiukiClient.INSTANCE.getMappingsMapperCompat().resourceLocationConstants.getGui());
    }

    static {
        if (ResourceLocationConstantPair.getControlFlowState() != null) {
            ResourceLocationConstantPair.setControlFlowState(new GuiComponent[3]);
        }
    }
}
