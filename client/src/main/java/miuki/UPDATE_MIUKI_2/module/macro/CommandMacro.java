package miuki.su.module.macro;

import miuki.su.module.Macro;
import miuki.su.module.macro.CommandMacroAction;
import miuki.su.module.macro.MacroAction;

public class CommandMacro
extends Macro {
    @Override
    public MacroAction createAction() {
        return new CommandMacroAction(this);
    }

    public CommandMacro(String name) {
        super(name);
    }
}

