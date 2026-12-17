package miuki.su.module.blatant.scaffold;

import miuki.su.module.blatant.Scaffold;
import miuki.su.rotation.PointRotationController;
import miuki.su.utils.MathUtil;
import miuki.su.utils.RotationUtil;
import miuki.su.utils.datas.BlockCoordinate;
import miuki.su.wrapper.impl.EntityPlayerSP;
import miuki.su.wrapper.impl.EnumFacing;
import miuki.su.wrapper.impl.GuiScreen;

public class ScaffoldPointRotationController
extends PointRotationController {
    private final int direction;
    private boolean speedInitialized;
    private final double[] placementPosition;
    private final Scaffold scaffold;


    public ScaffoldPointRotationController(Scaffold scaffold, double targetX, double targetY,
                                           double targetZ, int direction,
                                           double[] placementPosition) {
        super(targetX, targetY, targetZ);
        this.scaffold = scaffold;
        this.direction = direction;
        this.placementPosition = placementPosition;
        this.speedInitialized = false;
    }

    @Override
    public void update(EntityPlayerSP player, GuiScreen currentScreen) {
        if (currentScreen.isNotNull()) {
            return;
        }
        this.updateTargetRotation();
        this.updatePitch();
        EnumFacing facing = this.scaffold.getFacingForDirection(this.direction);
        if (RotationUtil.p(facing, new BlockCoordinate(MathUtil.floor(this.placementPosition[0]), MathUtil.floor(this.placementPosition[1]), MathUtil.floor(this.placementPosition[2])))) {
            if (!this.speedInitialized) {
                this.setSpeed(this.scaffold.getDirectionRotationSpeed(this.direction));
                this.speedInitialized = true;
            }
            this.updateYaw();
        }
    }
}
