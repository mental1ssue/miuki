package miuki.su.config;

import miuki.su.module.blatant.AutoAnchor;
import miuki.su.module.combat.AimAssist;
import miuki.su.module.combat.Triggerbot;
import miuki.su.module.combat.HitSwap;
import miuki.su.module.combat.CrystalAura;
import miuki.su.module.combat.Sprint;
import miuki.su.module.utility.AutoTotem;
import miuki.su.module.utility.WindCharge;
import miuki.su.wrapper.impl.ForgeVersion;

public class Minecraft121BuiltinProfile
extends BuiltinProfile {
    private static final String PROFILE_NAME = "Modern PVP";

    @Override
    protected void configureModules() {
        this.selectModule(Triggerbot.class);
        this.selectModule(AimAssist.class);
        this.selectModule(HitSwap.class);
        this.selectModule(Sprint.class);
        this.selectModule(CrystalAura.class);
        this.selectModule(AutoTotem.class);
        this.selectModule(AutoAnchor.class);
        this.selectModule(WindCharge.class);
    }

    public Minecraft121BuiltinProfile() {
        super(PROFILE_NAME);
    }

    @Override
    public boolean isApplicable() {
        return ForgeVersion.MC_1_21_0.d();
    }
}
