package miuki.su.config;

import miuki.su.MiukiClient;
import miuki.su.config.ModuleProfileMetadataCodec;
import miuki.su.config.Profile;
import miuki.su.manager.ModManager;
import miuki.su.module.Mod;
import miuki.su.ui.click.component.GuiComponent;
import java.util.ArrayList;

public abstract class BuiltinProfile
extends Profile {
    private static final String CLIENT_VERSION;
    private static GuiComponent[] sharedGuiComponents;

    private static void clearSelectedModules() {
        ModuleProfileMetadataCodec metadataCodec = MiukiClient.INSTANCE.getModuleProfileMetadataCodec();
        for (Mod module : new ArrayList<Mod>(metadataCodec.getSelectedModules())) {
            metadataCodec.removeModule(module);
        }
    }

    public static GuiComponent[] getSharedGuiComponents() {
        return sharedGuiComponents;
    }

    public final BuiltinProfile applyPreset() {
        BuiltinProfile.clearSelectedModules();
        this.configureModules();
        this.captureCurrentState();
        return this;
    }

    protected final void selectModule(Class<? extends Mod> moduleClass) {
        ModManager modManager = MiukiClient.INSTANCE.getModManager();
        Mod module = modManager.getMod(moduleClass);
        if (module == null) {
            return;
        }
        MiukiClient.INSTANCE.getModuleProfileMetadataCodec().addModule(module);
    }

    protected abstract void configureModules();

    protected BuiltinProfile(String name) {
        super(name, CLIENT_VERSION);
    }

    public abstract boolean isApplicable();


    static {
        BuiltinProfile.setSharedGuiComponents(null);
        CLIENT_VERSION = "4.21";
    }

    public static void setSharedGuiComponents(GuiComponent[] components) {
        sharedGuiComponents = components;
    }
}

