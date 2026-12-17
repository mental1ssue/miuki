package miuki.su.wrapper.impl;

import miuki.su.MiukiClient;
import miuki.su.wrapper.Wrapper;

public class TooltipFlagBridge
extends Wrapper {

    public TooltipFlagBridge(Object handle) {
        super(handle);
    }

    public static TooltipFlagBridge searchTab() {
        if (ForgeVersion.MC_1_20_6.d()) {
            MiukiClient.notifyNativeStackTrace();
        }
        return new TooltipFlagBridge(TooltipFlagBridge.vapeInstance.getMappings().creativeTabsSearch.getSearchTab());
    }
}

