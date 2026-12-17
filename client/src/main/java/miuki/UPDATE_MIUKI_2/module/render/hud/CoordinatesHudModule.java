package miuki.su.module.render.hud;

import miuki.su.module.render.hud.HudModule;
import miuki.su.module.render.hud.HudModuleGroup;
import miuki.su.ui.click.frame.impl.hud.CoordinatesHudFrame;
import miuki.su.unmap.ModeOption;
import miuki.su.value.ModeValue;

public class CoordinatesHudModule
extends HudModule {
    public final ModeOption verticalMode = new ModeOption("Vertical");
    public final ModeOption horizontalMode = new ModeOption("Horizontal");
    public final ModeValue displayMode = ModeValue.create((Object)this, "Display Type", this.horizontalMode, this.horizontalMode, this.verticalMode);

    public CoordinatesHudModule() {
        super("Coords", HudModuleGroup.HUD, "coords", CoordinatesHudFrame.class);
        this.setSuffix("Shows your current XYZ coordinates");
        this.addValue(this.displayMode);
    }
}
