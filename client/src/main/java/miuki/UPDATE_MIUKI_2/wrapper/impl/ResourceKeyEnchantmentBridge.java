package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MResourceKeyEnchantmentBridge;
import miuki.su.wrapper.Wrapper;

public class ResourceKeyEnchantmentBridge
extends Wrapper {
    public static ResourceKey enchantment() {
        return new ResourceKey(MResourceKeyEnchantmentBridge.getEnchantment(ResourceKeyEnchantmentBridge.vapeInstance.getMappingsMapperCompat().enchantmentRegistryKey));
    }

    public ResourceKeyEnchantmentBridge(Object handle) {
        super(handle);
    }
}
