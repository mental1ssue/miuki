package miuki.su.module.none;

import miuki.su.module.Category;
import miuki.su.module.Mod;

public class CPSMod
extends Mod {
    private static final String NAME = "CPSMod";

    public CPSMod() {
        super(NAME, 0, 0, Category.NONE, null);
    }

    @Override
    public void onFinishModuleInitialization() {
    }
}

