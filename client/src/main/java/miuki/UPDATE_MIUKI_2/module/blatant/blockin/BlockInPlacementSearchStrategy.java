package miuki.su.module.blatant.blockin;

import miuki.su.module.blatant.BlockIn;
import miuki.su.module.utility.clutch.BlockPathSearchStrategy;
import miuki.su.module.utility.clutch.ClutchPlacementPathUtils;
import miuki.su.module.utility.clutch.PlacementTarget;
import miuki.su.utils.BlockUtil;
import miuki.su.utils.Vec3d;
import miuki.su.utils.datas.BlockData;
import miuki.su.wrapper.impl.Block;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.World;
import java.util.ArrayList;
import java.util.Vector;

public class BlockInPlacementSearchStrategy implements BlockPathSearchStrategy<PlacementTarget> {
    private final int extraDepth;
    private final World world;
    private final EntityPlayerSP player;
    private final ArrayList<Vec3d> candidatePositions;
    private final BlockIn blockIn;
    private final int verticalDepth;
    private final int baseDepth;

    public BlockInPlacementSearchStrategy(BlockIn blockIn, int baseDepth, int verticalDepth, int extraDepth,
                                          World world, EntityPlayerSP player,
                                          ArrayList<Vec3d> candidatePositions) {
        this.blockIn = blockIn;
        this.baseDepth = baseDepth;
        this.verticalDepth = verticalDepth;
        this.extraDepth = extraDepth;
        this.world = world;
        this.player = player;
        this.candidatePositions = candidatePositions;
    }

    @Override
    public boolean isValidBlock(BlockData blockData) {
        Block block = this.world.getBlockByPos(blockData.D(), blockData.B(), blockData.G());
        return BlockUtil.u(block);
    }

    @Override
    public int scorePath(Vector<PlacementTarget> path, int depth) {
        return this.blockIn.scorePlacementPath(this.candidatePositions, this.world, path);
    }

    @Override
    public int getMaxDepth() {
        return this.baseDepth + this.verticalDepth + this.extraDepth;
    }

    @Override
    public boolean canVisit(BlockData blockData) {
        return ClutchPlacementPathUtils.isPlacementSpaceClear(this.world, this.player, blockData)
                && !this.blockIn.getPlacedBlocks().Y(blockData);
    }
}
