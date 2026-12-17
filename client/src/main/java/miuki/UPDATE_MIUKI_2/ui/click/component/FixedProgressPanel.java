package miuki.su.ui.click.component;

import miuki.su.ui.click.GuiMouseEvent;
import miuki.su.ui.click.component.PanelComponent;
import miuki.su.ui.click.frame.FrameScrollbarPlacement;

public class FixedProgressPanel
extends PanelComponent {
    double preferredHeight = 0.0;
    private static final String WRAP_LAYOUT_CONSTRAINT = "wrap";

    @Override
    public void v() {
    }

    @Override
    public double x() {
        return 100.0;
    }

    @Override
    public double C() {
        return this.preferredHeight;
    }

    public FixedProgressPanel() {
        super(100.0, 0.0);
        this.setShowDisabledOverlay(false);
        this.t(24.0);
        this.F(FrameScrollbarPlacement.OUTSIDE);
        this.l$src$Lmiuki_su_ui_click_layout_ComponentLayout_$di1tij().M(WRAP_LAYOUT_CONSTRAINT);
        this.o(100.0);
        this.N(false);
    }

    @Override
    public void Y() {
    }

    @Override
    public void g(GuiMouseEvent mouseEvent) {
    }

    @Override
    public void V() {
    }
}
