package miuki.su.module.blatant;

import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.module.blatant.phase.HypixelPhase;
import miuki.su.value.SubModuleValue;
import java.awt.Color;

@Deprecated
public class Phase
extends Mod {
    private final SubModuleValue antiCheatSubModule = new HypixelPhase(this, "AntiCheat").getSelectionValue();

    @Override
    public boolean isBlatantMod() {
        return true;
    }

    public Phase() {
        super("Phase", new Color(73, 208, 176).getRGB(), Category.OTHER, "Phase/Clip through walls.");
    }
}
