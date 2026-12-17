package miuki.su.module.combat.silentaura;

import miuki.su.MiukiClient;
import miuki.su.click.ClickButton;
import miuki.su.click.ClickEngine;
import miuki.su.module.Category;
import miuki.su.module.combat.ClickerMod;
import miuki.su.module.combat.SilentAura;
import miuki.su.module.render.Animations;
import miuki.su.value.BooleanValue;
import miuki.su.wrapper.impl.EntityPlayerSP;

public class SilentAuraClicker
extends ClickerMod {
    private static final String CLICKER_NAME = "auraClicker";
    private final SilentAura silentAura;

    @Override
    public boolean isClickCycleBlocked() {
        if (!this.silentAura.isEnabled()) {
            return true;
        }
        return !this.silentAura.canClickAttack();
    }

    @Override
    public boolean shouldSimulateBlockHit(ClickEngine clickEngine, EntityPlayerSP player) {
        Animations animations = MiukiClient.INSTANCE.getModManager().getMod(Animations.class);
        return animations != null && animations.shouldBlock();
    }

    @Override
    public boolean isVisible() {
        return false;
    }

    public SilentAuraClicker(SilentAura silentAura) {
        super(CLICKER_NAME, 0, Category.NONE);
        this.silentAura = silentAura;
        ClickEngine clickEngine = new ClickEngine(ClickButton.LEFT, silentAura.getAttackRate(), silentAura.getLimitToItems(), silentAura.getAllowedItems(), silentAura.getRequireMouseDown(), null, new BooleanValue((Object)null, "", false), this);
        this.setClickEngine(clickEngine);
        this.setEnabled(true);
    }
}
