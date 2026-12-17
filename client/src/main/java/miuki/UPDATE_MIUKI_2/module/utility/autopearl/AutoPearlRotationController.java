package miuki.su.module.utility.autopearl;

import miuki.su.module.utility.AutoPearl;
import miuki.su.rotation.AdaptiveRotationController;

public class AutoPearlRotationController
extends AdaptiveRotationController {
    final Float pitch;
    final AutoPearl module;

    public AutoPearlRotationController(AutoPearl autoPearl, Float pitch) {
        this.module = autoPearl;
        this.pitch = pitch;
    }

    @Override
    public void setTargetRotation(float yaw, float pitch) {
        super.setTargetRotation(yaw, this.pitch.floatValue());
    }
}
