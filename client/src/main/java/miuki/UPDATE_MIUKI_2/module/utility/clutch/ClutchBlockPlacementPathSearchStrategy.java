package miuki.su.module.utility.clutch;

import miuki.su.module.utility.Clutch;
import miuki.su.module.utility.clutch.BlockPathSearchStrategy;
import miuki.su.module.utility.clutch.BlockPlacementNode;
import miuki.su.module.utility.clutch.ClutchPlacementPathUtils;
import miuki.su.module.utility.clutch.PlacementTarget;
import miuki.su.utils.BlockUtil;
import miuki.su.utils.datas.BlockData;
import miuki.su.wrapper.impl.Block;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.World;
import java.util.HashSet;
import java.util.Vector;

public class ClutchBlockPlacementPathSearchStrategy
implements BlockPathSearchStrategy<PlacementTarget> {
    final World world;
    final Clutch clutch;
    final EntityPlayerSP player;
    final HashSet<BlockData> allowedBlocks;
    final HashSet<BlockData> excludedBlocks;
    final BlockPlacementNode node;


    @Override
    public int scorePath(Vector<PlacementTarget> path) {
        return path.size();
    }

    public ClutchBlockPlacementPathSearchStrategy(Clutch clutch, HashSet<BlockData> excludedBlocks, BlockPlacementNode node, World world, EntityPlayerSP player, HashSet<BlockData> allowedBlocks) {
        this.clutch = clutch;
        this.excludedBlocks = excludedBlocks;
        this.node = node;
        this.world = world;
        this.player = player;
        this.allowedBlocks = allowedBlocks;
    }

    @Override
    public boolean isValidBlock(BlockData blockData) {
        if (this.allowedBlocks.contains(blockData)) {
            return true;
        }
        Block block = this.world.getBlockByPos(blockData.D(), blockData.B(), blockData.G());
        boolean isPlaceable = BlockUtil.k(block) && !ClutchPlacementPathUtils.isBlacklistedPlacementBlock(block);
        return isPlaceable;
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public boolean canVisit(BlockData blockData) {
        if (this.excludedBlocks.contains(blockData)) return false;
        if (this.node.occupiedBlocks.contains(blockData)) return false;
        if (!ClutchPlacementPathUtils.isPlacementSpaceClear(this.world, this.player, blockData)) return false;
        return true;
    }

    @Override
    public int getMaxDepth() {
        return 2;
    }
}

