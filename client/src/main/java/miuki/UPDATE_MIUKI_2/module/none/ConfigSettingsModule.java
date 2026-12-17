package miuki.su.module.none;

import com.google.gson.JsonObject;
import miuki.su.module.Mod;
import miuki.su.value.Value;

public class ConfigSettingsModule
extends Mod {
    public void loadMatchingValues(JsonObject jsonObject) {
        for (Value<?, ?> value : this.getAllValues()) {
            if (!value.matchesJsonId(jsonObject)) continue;
            value.loadJson(jsonObject);
        }
    }

    public ConfigSettingsModule(String name) {
        super(name);
    }

}

