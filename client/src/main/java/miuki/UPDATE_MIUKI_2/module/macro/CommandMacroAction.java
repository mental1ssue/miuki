package miuki.su.module.macro;

import miuki.su.module.macro.CommandMacro;
import miuki.su.module.macro.MacroAction;
import miuki.su.wrapper.impl.Minecraft;

class CommandMacroAction
implements MacroAction {
    private final CommandMacro macro;

    CommandMacroAction(CommandMacro commandMacro) {
        this.macro = commandMacro;
    }

    @Override
    public boolean isFinished() {
        return true;
    }

    @Override
    public void tick() {
        Minecraft.a_xH_J().sendChatMessage(this.macro.getName());
    }
}

