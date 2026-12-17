package miuki.su.ui.click.frame.impl.profile;

import miuki.su.ui.click.GuiMouseListener;
import miuki.su.ui.click.MouseClickButton;
import miuki.su.ui.click.frame.impl.profile.ProfilePublishEditorPanel;
import java.awt.Point;

public class ProfilePublishEditorBooleanToggleClickHandler
implements GuiMouseListener {
    private final ProfilePublishEditorPanel editorPanel;

    @Override
    public void g(Point point, MouseClickButton mouseClickButton) {
        this.editorPanel.toggleFriendsOnlyVisibility();
    }


    public ProfilePublishEditorBooleanToggleClickHandler(ProfilePublishEditorPanel profilePublishEditorPanel) {
        this.editorPanel = profilePublishEditorPanel;
    }
}

