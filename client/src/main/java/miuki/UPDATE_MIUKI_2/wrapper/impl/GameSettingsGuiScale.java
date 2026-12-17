package miuki.su.wrapper.impl;

import miuki.su.mapping.mappings.MGameSettingsGuiScale;
import miuki.su.wrapper.Wrapper;

public class GameSettingsGuiScale
extends Wrapper {
    public GameSettingsGuiScale(Object handle) {
        super(handle);
    }

    public Vec3 getBase() {
        return new Vec3(MGameSettingsGuiScale.getBase(GameSettingsGuiScale.vapeInstance.getMappingsMapperCompat().vecDeltaCodec, this.I));
    }
}
