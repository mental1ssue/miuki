package miuki.su.ui.click.component.module;

import miuki.su.MiukiClient;
import miuki.su.module.Mod;
import miuki.su.ui.click.component.GuiClickListener;
import miuki.su.ui.click.component.module.ModuleComponent;
import miuki.su.ui.click.frame.impl.ModuleCategoryFrame;

class ModuleComponentSelectModuleClickHandler
implements GuiClickListener {
    final Mod module;
    final ModuleComponent owner;
    final ModuleCategoryFrame categoryFrame;

    ModuleComponentSelectModuleClickHandler(ModuleComponent moduleComponent, Mod mod, ModuleCategoryFrame moduleCategoryFrame) {
        this.owner = moduleComponent;
        this.module = mod;
        this.categoryFrame = moduleCategoryFrame;
    }

    @Override
    public void onPrimaryClick() {
        MiukiClient.INSTANCE.getModuleProfileMetadataCodec().removeModule(this.module);
        this.categoryFrame.l$src$Z$193vdc5();
    }
}
