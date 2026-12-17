package miuki.su.config;

import miuki.su.module.blatant.Backtrack;
import miuki.su.module.combat.AimAssist;
import miuki.su.module.combat.LeftClicker;
import miuki.su.module.combat.Sprint;
import miuki.su.module.combat.velocity.VelocityPacketReceiveMode;
import miuki.su.module.combat.HitSelect;
import miuki.su.wrapper.impl.ForgeVersion;

public class BuiltinProfileState
extends BuiltinProfile {
    private static final String PROFILE_NAME = "Classic PVP";

    @Override
    protected void configureModules() {
        this.selectModule(AimAssist.class);
        this.selectModule(LeftClicker.class);
        this.selectModule(VelocityPacketReceiveMode.class);
        this.selectModule(HitSelect.class);
        this.selectModule(Sprint.class);
        this.selectModule(Backtrack.class);
    }

    @Override
    public boolean isApplicable() {
        return !ForgeVersion.MC_1_21_0.d();
    }

    public BuiltinProfileState() {
        super(PROFILE_NAME);
    }

}

