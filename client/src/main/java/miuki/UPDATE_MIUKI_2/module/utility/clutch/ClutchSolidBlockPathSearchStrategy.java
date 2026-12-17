package miuki.su.module.utility.clutch;

import miuki.su.module.utility.Clutch;
import miuki.su.module.utility.clutch.BlockPathSearchStrategy;
import miuki.su.module.utility.clutch.BlockPlacementNode;
import miuki.su.utils.BlockUtil;
import miuki.su.utils.datas.BlockData;
import miuki.su.wrapper.impl.Block;
import miuki.su.wrapper.impl.World;
import java.util.Vector;

public class ClutchSolidBlockPathSearchStrategy
implements BlockPathSearchStrategy<BlockPlacementNode> {
    final World world;
    final Clutch clutch;

    @Override
    public int scorePath(Vector<BlockPlacementNode> path) {
        return this.clutch.computePathCost(this.world, path);
    }

    @Override
    public boolean isValidBlock(BlockData blockData) {
        Block block = this.world.getBlockByPos(blockData.D(), blockData.B(), blockData.G());
        return BlockUtil.f(block);
    }

    public ClutchSolidBlockPathSearchStrategy(Clutch clutch, World world) {
        this.clutch = clutch;
        this.world = world;
    }

    @Override
    public int getMaxDepth() {
        return 4;
    }
}

