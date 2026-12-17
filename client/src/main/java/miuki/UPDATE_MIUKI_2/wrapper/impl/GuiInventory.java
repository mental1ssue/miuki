package miuki.su.wrapper.impl;

import miuki.su.MiukiClient;
import miuki.su.utils.render.BufferedGuiRenderPrimitives;
import miuki.su.utils.render.GuiRenderPrimitives;
import miuki.su.utils.render.RenderBatchBuilder;
import miuki.su.utils.render.RenderBatchManager;
import miuki.su.utils.render.RenderMatrix4f;
import miuki.su.utils.render.RenderVector4f;
import miuki.su.utils.render.VertexCoordinateMode;
import miuki.su.wrapper.Wrapper;
import miuki.su.wrapper.impl.EntityLivingBase;
import miuki.su.wrapper.impl.ForgeVersion;
import java.util.function.Supplier;

public class GuiInventory
extends Wrapper {
    private static Void renderQueuedEntity(RenderMatrix4f renderMatrix, int scale, float mouseX, float mouseY, EntityLivingBase entity) {
        MiukiClient.INSTANCE.getMappings().guiInventory.drawEntityOnScreen(
                (int)renderMatrix.elements[0],
                (int)renderMatrix.elements[5],
                (int)((double)scale * MiukiClient.INSTANCE.getClientSettings().getGuiScaleFactor()),
                mouseX,
                mouseY,
                entity.getObject());
        return null;
    }

    public static void drawEntityOnScreen(int screenX, int screenY, int scale, float mouseX, float mouseY, EntityLivingBase entity) {
        if (ForgeVersion.MC_1_20_6.d()) {
            MiukiClient.notifyNativeStackTrace();
        }
        if (GuiRenderPrimitives.d()) {
            RenderMatrix4f renderMatrix = new RenderMatrix4f(new RenderVector4f(screenX, screenY, 0.0f, 1.0f))
                    .multiply(BufferedGuiRenderPrimitives.matrixStack.peek());
            Supplier<Void> renderCallback = () -> GuiInventory.renderQueuedEntity(
                    renderMatrix, scale, mouseX, mouseY, entity);
            RenderBatchBuilder renderBatch = new RenderBatchBuilder(VertexCoordinateMode.MINECRAFT, false)
                    .setStandaloneRenderCallback(renderCallback);
            RenderBatchManager.getInstance().queueGuiBatch(renderBatch);
            return;
        }
        MiukiClient.INSTANCE.getMappings().guiInventory.drawEntityOnScreen(
                screenX, screenY, scale, mouseX, mouseY, entity.getObject());
    }

    public GuiInventory(Object inventoryScreenHandle) {
        super(inventoryScreenHandle);
    }

}

