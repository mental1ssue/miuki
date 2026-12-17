package miuki.su.module.render.proj;

import miuki.su.wrapper.impl.EntityEnderPearl;
import java.awt.Color;

public interface IProjectile {
    default float getCollisionRadius() {
        return 0.125f;
    }

    boolean matches(EntityEnderPearl entity);

    default float getCollisionHeight() {
        return 0.25f;
    }

    Color getColor();
}
