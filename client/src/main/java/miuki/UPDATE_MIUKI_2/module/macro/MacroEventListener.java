package miuki.su.module.macro;

import miuki.su.MiukiClient;
import miuki.su.event.EventHandler;
import miuki.su.event.EventListener;
import miuki.su.event.impl.EventKeyPress;
import miuki.su.event.impl.EventMouseButton;
import miuki.su.event.impl.EventPreTick;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.Macro;
import miuki.su.module.macro.MacroAction;
import miuki.su.wrapper.impl.Minecraft;
import java.util.List;

public class MacroEventListener
implements EventListener {
    private MacroAction activeAction;

    private boolean startMacro(Macro macro) {
        MacroAction nextAction = macro.createAction();
        if (nextAction == null) {
            return false;
        }
        if (this.activeAction != null) {
            this.activeAction.cancel();
            nextAction.inheritState(this.activeAction);
        }
        this.activeAction = nextAction;
        return true;
    }

    @EventHandler
    public void onTick(EventPreTick event) {
        if (this.activeAction == null) {
            return;
        }
        this.activeAction.tick();
        if (this.activeAction.isFinished()) {
            this.activeAction = null;
        }
    }


    @EventHandler
    public void onMouseButton(EventMouseButton event) {
        if (event.getButtonState()) {
            int binding = -100 + event.getButton();
            List<Macro> macros = MiukiClient.INSTANCE.getMacrosManager().getMacros(binding);
            for (Macro macro : macros) {
                if (macro.activateIfMatched(binding) && this.startMacro(macro)) {
                    break;
                }
            }
        }
    }

    @EventHandler
    public void onKeyPress(EventKeyPress event) {
        if (event.isDown()) {
            return;
        }
        if (event.getThePlayer().isNull()) {
            return;
        }
        if (Minecraft.a_pt_1_w().isInstance(MappedClasses.qo)) {
            return;
        }
        int binding = event.getKey();
        List<Macro> macros = MiukiClient.INSTANCE.getMacrosManager().getMacros(binding);
        for (Macro macro : macros) {
            if (macro.activateIfMatched(binding) && this.startMacro(macro)) {
                break;
            }
        }
    }
}

