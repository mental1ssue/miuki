package miuki.su.utils.render;

import miuki.su.MiukiClient;
import miuki.su.utils.render.BufferedGuiRenderPrimitives;
import miuki.su.wrapper.impl.ForgeVersion;
import miuki.su.wrapper.impl.ItemStack;
import miuki.su.wrapper.impl.MatrixStack;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.RenderItem;
import miuki.su.wrapper.impl.RenderItemTextBridge;

public class ItemStackRenderUtils {
    private static String legacyStatus;

    public static void renderItemOverlay(RenderItemTextBridge renderItemTextBridge, ItemStack itemStack, int x, int y) {
        MiukiClient.INSTANCE.getMappingsMapperCompat().DI.M(renderItemTextBridge.getObject(), itemStack.getObject(), x, y);
    }

    public static void renderItemOverlay(ItemStack itemStack, int x, int y) {
        if (ForgeVersion.MC_1_20_6.d()) {
            MatrixStack matrixStack = MatrixStack.A();
            matrixStack.H();
            matrixStack.i(BufferedGuiRenderPrimitives.matrixStack.peek().toMinecraftMatrix());
            RenderItemTextBridge renderItemTextBridge = RenderItemTextBridge.t(matrixStack);
            ItemStackRenderUtils.renderItemOverlay(renderItemTextBridge, itemStack, x, y);
        } else if (ForgeVersion.MC_1_7_10.L()) {
            RenderItem renderItem = RenderItem.d();
            renderItem.c(Minecraft.getFontRenderer(), Minecraft.getTextureManager(), itemStack, x, y);
        } else {
            RenderItem renderItem = Minecraft.v();
            renderItem.c(Minecraft.getFontRenderer(), Minecraft.getTextureManager(), itemStack, x, y);
        }
    }

    public static String getLegacyStatus() {
        return legacyStatus;
    }

    public static void setLegacyStatus(String status) {
        legacyStatus = status;
    }

    static {
        if (ItemStackRenderUtils.getLegacyStatus() != null) {
            ItemStackRenderUtils.setLegacyStatus("kN9BPb");
        }
    }
}
