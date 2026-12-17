package miuki.su.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import miuki.su.MiukiClient;
import miuki.su.manager.ModManager;
import miuki.su.module.Mod;
import miuki.su.module.combat.AimAssist;
import miuki.su.module.combat.LeftClicker;
import miuki.su.module.combat.Reach;
import miuki.su.module.combat.Velocity;
import miuki.su.ui.click.frame.impl.VisibleModuleListFrame;
import java.util.ArrayList;
import java.util.List;

public class ModuleProfileMetadataCodec {
    private final List<Mod> selectedModules = new ArrayList<Mod>();

    public void addModule(Mod module) {
        if (this.selectedModules.contains(module)) {
            return;
        }
        this.selectedModules.add(module);
        module.setFavorite(true);
        VisibleModuleListFrame.e();
        MiukiClient.INSTANCE.saveAndStop();
    }

    public int getVisibleModuleCount() {
        int visibleCount = 0;
        for (Mod module : this.selectedModules) {
            if (!module.isEnabled()) continue;
            ++visibleCount;
        }
        return visibleCount;
    }

    public List<Mod> getSelectedModules() {
        return this.selectedModules;
    }


    public void removeModule(Mod module) {
        if (!this.selectedModules.contains(module)) {
            return;
        }
        this.selectedModules.remove(module);
        module.setFavorite(false);
        VisibleModuleListFrame.e();
        MiukiClient.INSTANCE.saveAndStop();
    }

    public void loadJson(JsonObject object) {
        if (object.has("modules")) {
            this.selectedModules.clear();
            JsonArray modulesJson = object.get("modules").getAsJsonArray();
            for (JsonElement moduleElement : modulesJson) {
                Mod module = MiukiClient.INSTANCE.getModManager().getMod(moduleElement.getAsString());
                if (module == null) continue;
                this.addModuleWithoutSaving(module);
            }
            VisibleModuleListFrame.e();
        }
    }

    private void addModuleWithoutSaving(Mod module) {
        if (this.selectedModules.contains(module)) {
            return;
        }
        this.selectedModules.add(module);
        module.setFavorite(true);
    }

    public ModuleProfileMetadataCodec() {
        ModManager modManager = MiukiClient.INSTANCE.getModManager();
        this.addModuleWithoutSaving(modManager.getMod(LeftClicker.class));
        this.addModuleWithoutSaving(modManager.getMod(AimAssist.class));
        this.addModuleWithoutSaving(modManager.getMod(Reach.class));
        this.addModuleWithoutSaving(modManager.getMod(Velocity.class));
    }

    public JsonObject toJson() {
        JsonObject object = new JsonObject();
        JsonArray modulesJson = new JsonArray();
        for (Mod module : this.selectedModules) {
            modulesJson.add((JsonElement)new JsonPrimitive(module.getName()));
        }
        object.add("modules", (JsonElement)modulesJson);
        return object;
    }
}

