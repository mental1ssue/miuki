package miuki.su.module.render.trajectories;

import miuki.su.module.render.proj.ArrowProjectile;

public class WideArrowProjectile extends ArrowProjectile {
    @Override
    public float getCollisionRadius() {
        return 0.5f;
    }
}
