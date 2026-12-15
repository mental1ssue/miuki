package miuki.inject;

import miuki.inject.HookRegistry.Position;

/**
 * The complete list of places miuki touches vanilla code. Deliberately short:
 * every hook here is one the ESP and the GUI genuinely need.
 */
public final class Hooks {
    private static final String V = "()V";
    private static final String MINECRAFT = "net.minecraft.client.Minecraft";
    private static final String KEY_BINDING = "net.minecraft.client.settings.KeyBinding";
    private static final String GUI_INGAME = "net.minecraft.client.gui.GuiIngame";
    private static final String GUI_SCREEN = "net.minecraft.client.gui.GuiScreen";
    private static final String GUI_INGAME_FORGE = "net.minecraftforge.client.GuiIngameForge";
    private static final String ENTITY_RENDERER = "net.minecraft.client.renderer.EntityRenderer";

    private Hooks() {
    }

    public static void register() {
        // game tick: used to start the client on the game thread and to open the GUI
        HookRegistry.hook(MINECRAFT, "runTick", V).at(Position.HEAD).calls("tickPre").add();
        HookRegistry.hook(MINECRAFT, "runTick", V).at(Position.RETURN).calls("tickPost").add();

        // keys pressed while playing
        HookRegistry.hook(KEY_BINDING, "setKeyBindState", "(IZ)V")
                .at(Position.HEAD).calls("keyState", "(IZ)V").args("0,1").add();

        // keys pressed inside a screen (main menu, pause menu)
        HookRegistry.hook(GUI_SCREEN, "handleKeyboardInput", V)
                .at(Position.HEAD).calls("guiKeyboardInput").optional().add();

        // 2D overlay (Forge and vanilla/Lunar/Badlion variants)
        HookRegistry.hook(GUI_INGAME_FORGE, "renderGameOverlay", "(F)V")
                .at(Position.AFTER_INVOKE).calls("render2D")
                .namesFrom(GUI_INGAME).optional()
                .invokingUnmapped(GUI_INGAME_FORGE, "renderTitle", "(IIF)V").add();
        HookRegistry.hook(GUI_INGAME, "renderGameOverlay", "(F)V")
                .at(Position.RETURN).calls("render2D").add();

        // 3D world pass: ESP is drawn right before the hand is rendered
        HookRegistry.hook(ENTITY_RENDERER, "renderWorldPass", "(IFJ)V")
                .at(Position.HEAD).calls("render3DPre", "(F)V").args("1").add();
        HookRegistry.hook(ENTITY_RENDERER, "renderWorldPass", "(IFJ)V")
                .at(Position.BEFORE_FIELD).calls("render3DPost")
                .field(ENTITY_RENDERER, "renderHand", "Z").add();
    }
}
