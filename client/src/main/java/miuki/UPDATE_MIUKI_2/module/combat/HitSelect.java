package miuki.su.module.combat;

import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.module.combat.wtap.WTapRightClickUseCancelMode;
import miuki.su.module.combat.wtap.WTapSprintResetMode;
import miuki.su.unmap.ModeSelection;
import miuki.su.value.ModeValue;
import miuki.su.value.NumberValue;
import miuki.su.value.SubModuleValue;

public class HitSelect
extends Mod {
    private final SubModuleValue<WTapRightClickUseCancelMode> rightClickUseCancel = new WTapRightClickUseCancelMode(this, "Right-click use cancel").getSelectionValue();
    private final NumberValue chance;
    private final SubModuleValue<WTapSprintResetMode> sprintReset = new WTapSprintResetMode(this, "Normal").getSelectionValue();
    private static final long MODULE_ID = 0L;
    private final ModeValue mode = ModeValue.create((Object)this, "Mode", this.rightClickUseCancel, this.rightClickUseCancel, this.sprintReset);

    @Override
    public String getDetailedSuffix() {
        return this.getSimpleSuffix() + " " + this.chance.getDisplayValue() + "%";
    }


    public HitSelect() {
        super("HitSelect", 0, (int)MODULE_ID, Category.COMBAT, "");
        this.chance = NumberValue.create(this, "Chance", "#", "%", 0.0, 90.0, 100.0);
        this.addValue(this.mode, this.chance);
        this.mode.setDescription("Mode");
        this.chance.setMaximumFractionDigits(0);
    }

    public boolean shouldTrigger() {
        return (Double)this.chance.java_lang_Object_K() >= Math.random() * 100.0;
    }

    public boolean isRightClickCancelActive() {
        if (!this.rightClickUseCancel.isSelected()) {
            return false;
        }
        return this.rightClickUseCancel.getInstance().isCancelActive();
    }

    @Override
    public String getSimpleSuffix() {
        return ((ModeSelection)this.mode.java_lang_Object_K()).getName();
    }
}

