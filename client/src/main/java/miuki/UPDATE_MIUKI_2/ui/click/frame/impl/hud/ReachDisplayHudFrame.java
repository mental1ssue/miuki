package miuki.su.ui.click.frame.impl.hud;

import miuki.su.MiukiClient;
import miuki.su.module.render.hud.ReachDisplayHudModule;
import miuki.su.ui.click.frame.impl.hud.HudModuleConfigFrameBase;
import miuki.su.ui.font.SmoothFontRenderer;
import miuki.su.unmap.NumberFormat;

public class ReachDisplayHudFrame
extends HudModuleConfigFrameBase {
    private final NumberFormat distanceFormat = new NumberFormat("0.00");
    private final ReachDisplayHudModule reachDisplay = (ReachDisplayHudModule)this.getModule();

    @Override
    public String getName() {
        return "ReachDisplayFrame";
    }

    @Override
    public void renderHudContent() {
        SmoothFontRenderer smoothFontRenderer = MiukiClient.INSTANCE.getFontManager().K(1.0, true);
        String distanceText = this.distanceFormat.format(this.reachDisplay.getLastReach());
        if (this.reachDisplay.getLastReach() == 0.0f) {
            distanceText = "0.00";
        }
        distanceText += " blocks";
        smoothFontRenderer.d(distanceText, this.G$src$D$1b2f02a() + 5.0,
                this.n() + 5.5, this.getEditorForegroundColor());
    }

    @Override
    public double A() {
        return 50.0;
    }

    @Override
    public double L() {
        return 20.0;
    }

    public ReachDisplayHudFrame() {
        super(ReachDisplayHudModule.class);
    }
}
