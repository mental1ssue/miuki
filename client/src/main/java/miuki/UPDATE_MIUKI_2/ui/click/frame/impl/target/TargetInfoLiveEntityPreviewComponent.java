package miuki.su.ui.click.frame.impl.target;

import miuki.su.ui.click.frame.impl.target.TargetInfoEntityPreviewComponent;
import miuki.su.ui.click.frame.impl.target.TargetInfoPreviewComponent;
import miuki.su.wrapper.impl.EntityLivingBase;

public class TargetInfoLiveEntityPreviewComponent
extends TargetInfoEntityPreviewComponent {
    private final TargetInfoPreviewComponent preview;

    public TargetInfoLiveEntityPreviewComponent(TargetInfoPreviewComponent targetInfoPreviewComponent, double d, double d2) {
        super(d, d2);
        this.preview = targetInfoPreviewComponent;
    }

    @Override
    public EntityLivingBase getEntity() {
        return this.preview.getTarget();
    }
}
