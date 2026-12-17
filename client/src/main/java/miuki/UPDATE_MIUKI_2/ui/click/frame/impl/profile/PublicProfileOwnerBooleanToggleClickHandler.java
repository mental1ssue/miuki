package miuki.su.ui.click.frame.impl.profile;

import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import miuki.su.ui.click.component.value.BooleanToggleComponent;
import miuki.su.ui.click.frame.impl.profile.PublicProfileOwnerDetailsPanel;
import java.awt.Point;

class PublicProfileOwnerBooleanToggleClickHandler
implements GuiMouseListener {
    private final BooleanToggleComponent dependentToggle;

    @Override
    public void g(Point point, MouseClickButton mouseClickButton) {
        this.dependentToggle.setVisible(!this.dependentToggle.V$src$Z$1xhop3l());
    }

    PublicProfileOwnerBooleanToggleClickHandler(BooleanToggleComponent dependentToggle) {
        this.dependentToggle = dependentToggle;
    }

}

