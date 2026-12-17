package miuki.su.module.blatant.blockin;

import miuki.su.module.blatant.blockin.BlockPlacementGraph;

public interface BlockInMovementController {
    void setInput(boolean forward, boolean backward, boolean left, boolean right, boolean jump, boolean sneak);

    void applySnapshot(BlockPlacementGraph snapshot);

    void tick();

    void initialize();
}
