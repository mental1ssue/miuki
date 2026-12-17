package miuki.su.module.render.animations;

import miuki.su.module.Mod;
import miuki.su.module.SubModule;
import miuki.su.module.render.Animations;

public abstract class AnimationsMode
extends SubModule<Animations> {
    public boolean shouldBlock() {
        return false;
    }

    public abstract boolean isBlocking();

    public AnimationsMode(Mod parent, String name) {
        super(parent, name);
    }
}
