package miuki.su.ui.click.frame.impl;

import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import miuki.su.ui.click.frame.impl.FrameMacros;
import miuki.su.ui.click.frame.impl.FrameMacrosEditor;
import java.awt.Point;

class FrameMacrosEditorRefreshFrameMouseListener
implements GuiMouseListener {
    final FrameMacros j;
    final FrameMacrosEditor k;

    @Override
    public void g(Point point, MouseClickButton mouseClickButton) {
        this.j.l$src$Lmiuki_su_ui_click_frame_impl_FrameMacrosEditor_$1712c36();
    }

    FrameMacrosEditorRefreshFrameMouseListener(FrameMacrosEditor frameMacrosEditor, FrameMacros frameMacros) {
        this.k = frameMacrosEditor;
        this.j = frameMacros;
    }
}

