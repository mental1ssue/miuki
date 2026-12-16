package miuki.inject;

import miuki.inject.HookRegistry.Position;

/**
 * The complete list of places miuki touches vanilla code. Deliberately short:
 * every hook here is one a module or the GUI genuinely needs.
 */
public final class Hooks {
    private static final String V = "()V";
    private static final String MINECRAFT = "net.minecraft.client.Minecraft";
    private static final String KEY_BINDING = "net.minecraft.client.settings.KeyBinding";
    private static final String GUI_INGAME = "net.minecraft.client.gui.GuiIngame";
    private static final String GUI_SCREEN = "net.minecraft.client.gui.GuiScreen";
    private static final String GUI_INGAME_FORGE = "net.minecraftforge.client.GuiIngameForge";
    private static final String ENTITY_RENDERER = "net.minecraft.client.renderer.EntityRenderer";
    private static final String PLAYER_SP = "net.minecraft.client.entity.EntityPlayerSP";
    private static final String MOVEMENT_INPUT = "net.minecraft.util.MovementInput";
    private static final String MOVEMENT_INPUT_OPTIONS = "net.minecraft.util.MovementInputFromOptions";
    private static final String RENDER_MANAGER = "net.minecraft.client.renderer.entity.RenderManager";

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

        // scaffold: movement packet (rotation + placement), movement input (sneak / jump / sprint)
        HookRegistry.hook(PLAYER_SP, "onUpdateWalkingPlayer", V).at(Position.HEAD).calls("walkPre").optional().add();
        HookRegistry.hook(PLAYER_SP, "onUpdateWalkingPlayer", V).at(Position.RETURN).calls("walkPost").optional().add();
        HookRegistry.hook(MOVEMENT_INPUT_OPTIONS, "updatePlayerMoveState", V)
                .at(Position.RETURN).calls("moveInput").namesFrom(MOVEMENT_INPUT).optional().add();

        // scaffold: draw the local player with the rotation the server sees (visible in F5)
        HookRegistry.hook(RENDER_MANAGER, "doRenderEntity", "(Lnet/minecraft/entity/Entity;DDDFFZ)Z")
                .at(Position.HEAD).calls("renderEntityPre", "(Ljava/lang/Object;)V").args("0").optional().add();
        HookRegistry.hook(RENDER_MANAGER, "doRenderEntity", "(Lnet/minecraft/entity/Entity;DDDFFZ)Z")
                .at(Position.RETURN).calls("renderEntityPost").optional().add();
    }
}
