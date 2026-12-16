package miuki.module;

import miuki.Miuki;
import miuki.setting.Setting;
import miuki.ui.Gfx;
import miuki.ui.Theme;
import net.minecraft.block.Block;
import net.minecraft.block.BlockAnvil;
import net.minecraft.block.BlockBed;
import net.minecraft.block.BlockButton;
import net.minecraft.block.BlockCake;
import net.minecraft.block.BlockCauldron;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockLever;
import net.minecraft.block.BlockRedstoneDiode;
import net.minecraft.block.BlockTrapDoor;
import net.minecraft.block.BlockWorkbench;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovementInput;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Scaffold: builds blocks under and ahead of the player.
 *
 * <p>Four styles:
 * <ul>
 *   <li><b>Ninja Bridge (Legit)</b> - sneaks at the edge, smooth human-like rotations, every placement is
 *       validated with a real ray cast along the rotation that is actually sent.</li>
 *   <li><b>God Bridge</b> - no sneaking, places just in time, straight lines and 45 degree diagonals.</li>
 *   <li><b>Telly Bridge</b> - sprint-jumps, keeps the real direction while rising and snaps to the block
 *       only in the air.</li>
 *   <li><b>Andromeda (Blatant)</b> - sprint, instant rotations, several blocks per tick, no ray check.</li>
 * </ul>
 *
 * <p>Rotations are silent by default: the camera is never touched, only the rotation sent to the server
 * (and the player model, so it is visible in F5 and to everybody else). "Lock camera" turns the camera
 * itself so the building can be watched in first person.
 *
 * <p>Order inside one game tick: {@link #onTick} -> {@link #onMoveInput} (sneak / jump / sprint) ->
 * the vanilla movement -> {@link #onWalkPre} (rotation, sent with the movement packet) ->
 * {@link #onWalkPost} (the block placement, right after the rotation packet).
 */
public final class ScaffoldModule extends Module {
    private static final int NINJA = 0;
    private static final int GOD = 1;
    private static final int TELLY = 2;
    private static final int ANDROMEDA = 3;

    private static final String[] MODES = {"Ninja Bridge (Legit)", "God Bridge", "Telly Bridge", "Andromeda (Blatant)"};

    /** Blocks that must never be placed (containers, falling, partial, slippery, bouncy, ...). */
    private static final String[] BLACKLIST = {
            "dispenser", "dropper", "hopper", "noteblock", "jukebox", "beacon", "chest", "trapped_chest",
            "ender_chest", "furnace", "lit_furnace", "crafting_table", "enchanting_table", "anvil",
            "brewing_stand", "cauldron", "command_block", "mob_spawner", "tnt", "sand", "gravel", "cactus",
            "web", "ladder", "vine", "slime_block", "ice", "packed_ice", "soul_sand", "snow_layer",
            "stone_slab", "wooden_slab", "stone_slab2", "stone_stairs", "oak_stairs", "torch",
            "redstone_torch", "redstone_wire", "tripwire_hook", "lever", "stone_button", "wooden_button",
            "stone_pressure_plate", "wooden_pressure_plate", "carpet", "flower_pot", "cake", "bed",
            "dragon_egg", "standing_sign", "wall_sign"
    };

    private static final EnumFacing[] HORIZONTAL = {
            EnumFacing.NORTH, EnumFacing.SOUTH, EnumFacing.EAST, EnumFacing.WEST
    };

    // ---------------------------------------------------------------- settings

    public final Setting.Mode mode = add(new Setting.Mode("Mode", 3, MODES));
    public final Setting.Bool lockCamera = add(new Setting.Bool("Lock camera", false));
    public final Setting.Bool tower = add(new Setting.Bool("Tower", false));
    public final Setting.Bool stopSprint = add(new Setting.Bool("Stop Sprinting", true));
    public final Setting.Num delay = add(new Setting.Num("Delay", 0, 0, 500, 10, " ms"));
    public final Setting.Num rotSpeed = add(new Setting.Num("Rotation speed", 70, 20, 180, 5, "°"));
    public final Setting.Num blocksPerTick = add(new Setting.Num("Blocks per tick", 3, 1, 6, 1, ""));
    public final Setting.Bool blockCount = add(new Setting.Bool("Block count", true));
    public final Setting.Bool pitchCheck = add(new Setting.Bool("Pitch check", false));
    public final Setting.Bool blacklist = add(new Setting.Bool("Blacklist", true));

    // ------------------------------------------------------------------- state

    private final Set<Block> blacklisted = new HashSet<Block>();

    /** Server-side rotation of the last tick (what other players see). */
    private float srvYaw;
    private float srvPitch;
    private float prevSrvYaw;
    private float prevSrvPitch;
    /** The camera rotation saved while the packet rotation is swapped in. */
    private float realYaw;
    private float realPitch;
    private boolean swapped;
    /** Lock-camera bookkeeping: the camera rotation from before scaffold took over. */
    private boolean lockActive;
    private float baseYaw;
    private float basePitch;

    /** True while the model should be drawn with the server rotation (silent mode, rotating). */
    private boolean renderSpoof;
    private boolean renderSwapped;
    private float sRenderYawOffset;
    private float sPrevRenderYawOffset;
    private float sYawHead;
    private float sPrevYawHead;
    private float sPitch;
    private float sPrevPitch;

    private int groundY;
    private int offGround;
    private int originalSlot = -1;
    private long lastPlace;

    private float inForward;
    private float inStrafe;
    private boolean inJump;
    private boolean towering;
    private boolean sprintKeyOverridden;
    private boolean running;

    private Pending pending;

    public ScaffoldModule() {
        super("Scaffold", "Builds blocks under and ahead of you", false);
        rotSpeed.showWhen(() -> mode.index == NINJA || mode.index == GOD);
        blocksPerTick.showWhen(() -> mode.index == ANDROMEDA);
        stopSprint.showWhen(() -> mode.index != TELLY);
        rebuildBlacklist();
    }

    // ----------------------------------------------------------------- helpers

    private static final class Pending {
        final BlockPos support;
        final EnumFacing face;
        final Vec3 hit;
        final BlockPos cell;

        Pending(BlockPos support, EnumFacing face, Vec3 hit, BlockPos cell) {
            this.support = support;
            this.face = face;
            this.hit = hit;
            this.cell = cell;
        }
    }

    private static final class Cand {
        BlockPos cell;
        BlockPos support;
        EnumFacing face;
        Vec3 point;
        float yaw;
        float pitch;
        float cost;
    }

    private static final class Heading {
        boolean valid;
        double dx;
        double dz;
        double speed;
        float yaw;
    }

    private void rebuildBlacklist() {
        blacklisted.clear();
        for (String name : BLACKLIST) {
            Block b = Block.getBlockFromName("minecraft:" + name);
            if (b != null) {
                blacklisted.add(b);
            }
        }
    }

    /** Number of blocks in the built-in blacklist. */
    public int blacklistSize() {
        return blacklisted.size();
    }

    private static Minecraft mc() {
        return Minecraft.getMinecraft();
    }

    private boolean world() {
        Minecraft mc = mc();
        return mc.thePlayer != null && mc.theWorld != null && mc.playerController != null;
    }

    private static boolean physicalDown(int code) {
        if (code == 0) {
            return false;
        }
        return code < 0 ? Mouse.isButtonDown(code + 100) : Keyboard.isKeyDown(code);
    }

    private boolean legit() {
        return mode.index == NINJA || mode.index == GOD;
    }

    private boolean isInteractive(Block b) {
        return b instanceof BlockContainer || b instanceof BlockWorkbench || b instanceof BlockAnvil
                || b instanceof BlockDoor || b instanceof BlockTrapDoor || b instanceof BlockFenceGate
                || b instanceof BlockButton || b instanceof BlockLever || b instanceof BlockBed
                || b instanceof BlockCake || b instanceof BlockCauldron || b instanceof BlockRedstoneDiode;
    }

    private boolean usable(ItemStack stack) {
        if (stack == null || stack.stackSize <= 0 || !(stack.getItem() instanceof ItemBlock)) {
            return false;
        }
        Block b = ((ItemBlock) stack.getItem()).getBlock();
        if (b == null || !b.isFullCube() || isInteractive(b)) {
            return false;
        }
        return !(blacklist.value && blacklisted.contains(b));
    }

    private int countBlocks() {
        EntityPlayerSP p = mc().thePlayer;
        int n = 0;
        for (int i = 0; i < 9; i++) {
            ItemStack s = p.inventory.getStackInSlot(i);
            if (usable(s)) {
                n += s.stackSize;
            }
        }
        return n;
    }

    /** Makes sure a usable block is in hand. Returns false when there are none. */
    private boolean holdBlock() {
        EntityPlayerSP p = mc().thePlayer;
        if (usable(p.inventory.getCurrentItem())) {
            return true;
        }
        int best = -1;
        int bestSize = 0;
        for (int i = 0; i < 9; i++) {
            ItemStack s = p.inventory.getStackInSlot(i);
            if (usable(s) && s.stackSize > bestSize) {
                best = i;
                bestSize = s.stackSize;
            }
        }
        if (best < 0) {
            return false;
        }
        if (originalSlot < 0) {
            originalSlot = p.inventory.currentItem;
        }
        p.inventory.currentItem = best;
        return true;
    }

    private boolean canRun() {
        if (!world()) {
            return false;
        }
        EntityPlayerSP p = mc().thePlayer;
        return !(p.capabilities.isFlying || p.isInWater() || p.isInLava() || p.isOnLadder() || p.isRiding()
                || p.isDead || p.isPlayerSleeping());
    }

    private boolean pitchGate() {
        if (!pitchCheck.value) {
            return false;
        }
        EntityPlayerSP p = mc().thePlayer;
        float pitch = lockActive ? basePitch : p.rotationPitch;
        return pitch < 35f;
    }

    // ------------------------------------------------------------------ enable

    @Override
    public void onEnable() {
        pending = null;
        swapped = false;
        renderSpoof = false;
        lockActive = false;
        towering = false;
        offGround = 0;
        lastPlace = 0L;
        originalSlot = -1;
        if (world()) {
            EntityPlayerSP p = mc().thePlayer;
            srvYaw = prevSrvYaw = p.rotationYaw;
            srvPitch = prevSrvPitch = p.rotationPitch;
            groundY = MathHelper.floor_double(p.posY - 1.0);
        }
    }

    @Override
    public void onDisable() {
        pending = null;
        running = false;
        renderSpoof = false;
        restoreSprintKey();
        if (swapped && world()) {
            EntityPlayerSP p = mc().thePlayer;
            p.rotationYaw = realYaw;
            p.rotationPitch = realPitch;
        }
        swapped = false;
        if (lockActive && world()) {
            EntityPlayerSP p = mc().thePlayer;
            p.rotationYaw = baseYaw;
            p.rotationPitch = basePitch;
        }
        lockActive = false;
        if (originalSlot >= 0 && world()) {
            mc().thePlayer.inventory.currentItem = originalSlot;
        }
        originalSlot = -1;
    }

    // -------------------------------------------------------------------- tick

    @Override
    public void onTick() {
        restoreRenderSwap();
        restoreSprintKey();
        running = false;
        if (!world()) {
            return;
        }
        EntityPlayerSP p = mc().thePlayer;
        if (p.onGround) {
            offGround = 0;
            groundY = MathHelper.floor_double(p.posY - 1.0 + 0.001);
        } else {
            offGround++;
        }
        running = canRun();
        if (running) {
            holdBlock();
        }
    }

    // --------------------------------------------------------------- movement

    private Heading heading() {
        EntityPlayerSP p = mc().thePlayer;
        Heading h = new Heading();
        h.speed = Math.sqrt(p.motionX * p.motionX + p.motionZ * p.motionZ);
        double wx = 0;
        double wz = 0;
        if (Math.abs(inForward) + Math.abs(inStrafe) > 0.01f) {
            double yaw = Math.toRadians(p.rotationYaw);
            double sin = Math.sin(yaw);
            double cos = Math.cos(yaw);
            wx = inStrafe * cos - inForward * sin;
            wz = inForward * cos + inStrafe * sin;
        } else if (h.speed > 0.05) {
            wx = p.motionX;
            wz = p.motionZ;
        }
        double len = Math.sqrt(wx * wx + wz * wz);
        if (len > 1.0E-4) {
            h.valid = true;
            h.dx = wx / len;
            h.dz = wz / len;
            h.yaw = (float) (Math.toDegrees(Math.atan2(h.dz, h.dx)) - 90.0);
        }
        return h;
    }

    /** Would the player lose all ground if he moved (dx, dz)? Same test vanilla uses for the sneak edge. */
    private boolean wouldFall(double dx, double dz) {
        EntityPlayerSP p = mc().thePlayer;
        AxisAlignedBB box = p.getEntityBoundingBox().offset(dx, -1.0, dz);
        return mc().theWorld.getCollidingBoundingBoxes(p, box).isEmpty();
    }

    /** True while scaffold is building with "Stop Sprinting", so the Sprint module has to stay out. */
    public boolean blocksSprint() {
        return isEnabled() && running && mode.index != TELLY && stopSprint.value;
    }

    /** Called right after the game read the keys into the movement input. */
    public void onMoveInput(MovementInput in) {
        running = false;
        if (!canRun()) {
            return;
        }
        running = true;
        Minecraft mc = mc();
        EntityPlayerSP p = mc.thePlayer;
        inForward = in.moveForward;
        inStrafe = in.moveStrafe;
        inJump = in.jump;
        Heading h = heading();
        int m = mode.index;

        // tower: standing still / moving while the jump key is held
        towering = tower.value && in.jump && !in.sneak;

        // sprint control
        boolean stop = stopSprint.value && m != TELLY;
        if (stop) {
            KeyBinding sprint = mc.gameSettings.keyBindSprint;
            if (sprint.isKeyDown()) {
                Miuki.internalKeys = true;
                try {
                    KeyBinding.setKeyBindState(sprint.getKeyCode(), false);
                } finally {
                    Miuki.internalKeys = false;
                }
                sprintKeyOverridden = true;
            }
            p.setSprinting(false);
        } else if ((m == TELLY || m == ANDROMEDA) && h.valid && in.moveForward >= 0.8f && !in.sneak
                && !p.isCollidedHorizontally && !p.isUsingItem()
                && (p.getFoodStats().getFoodLevel() > 6 || p.capabilities.allowFlying)) {
            p.setSprinting(true);
        }

        if (m == TELLY && p.onGround && h.valid && !in.sneak && !towering) {
            in.jump = true;
        }

        // edge protection for the sneaking styles
        if ((m == NINJA || m == GOD) && p.onGround && h.valid && !in.sneak && !towering) {
            double lead;
            if (m == NINJA) {
                lead = 0.30 + h.speed * 1.5;
            } else {
                lead = 0.16 + h.speed;
            }
            if (wouldFall(h.dx * lead, h.dz * lead)) {
                in.sneak = true;
                in.moveForward *= 0.3f;
                in.moveStrafe *= 0.3f;
            }
        }
    }

    private void restoreSprintKey() {
        if (!sprintKeyOverridden) {
            return;
        }
        sprintKeyOverridden = false;
        if (!world()) {
            return;
        }
        KeyBinding sprint = mc().gameSettings.keyBindSprint;
        int code = sprint.getKeyCode();
        if (physicalDown(code)) {
            Miuki.internalKeys = true;
            try {
                KeyBinding.setKeyBindState(code, true);
            } finally {
                Miuki.internalKeys = false;
            }
        }
    }

    // ---------------------------------------------------------------- planning

    private int levelY() {
        EntityPlayerSP p = mc().thePlayer;
        int under = MathHelper.floor_double(p.posY - 1.0);
        return towering ? under : Math.min(groundY, under);
    }

    private int horizon() {
        switch (mode.index) {
            case NINJA:
                return 1;
            case GOD:
                return 2;
            case TELLY:
                return 3;
            default:
                return Math.min(6, (int) blocksPerTick.value + 2);
        }
    }

    private double leadTicks() {
        switch (mode.index) {
            case NINJA:
                return 0.0;
            case GOD:
                return 1.0;
            default:
                return 2.0;
        }
    }

    private double reach() {
        return mode.index == ANDROMEDA ? 4.8 : 4.4;
    }

    private List<BlockPos> plannedCells(Heading h, int y) {
        EntityPlayerSP p = mc().thePlayer;
        LinkedHashSet<BlockPos> set = new LinkedHashSet<BlockPos>();
        set.add(new BlockPos(MathHelper.floor_double(p.posX), y, MathHelper.floor_double(p.posZ)));
        if (!towering && h.valid) {
            double maxD = leadTicks() * h.speed + horizon() + 0.1;
            for (double d = 0.4; d <= maxD + 0.4; d += 0.4) {
                set.add(new BlockPos(MathHelper.floor_double(p.posX + h.dx * d), y,
                        MathHelper.floor_double(p.posZ + h.dz * d)));
            }
        }
        return new ArrayList<BlockPos>(set);
    }

    private IBlockState state(BlockPos pos) {
        return mc().theWorld.getBlockState(pos);
    }

    private boolean replaceable(BlockPos pos) {
        return state(pos).getBlock().getMaterial().isReplaceable();
    }

    private boolean clickable(BlockPos pos) {
        IBlockState s = state(pos);
        Block b = s.getBlock();
        return !b.getMaterial().isReplaceable() && b.canCollideCheck(s, false) && !isInteractive(b);
    }

    private boolean insidePlayer(BlockPos cell) {
        EntityPlayerSP p = mc().thePlayer;
        AxisAlignedBB c = new AxisAlignedBB(cell.getX(), cell.getY(), cell.getZ(),
                cell.getX() + 1, cell.getY() + 1, cell.getZ() + 1).contract(0.002, 0.002, 0.002);
        return p.getEntityBoundingBox().intersectsWith(c);
    }

    private static Vec3 faceBase(BlockPos sup, EnumFacing face) {
        return new Vec3(sup.getX() + 0.5 + face.getFrontOffsetX() * 0.5,
                sup.getY() + 0.5 + face.getFrontOffsetY() * 0.5,
                sup.getZ() + 0.5 + face.getFrontOffsetZ() * 0.5);
    }

    private static Vec3 facePoint(BlockPos sup, EnumFacing face, double u, double v) {
        Vec3 c = faceBase(sup, face);
        double x = c.xCoord;
        double y = c.yCoord;
        double z = c.zCoord;
        if (face.getFrontOffsetX() != 0) {
            y += u;
            z += v;
        } else if (face.getFrontOffsetY() != 0) {
            x += u;
            z += v;
        } else {
            x += u;
            y += v;
        }
        return new Vec3(x, y, z);
    }

    private static float yawTo(Vec3 eye, Vec3 to) {
        return (float) (Math.toDegrees(Math.atan2(to.zCoord - eye.zCoord, to.xCoord - eye.xCoord)) - 90.0);
    }

    private static float pitchTo(Vec3 eye, Vec3 to) {
        double dx = to.xCoord - eye.xCoord;
        double dy = to.yCoord - eye.yCoord;
        double dz = to.zCoord - eye.zCoord;
        return (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
    }

    private List<Cand> candidates(BlockPos cell, Vec3 eye, double reach, boolean needVisible, boolean grid) {
        List<Cand> out = new ArrayList<Cand>();
        double[] offsets = grid ? new double[]{0.0, -0.25, 0.25} : new double[]{0.0};
        for (EnumFacing f : EnumFacing.values()) {
            BlockPos sup = cell.offset(f);
            if (!clickable(sup)) {
                continue;
            }
            EnumFacing face = f.getOpposite();
            Vec3 c = faceBase(sup, face);
            if (needVisible) {
                double side = (eye.xCoord - c.xCoord) * face.getFrontOffsetX()
                        + (eye.yCoord - c.yCoord) * face.getFrontOffsetY()
                        + (eye.zCoord - c.zCoord) * face.getFrontOffsetZ();
                if (side <= 0.001) {
                    continue;
                }
            }
            for (double u : offsets) {
                for (double v : offsets) {
                    Vec3 pt = facePoint(sup, face, u, v);
                    if (eye.distanceTo(pt) > reach) {
                        continue;
                    }
                    Cand cd = new Cand();
                    cd.cell = cell;
                    cd.support = sup;
                    cd.face = face;
                    cd.point = pt;
                    cd.yaw = yawTo(eye, pt);
                    cd.pitch = pitchTo(eye, pt);
                    out.add(cd);
                }
            }
        }
        return out;
    }

    /**
     * Candidates for a cell. When the cell itself has no clickable neighbour (diagonal step, or a gap), a
     * neighbouring cell that does is used as a stepping stone.
     */
    private List<Cand> candidatesFor(BlockPos cell, Vec3 eye, double reach, boolean needVisible, boolean grid) {
        List<Cand> direct = candidates(cell, eye, reach, needVisible, grid);
        if (!direct.isEmpty()) {
            return direct;
        }
        EntityPlayerSP p = mc().thePlayer;
        List<BlockPos> stones = new ArrayList<BlockPos>();
        for (EnumFacing f : HORIZONTAL) {
            stones.add(cell.offset(f));
        }
        stones.add(cell.down());
        Collections.sort(stones, new Comparator<BlockPos>() {
            public int compare(BlockPos a, BlockPos b) {
                double da = sq(a.getX() + 0.5 - p.posX) + sq(a.getZ() + 0.5 - p.posZ) + sq(a.getY() - p.posY + 1);
                double db = sq(b.getX() + 0.5 - p.posX) + sq(b.getZ() + 0.5 - p.posZ) + sq(b.getY() - p.posY + 1);
                return Double.compare(da, db);
            }
        });
        for (BlockPos stone : stones) {
            if (!replaceable(stone) || insidePlayer(stone)) {
                continue;
            }
            List<Cand> list = candidates(stone, eye, reach, needVisible, grid);
            if (!list.isEmpty()) {
                return list;
            }
        }
        return direct;
    }

    private static double sq(double v) {
        return v * v;
    }

    // --------------------------------------------------------------- rotations

    private static Vec3 lookVec(float yaw, float pitch) {
        float f = MathHelper.cos(-yaw * 0.017453292F - (float) Math.PI);
        float f1 = MathHelper.sin(-yaw * 0.017453292F - (float) Math.PI);
        float f2 = -MathHelper.cos(-pitch * 0.017453292F);
        float f3 = MathHelper.sin(-pitch * 0.017453292F);
        return new Vec3(f1 * f2, f3, f * f2);
    }

    /** Moves (cy, cp) towards (ty, tp) by at most speed degrees; speed <= 0 snaps. Returns {yaw, pitch}. */
    private float[] approach(float cy, float cp, float ty, float tp, float speed) {
        float dy = MathHelper.wrapAngleTo180_float(ty - cy);
        float dp = tp - cp;
        double dist = Math.sqrt(dy * dy + dp * dp);
        float ny;
        float np;
        if (speed <= 0f || dist <= speed) {
            // close enough (or snapping): land exactly on the target
            return new float[]{cy + dy, MathHelper.clamp_float(tp, -90f, 90f)};
        }
        float k = (float) (speed / dist);
        ny = cy + dy * k;
        np = cp + dp * k;
        // partial steps stay on the grid a real mouse produces
        float f = (float) (mc().gameSettings.mouseSensitivity * 0.6 + 0.2);
        float gcd = f * f * f * 8.0F * 0.15F;
        ny = cy + Math.round((ny - cy) / gcd) * gcd;
        np = cp + Math.round((np - cp) / gcd) * gcd;
        np = MathHelper.clamp_float(np, -90f, 90f);
        return new float[]{ny, np};
    }

    private Vec3 rayHit(Vec3 eye, float yaw, float pitch, double reach, BlockPos cell) {
        Vec3 look = lookVec(yaw, pitch);
        Vec3 end = eye.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);
        MovingObjectPosition mop = mc().theWorld.rayTraceBlocks(eye, end, false, false, false);
        if (mop == null || mop.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) {
            return null;
        }
        BlockPos hit = mop.getBlockPos();
        if (!hit.offset(mop.sideHit).equals(cell) || !clickable(hit)) {
            return null;
        }
        return mop.hitVec;
    }

    // -------------------------------------------------------------- walk hooks

    /** Start of EntityPlayerSP.onUpdateWalkingPlayer: decide the rotation, swap it in for the packets. */
    public void onWalkPre() {
        pending = null;
        swapped = false;
        if (!running || !canRun()) {
            renderSpoof = false;
            return;
        }
        Minecraft mc = mc();
        EntityPlayerSP p = mc.thePlayer;
        if (mode.index != TELLY && stopSprint.value) {
            p.setSprinting(false);
        }

        boolean haveBlock = holdBlock();
        float curYaw = p.rotationYaw;
        float curPitch = p.rotationPitch;
        float idleYaw = lockActive ? baseYaw : curYaw;
        float idlePitch = lockActive ? basePitch : curPitch;
        boolean lock = lockCamera.value;

        // keep the stored server rotation next to the real one (no 360 degree drift)
        if (!lock || !lockActive) {
            srvYaw = curYaw + MathHelper.wrapAngleTo180_float(srvYaw - curYaw);
        }
        if (lock && !lockActive) {
            srvYaw = curYaw;
            srvPitch = curPitch;
        }

        prevSrvYaw = srvYaw;
        prevSrvPitch = srvPitch;

        Heading h = heading();
        Vec3 eye = p.getPositionEyes(1.0F);
        boolean blatant = mode.index == ANDROMEDA;
        double reach = reach();

        List<Cand> cands = null;
        BlockPos cell = null;
        boolean wantAim = false;
        boolean released = false;

        if (haveBlock && !pitchGate()) {
            boolean grid = legit() || mode.index == TELLY;
            for (BlockPos c : plannedCells(h, levelY())) {
                if (!replaceable(c) || insidePlayer(c)) {
                    continue;
                }
                List<Cand> list = candidatesFor(c, eye, reach, !blatant, grid);
                if (!list.isEmpty()) {
                    cands = list;
                    cell = list.get(0).cell;
                    break;
                }
            }
            if (cands != null) {
                wantAim = true;
                if (mode.index == TELLY) {
                    boolean falling = p.posY < groundY + 1.0 - 0.01;
                    wantAim = offGround >= 2 || falling;
                }
            }
        }

        float tYaw = idleYaw;
        float tPitch = idlePitch;
        float speed = legit() ? (float) rotSpeed.value : 0f;

        if (wantAim) {
            final float fy = srvYaw;
            final float fp = srvPitch;
            for (Cand cd : cands) {
                cd.cost = (float) Math.sqrt(sq(MathHelper.wrapAngleTo180_float(cd.yaw - fy)) + sq(cd.pitch - fp));
            }
            Collections.sort(cands, new Comparator<Cand>() {
                public int compare(Cand a, Cand b) {
                    return Float.compare(a.cost, b.cost);
                }
            });
            Cand first = cands.get(0);
            tYaw = first.yaw;
            tPitch = first.pitch;
            boolean placed = false;
            if (blatant) {
                // no ray check: aim at the face and click it
                float[] r = approach(srvYaw, srvPitch, first.yaw, first.pitch, 0f);
                srvYaw = r[0];
                srvPitch = r[1];
                pending = new Pending(first.support, first.face, first.point, first.cell);
                placed = true;
            } else {
                int tries = 0;
                for (Cand cd : cands) {
                    if (tries++ > 14) {
                        break;
                    }
                    float[] r = approach(srvYaw, srvPitch, cd.yaw, cd.pitch, speed);
                    Vec3 hit = rayHit(eye, r[0], r[1], reach, cd.cell);
                    if (hit != null) {
                        srvYaw = r[0];
                        srvPitch = r[1];
                        Vec3 use = hit;
                        pending = new Pending(cd.support, cd.face, use, cd.cell);
                        placed = true;
                        break;
                    }
                }
            }
            if (!placed) {
                float[] r = approach(srvYaw, srvPitch, tYaw, tPitch, speed);
                srvYaw = r[0];
                srvPitch = r[1];
            }
            if (lock && !lockActive) {
                lockActive = true;
                baseYaw = curYaw;
                basePitch = curPitch;
            }
        } else {
            // nothing to do: head back to the camera rotation
            if (legit()) {
                float[] r = approach(srvYaw, srvPitch, tYaw, tPitch, speed);
                srvYaw = r[0];
                srvPitch = r[1];
            } else {
                srvYaw = curYaw + MathHelper.wrapAngleTo180_float(tYaw - curYaw);
                srvPitch = tPitch;
            }
            if (lockActive && Math.abs(MathHelper.wrapAngleTo180_float(srvYaw - baseYaw)) < 0.5f
                    && Math.abs(srvPitch - basePitch) < 0.5f) {
                srvYaw = baseYaw;
                srvPitch = basePitch;
                lockActive = false;
                released = true;
            }
        }

        if (lock) {
            if (lockActive || released) {
                p.rotationYaw = srvYaw;
                p.rotationPitch = srvPitch;
            }
            renderSpoof = false;
        } else {
            boolean differs = Math.abs(MathHelper.wrapAngleTo180_float(srvYaw - curYaw)) > 0.01f
                    || Math.abs(srvPitch - curPitch) > 0.01f;
            renderSpoof = differs || Math.abs(MathHelper.wrapAngleTo180_float(prevSrvYaw - curYaw)) > 0.01f
                    || Math.abs(prevSrvPitch - curPitch) > 0.01f;
            if (differs) {
                realYaw = curYaw;
                realPitch = curPitch;
                p.rotationYaw = srvYaw;
                p.rotationPitch = srvPitch;
                swapped = true;
            }
        }
    }

    /** End of EntityPlayerSP.onUpdateWalkingPlayer: the rotation packet is out, place now. */
    public void onWalkPost() {
        try {
            if (running && world() && pending != null && canRun()) {
                placeAll();
            }
        } finally {
            if (swapped && world()) {
                EntityPlayerSP p = mc().thePlayer;
                p.rotationYaw = realYaw;
                p.rotationPitch = realPitch;
            }
            swapped = false;
            pending = null;
            restoreSprintKey();
        }
    }

    private void placeAll() {
        long now = System.currentTimeMillis();
        if (now - lastPlace < (long) delay.value) {
            return;
        }
        boolean blatant = mode.index == ANDROMEDA;
        int budget = blatant ? (int) blocksPerTick.value : 1;
        Pending next = pending;
        int placedCount = 0;
        while (next != null && budget > 0) {
            if (!place(next)) {
                break;
            }
            placedCount++;
            budget--;
            lastPlace = now;
            if (blatant && budget > 0) {
                next = planExtra();
            } else {
                next = null;
            }
        }
        if (placedCount > 0 && towering && blatant) {
            snapTower();
        }
    }

    private boolean place(Pending pl) {
        Minecraft mc = mc();
        EntityPlayerSP p = mc.thePlayer;
        ItemStack stack = p.inventory.getCurrentItem();
        if (!usable(stack)) {
            return false;
        }
        if (!replaceable(pl.cell) || insidePlayer(pl.cell)) {
            return false;
        }
        boolean ok = mc.playerController.onPlayerRightClick(p, mc.theWorld, stack, pl.support, pl.face, pl.hit);
        if (ok) {
            p.swingItem();
            if (stack.stackSize <= 0) {
                p.inventory.mainInventory[p.inventory.currentItem] = null;
            }
        }
        return ok;
    }

    /** Next cell to fill within the same tick (Andromeda). The client world already shows the last block. */
    private Pending planExtra() {
        EntityPlayerSP p = mc().thePlayer;
        if (!usable(p.inventory.getCurrentItem())) {
            if (!holdBlock()) {
                return null;
            }
        }
        Vec3 eye = p.getPositionEyes(1.0F);
        Heading h = heading();
        for (BlockPos c : plannedCells(h, levelY())) {
            if (!replaceable(c) || insidePlayer(c)) {
                continue;
            }
            List<Cand> list = candidatesFor(c, eye, reach(), false, false);
            if (list.isEmpty()) {
                continue;
            }
            Cand best = list.get(0);
            double bd = eye.distanceTo(best.point);
            for (Cand cd : list) {
                double d = eye.distanceTo(cd.point);
                if (d < bd) {
                    best = cd;
                    bd = d;
                }
            }
            return new Pending(best.support, best.face, best.point, best.cell);
        }
        return null;
    }

    /** Blatant tower: lift onto the block that was just placed and jump again at once. */
    private void snapTower() {
        EntityPlayerSP p = mc().thePlayer;
        int under = MathHelper.floor_double(p.posY - 1.0);
        BlockPos below = new BlockPos(MathHelper.floor_double(p.posX), under, MathHelper.floor_double(p.posZ));
        if (!replaceable(below) && p.posY >= under + 1.0 - 0.001 && p.motionY <= 0.2) {
            p.setPosition(p.posX, under + 1.0, p.posZ);
            p.motionY = 0.42;
        }
    }

    // ------------------------------------------------------------------ render

    /** Called before the local player model is drawn: show the server rotation in F5. */
    public void onRenderEntityPre(Object entity) {
        restoreRenderSwap();
        if (!isEnabled() || !renderSpoof || !world() || entity != mc().thePlayer) {
            return;
        }
        EntityLivingBase e = mc().thePlayer;
        sRenderYawOffset = e.renderYawOffset;
        sPrevRenderYawOffset = e.prevRenderYawOffset;
        sYawHead = e.rotationYawHead;
        sPrevYawHead = e.prevRotationYawHead;
        sPitch = e.rotationPitch;
        sPrevPitch = e.prevRotationPitch;
        renderSwapped = true;
        e.prevRenderYawOffset = prevSrvYaw;
        e.renderYawOffset = srvYaw;
        e.prevRotationYawHead = prevSrvYaw;
        e.rotationYawHead = srvYaw;
        e.prevRotationPitch = prevSrvPitch;
        e.rotationPitch = srvPitch;
    }

    public void onRenderEntityPost() {
        restoreRenderSwap();
    }

    private void restoreRenderSwap() {
        if (!renderSwapped) {
            return;
        }
        renderSwapped = false;
        if (!world()) {
            return;
        }
        EntityLivingBase e = mc().thePlayer;
        e.renderYawOffset = sRenderYawOffset;
        e.prevRenderYawOffset = sPrevRenderYawOffset;
        e.rotationYawHead = sYawHead;
        e.prevRotationYawHead = sPrevYawHead;
        e.rotationPitch = sPitch;
        e.prevRotationPitch = sPrevPitch;
    }

    @Override
    public void onRender2D() {
        Minecraft mc = mc();
        if (!blockCount.value || !world() || mc.currentScreen != null) {
            return;
        }
        int n = countBlocks();
        String text = n + (n == 1 ? " block" : " blocks");
        ScaledResolution sr = new ScaledResolution(mc);
        float size = 10f;
        float w = Gfx.width(text, size, 1) + 18f;
        float x = sr.getScaledWidth() / 2f - w / 2f;
        float y = sr.getScaledHeight() / 2f + 20f;
        Gfx.fade = 1f;
        Gfx.begin2D();
        Gfx.roundRect(x, y, w, 17f, 5f, Theme.argb(Theme.panel(), 0.85f));
        Gfx.roundRect(x, y + 3f, 2f, 11f, 1f, Theme.argb(n < 16 ? 0xFF5555 : Theme.accent(), 1f));
        Gfx.text(text, x + 10f, y + 3.5f, size, Theme.argb(n < 16 ? 0xFF7777 : Theme.TEXT, 1f), 1);
        Gfx.end2D();
    }
}
