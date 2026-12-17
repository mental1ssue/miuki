package miuki.su.module.render.hud;

import miuki.su.module.render.hud.HudModule;
import miuki.su.module.render.hud.HudModuleGroup;
import miuki.su.ui.click.frame.impl.hud.ArmorStatusHudFrame;
import miuki.su.value.BooleanValue;

public class ArmorStatusHudModule
extends HudModule {
    public final BooleanValue compact = BooleanValue.create(this, "Compact", false);

    public ArmorStatusHudModule() {
        super("Armor Status", HudModuleGroup.HUD, "armor_status", ArmorStatusHudFrame.class);
        this.setSuffix("Shows your currently equipped armor, and its durability");
        this.addValue(this.compact);
    }
}
