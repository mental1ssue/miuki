package miuki.su.ui.click;

import miuki.su.Vape;
import miuki.su.input.InputEventDispatcher;
import miuki.su.module.none.ClientSettings;
import miuki.su.utils.render.RenderBatchManager;
import miuki.su.wrapper.impl.ForgeVersion;

public class GuiScreenNativeCallbackBridge {
    private static boolean clickGuiRenderLogged;
    public static void keyTyped(Object screen, char typedChar, int keyCode) {
    }

    public static void h(long timestamp) {
        InputEventDispatcher.getInstance().setWindowHandle(timestamp);
    }

    public static void updateScreen(Object screen) {
    }

    public static void mouseClicked(Object screen, int mouseX, int mouseY, int button) {
        ClientSettings clientSettings = Vape.INSTANCE.getModManager().getMod(ClientSettings.class);
        clientSettings.handleMouseButton(button);
    }

    public static void drawScreen(Object screen, int mouseX, int mouseY, float partialTicks) {
        ClientSettings clientSettings = Vape.INSTANCE.getModManager().getMod(ClientSettings.class);
        if (!clientSettings.inputEnabled) {
            clientSettings.renderGui();
            if (ForgeVersion.MC_26_2.d() && !clickGuiRenderLogged) {
                clickGuiRenderLogged = true;
                try {
                    RenderBatchManager batchManager = RenderBatchManager.getInstance();
                    Vape.debugLog("ClickGUI 26.2: render callback queued "
                            + batchManager.guiBatches.size() + " batch group(s), framebuffer="
                            + batchManager.getTargetFramebufferId());
                }
                catch (Exception exception) {
                    Vape.logThrowable(exception);
                }
            }
        }
    }

    public static void initGui(Object screen) {
    }

    public static void handleMouseInput(Object screen) {
    }

    public static void mouseMovedOrUp(Object screen, int mouseX, int mouseY, int button) {
    }


    public static boolean onNotification(int code, long first, long second) {
        return InputEventDispatcher.getInstance().dispatch(code, first, second);
    }
}

