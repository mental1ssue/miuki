package miuki.su.module.render.hud;

import miuki.su.event.EventHandler;
import miuki.su.event.EventPriority;
import miuki.su.event.impl.EventKeyPress;
import miuki.su.event.impl.EventMouseButton;
import miuki.su.event.impl.SyntheticAttackRequestEvent;
import miuki.su.module.none.ClientSettings;
import miuki.su.module.render.hud.HudModule;
import miuki.su.module.render.hud.HudModuleGroup;
import miuki.su.ui.click.frame.impl.hud.KeystrokesHudFrame;
import miuki.su.unmap.ModeOption;
import miuki.su.value.BooleanValue;
import miuki.su.value.ModeValue;
import miuki.su.wrapper.impl.KeyBinding;
import miuki.su.wrapper.impl.Minecraft;

public class KeystrokesHudModule
extends HudModule {
    public final ModeOption keyboardKeyStyle = new ModeOption("Keyboard");
    public final ModeOption mouseIconStyle;
    public final ModeValue mouseStyle;
    public final ModeValue keyStyle;
    public final BooleanValue showCpsOnly;
    public final ModeOption mouseButtonStyle;
    public final BooleanValue showSpacebar;
    public final ModeOption arrowKeyStyle = new ModeOption("Arrow");

    @EventHandler
    public void onKeyPress(EventKeyPress eventKeyPress) {
        KeystrokesHudFrame keystrokesHudFrame = ClientSettings.getFrame(KeystrokesHudFrame.class);
        if (keystrokesHudFrame == null) {
            return;
        }
        keystrokesHudFrame.handleKeyEvent(eventKeyPress);
    }

    public KeystrokesHudModule() {
        super("Keystrokes", HudModuleGroup.HUD, "keystrokes", KeystrokesHudFrame.class);
        this.keyStyle = ModeValue.create((Object)this, "Key Style", this.keyboardKeyStyle, this.keyboardKeyStyle, this.arrowKeyStyle);
        this.mouseButtonStyle = new ModeOption("Button");
        this.mouseIconStyle = new ModeOption("Icon");
        this.mouseStyle = ModeValue.create((Object)this, "Mouse Style", this.mouseButtonStyle, this.mouseButtonStyle, this.mouseIconStyle);
        this.showSpacebar = BooleanValue.create(this, "Show Spacebar", true);
        this.showCpsOnly = BooleanValue.create(this, "Show CPS Only", false);
        this.setSuffix("Shows when your movement keys or mouse buttons are pressed\nAs well as mouse clicks per second");
        this.addValue(this.keyStyle, this.mouseStyle, this.showSpacebar, this.showCpsOnly);
    }

    public void updateKeyState(KeyBinding keyBinding, boolean pressed) {
        KeystrokesHudFrame keystrokesHudFrame = ClientSettings.getFrame(KeystrokesHudFrame.class);
        if (keystrokesHudFrame == null) {
            return;
        }
        keystrokesHudFrame.updateKeyState(keyBinding, pressed);
    }


    @EventHandler(priority=EventPriority.HIGHEST)
    public void onSyntheticAttack(SyntheticAttackRequestEvent event) {
        if (event.isCanceled() || Minecraft.currentScreen().isNotNull()) {
            return;
        }
        KeystrokesHudFrame keystrokesHudFrame = ClientSettings.getFrame(KeystrokesHudFrame.class);
        if (keystrokesHudFrame == null) {
            return;
        }
        keystrokesHudFrame.registerSyntheticAttack();
    }

    @EventHandler
    public void onMouseButton(EventMouseButton eventMouseButton) {
        KeystrokesHudFrame keystrokesHudFrame = ClientSettings.getFrame(KeystrokesHudFrame.class);
        if (keystrokesHudFrame == null) {
            return;
        }
        keystrokesHudFrame.handleMouseEvent(eventMouseButton);
        if (!eventMouseButton.getButtonState()) {
            return;
        }
        if (Minecraft.currentScreen().isNotNull()) {
            return;
        }
        keystrokesHudFrame.getCpsCounter().recordClick(eventMouseButton.getButton());
    }
}

