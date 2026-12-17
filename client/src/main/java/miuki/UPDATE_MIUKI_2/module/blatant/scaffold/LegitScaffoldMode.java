package miuki.su.module.blatant.scaffold;

import miuki.su.config.ClientSettings;
import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPostTick;
import miuki.su.event.impl.EventPreEntityUpdate;
import miuki.su.input.KeyBindingHelper;
import miuki.su.module.Mod;
import miuki.su.module.SubModule;
import miuki.su.module.blatant.Scaffold;
import miuki.su.rotation.RotationManager;
import miuki.su.utils.TimerUtil;
import miuki.su.value.BooleanValue;
import miuki.su.value.RandomValue;
import miuki.su.wrapper.impl.AxisAlignedBB;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.ForgeVersion;
import miuki.su.wrapper.impl.GameSettings;
import miuki.su.wrapper.impl.KeyBinding;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.MovementInput;

public class LegitScaffoldMode
extends SubModule<Scaffold> {
    private long sneakDelayMs;
    private boolean sneakKeyWasDown;
    private Scaffold scaffold;
    private final TimerUtil standDelayTimer;
    protected final BooleanValue requireSneak;
    private final RandomValue sneakDelay = RandomValue.createWithDescription(this, "Sneak delay", "#", "", 0.0, 100.0, 200.0, 500.0, 1.0, "Delay until standing after sneaking");
    private final TimerUtil edgeSneakTimer;

    public boolean shouldScaffold(EntityPlayerSP player) {
        if (Minecraft.currentScreen().isNotNull()) {
            return false;
        }
        if (this.requireSneak.getEffectiveValue().booleanValue() && !ClientSettings.isPhysicalKeyDown(Minecraft.gameSettings().d$src$Lgg_vape_wrapper_impl_KeyBinding_$adn2z0())) {
            return false;
        }
        if (player.S$src$Z$151gttj()) {
            return false;
        }
        if (this.scaffold.isPitchCheckEnabled() && (double)player.V() < this.scaffold.getPitchThreshold()) {
            return false;
        }
        return ((Scaffold)this.getParent()).canActivate();
    }


    public LegitScaffoldMode(Mod parent, String name) {
        super(parent, name);
        this.requireSneak = BooleanValue.create(this, "Require sneak", false, "Must be holding sneak to scaffold");
        this.scaffold = (Scaffold)this.getParent();
        this.edgeSneakTimer = new TimerUtil();
        this.standDelayTimer = new TimerUtil();
        this.addValue(this.sneakDelay, this.requireSneak);
    }

    @Override
    public void onEnable() {
        this.sneakDelayMs = (long)this.sneakDelay.getRandomValue();
    }

    @EventHandler
    public void onPreEntityUpdate(EventPreEntityUpdate eventPreEntityUpdate) {
        boolean atEdge;
        if (!eventPreEntityUpdate.getEntity().equals(Minecraft.thePlayer())) {
            return;
        }
        String threadName = "Client thread";
        if (ForgeVersion.MC_1_16_5.d()) {
            threadName = "Render thread";
        }
        if (!Thread.currentThread().getName().equals(threadName)) {
            return;
        }
        EntityPlayerSP player = Minecraft.thePlayer();
        if (!this.shouldScaffold(player)) {
            return;
        }
        MovementInput movementInput = player.movementInput();
        GameSettings gameSettings = Minecraft.gameSettings();
        KeyBinding sneakKey = gameSettings.d$src$Lgg_vape_wrapper_impl_KeyBinding_$adn2z0();
        this.sneakKeyWasDown = ClientSettings.isPhysicalKeyDown(sneakKey);
        boolean shouldSneak = false;
        float forwardInput = movementInput.D();
        if (RotationManager.INSTANCE.hasAdaptiveController()) {
            forwardInput = 0.0f;
            if (ClientSettings.isPhysicalKeyDown(gameSettings.Y())) {
                forwardInput += 1.0f;
            }
            if (ClientSettings.isPhysicalKeyDown(gameSettings.s())) {
                forwardInput -= 1.0f;
            }
        }
        atEdge = forwardInput <= 0.0f;
        if (forwardInput > 0.0f) {
            atEdge = false;
        }
        if (atEdge && player.b$src$Z$fqlxe4()) {
            AxisAlignedBB boundingBox;
            if (ForgeVersion.MC_1_8_9.d()) {
                boundingBox = player.R$src$Lgg_vape_wrapper_impl_AxisAlignedBB_$r19dfl();
            } else {
                AxisAlignedBB currentBox = player.R$src$Lgg_vape_wrapper_impl_AxisAlignedBB_$r19dfl();
                boundingBox = currentBox.copy();
            }
            double motionX = player.t();
            double offsetY = -1.0;
            double motionZ = player.T();
            AxisAlignedBB checkBox = boundingBox.expand(-0.2, 0.0, -0.2).k(motionX, offsetY, motionZ);
            int collisionCount = Minecraft.theWorld().i(player, checkBox).size();
            if (collisionCount == 0) {
                shouldSneak = true;
            }
        }
        boolean skipTimerReset = false;
        if (!shouldSneak && !this.edgeSneakTimer.hasTimeElapsed(this.sneakDelayMs) && this.sneakDelayMs > 30L) {
            shouldSneak = true;
            skipTimerReset = true;
        }
        if (player.b$src$Z$fqlxe4()) {
            if (shouldSneak) {
                if (!player.P()) {
                    this.sneakDelayMs = (long)this.sneakDelay.getRandomValue();
                }
                KeyBindingHelper.setPressedAndTick(sneakKey, true);
                this.standDelayTimer.reset();
                if (!skipTimerReset) {
                    this.edgeSneakTimer.reset();
                }
            } else if (this.requireSneak.getEffectiveValue().booleanValue()) {
                if (!this.standDelayTimer.hasTimeElapsed(1000L) && forwardInput < 0.0f) {
                    KeyBindingHelper.setPressedAndTick(sneakKey, false);
                }
            } else if (!this.sneakKeyWasDown) {
                KeyBindingHelper.setPressedAndTick(sneakKey, false);
            }
        }
    }

    @EventHandler
    public void onPostTick(EventPostTick eventPostTick) {
        EntityPlayerSP player = Minecraft.thePlayer();
        if (!this.shouldScaffold(player)) {
            return;
        }
        GameSettings gameSettings = Minecraft.gameSettings();
        KeyBinding sneakKey = gameSettings.d$src$Lgg_vape_wrapper_impl_KeyBinding_$adn2z0();
        KeyBindingHelper.setPressedAndTick(sneakKey, this.sneakKeyWasDown);
    }
}
