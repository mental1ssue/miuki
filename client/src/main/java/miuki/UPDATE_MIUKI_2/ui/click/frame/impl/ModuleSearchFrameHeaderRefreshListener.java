package miuki.su.ui.click.frame.impl;

import miuki.su.ui.click.component.GuiRefreshListener;
import miuki.su.ui.click.frame.impl.ModuleSearchFrameHeader;

public class ModuleSearchFrameHeaderRefreshListener
implements GuiRefreshListener {
    final ModuleSearchFrameHeader Q;

    public ModuleSearchFrameHeaderRefreshListener(ModuleSearchFrameHeader moduleSearchFrameHeader) {
        this.Q = moduleSearchFrameHeader;
    }

    @Override
    public void onRefresh() {
        this.Q.l$src$V$11ec2hr();
    }
}
