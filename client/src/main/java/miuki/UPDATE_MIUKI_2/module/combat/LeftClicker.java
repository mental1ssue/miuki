package miuki.su.module.combat;

import miuki.su.MiukiClient;
import miuki.su.click.ClickButton;
import miuki.su.click.ClickEngine;
import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPreTick;
import miuki.su.input.InputEventDispatcher;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.control.SharedModuleControlClaims;
import miuki.su.module.none.ClientSettings;
import miuki.su.module.render.Animations;
import miuki.su.rotation.RotationManager;
import miuki.su.ui.click.component.GuiComponent;
import miuki.su.unmap.ItemLimitData;
import miuki.su.unmap.ModeOption;
import miuki.su.utils.TimerUtil;
import miuki.su.value.BooleanValue;
import miuki.su.value.LimitValue;
import miuki.su.value.ModeValue;
import miuki.su.value.RandomValue;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.Packet;
import miuki.su.wrapper.impl.RayTraceResult;
import miuki.su.wrapper.impl.RayTraceResult_type;
import java.util.Arrays;

public class LeftClicker
extends ClickerMod {
    private boolean wasClicking = false;
    private final BooleanValue jitter;
    private final ModeOption normalMode;
    private final ModeOption extraPlusMode;
    private final LimitValue blockBreakItems;
    private final ModeOption extraMode;
    private final RandomValue cps;
    private final BooleanValue breakBlocks;
    private final BooleanValue triggerMode;
    private final LimitValue itemWhitelist;
    private final BooleanValue breakBlocksWhitelist;
    private final BooleanValue limitItems;
    private final BooleanValue holdToClick = BooleanValue.create(this, "Hold to click", true);
    private final TimerUtil breakBlockTimer;
    private boolean blocked = false;
    private final RandomValue breakBlocksDelay;
    private final ModeValue randomization;

    @Override
    public boolean shouldSimulateBlockHit(ClickEngine clickEngine, EntityPlayerSP player) {
        Animations animations = MiukiClient.INSTANCE.getModManager().getMod(Animations.class);
        if (Packet.A()) {
            boolean animationsEnabled = animations.shouldBlock();
            GuiComponent.setLegacyComponentState(new GuiComponent[2]);
            return animationsEnabled;
        }
        return animations != null && animations.shouldBlock();
    }

    @Override
    public boolean isTriggerModeEnabled() {
        return this.triggerMode.getEffectiveValue();
    }

    private boolean computeBlocked() {
        if (!ClientSettings.INSTANCE.isInputEnabled()) {
            return true;
        }
        if (!InputEventDispatcher.getInstance().getFocusState().isFocused()) {
            return true;
        }
        if (SharedModuleControlClaims.mouseButtons.isLocked()) {
            return true;
        }
        EntityPlayerSP player = Minecraft.thePlayer();
        if (player.isNull()) {
            return true;
        }
        if (!this.shouldAllowClick(player)) {
            if (miuki.su.config.ClientSettings.isAttackButtonDown()) {
                if (!Minecraft.gameSettings().F().isKeyDown()) {
                    // empty if block
                }
                this.suppressNextRelease = true;
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean isHitSelectActive() {
        HitSelect hitSelect = MiukiClient.INSTANCE.getModManager().getMod(HitSelect.class);
        if (hitSelect == null) {
            return false;
        }
        return hitSelect.isEnabled() && hitSelect.isRightClickCancelActive();
    }

    public boolean shouldAllowClick(EntityPlayerSP player) {
        if (!miuki.su.config.ClientSettings.isAttackButtonDown()) {
            this.breakBlockTimer.reset();
        }
        if (this.breakBlocks.getEffectiveValue().booleanValue() && this.breakBlockTimer.hasTimeElapsed((long)this.breakBlocksDelay.getRandomValue())) {
            if (Minecraft.currentScreen().isInstance(MappedClasses.Ft)) {
                return true;
            }
            if (this.breakBlocksWhitelist.getEffectiveValue().booleanValue() && !this.blockBreakItems.matches(player.getHeldItemHand())) {
                return true;
            }
            RayTraceResult rayTraceResult = RotationManager.INSTANCE.getNormalReachRayTrace();
            if (rayTraceResult.isNotNull() && rayTraceResult.getTypeOfHit().equals(RayTraceResult_type.block())) {
                return false;
            }
            this.breakBlockTimer.reset();
        }
        return true;
    }


    @Override
    public boolean isClickCycleBlocked() {
        return this.blocked;
    }

    @EventHandler
    public void updateBlockedState(EventPreTick eventPreTick) {
        this.blocked = this.computeBlocked();
        ClickEngine clickEngine = this.getClickEngine();
        if (this.blocked && InputEventDispatcher.getInstance().getFocusState().isFocused() && ClientSettings.INSTANCE.inputEnabled && Minecraft.currentScreen().isNull() && clickEngine.isActivationHeld() && !Minecraft.gameSettings().F().isKeyDown() && !this.wasClicking) {
            this.wasClicking = true;
            clickEngine.pressClickButton();
        } else {
            this.wasClicking = false;
        }
    }

    @Override
    public String getDetailedSuffix() {
        return this.cps.getDisplayValue() + "cps";
    }

    public LeftClicker() {
        super("AutoClicker");
        this.normalMode = new ModeOption("Normal");
        this.extraMode = new ModeOption("Extra");
        this.extraPlusMode = new ModeOption("Extra+");
        this.randomization = ModeValue.create((Object)this, "Randomization", this.extraMode, this.normalMode, this.extraMode, this.extraPlusMode);
        this.jitter = BooleanValue.create(this, "Jitter", false);
        this.cps = RandomValue.create(this, "CPS", "#.#", "", 1.0, 6.0, 13.0, 20.0);
        this.limitItems = BooleanValue.create(this, "Limit items", false);
        this.itemWhitelist = LimitValue.create(this, "autoclicker-allowed-items", "Item whitelist", LimitValue.ALLOW_LIST_COLOR, new ItemLimitData("swords"));
        this.triggerMode = BooleanValue.create(this, "Trigger mode", false, "Only clicks while hovering an entity");
        this.breakBlocks = BooleanValue.create(this, "Break blocks", false);
        this.breakBlocksDelay = RandomValue.create(this, "Break blocks delay", "#", "", 0.0, 0.0, 10.0, 2000.0);
        this.breakBlocksWhitelist = BooleanValue.create(this, "Break blocks whitelist", false);
        this.blockBreakItems = LimitValue.create(this, "autoclicker-blockbreak-items", "Items", LimitValue.ALLOW_LIST_COLOR, Arrays.asList(new ItemLimitData("pickaxes"), new ItemLimitData("shovels")));
        this.breakBlockTimer = new TimerUtil();
        this.limitItems.addDependentValues(this.itemWhitelist);
        this.limitItems.setCompactListValue(this.itemWhitelist);
        this.breakBlocks.addDependentValues(this.breakBlocksDelay, this.breakBlocksWhitelist);
        this.breakBlocksWhitelist.setCompactListValue(this.blockBreakItems);
        this.breakBlocksWhitelist.addDependentValues(this.blockBreakItems);
        this.addValue(this.holdToClick, this.triggerMode, this.breakBlocks, this.breakBlocksDelay, this.breakBlocksWhitelist, this.blockBreakItems, this.cps, this.randomization, this.jitter, this.limitItems, this.itemWhitelist);
        ClickEngine clickEngine = new ClickEngine(ClickButton.LEFT, this.cps, this.limitItems, this.itemWhitelist, this.holdToClick, this.randomization, this.jitter);
        this.setClickEngine(clickEngine);
        this.cps.setMaximumFractionDigits(0);
    }
}
