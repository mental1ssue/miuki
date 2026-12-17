package miuki.module;

import miuki.Miuki;
import miuki.setting.Setting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;

/**
 * Aura with silent rotations: the camera is never touched, but the server (and therefore everybody
 * else, and your own F5 view) sees the player facing the target. Meant for singleplayer and servers
 * that allow it; it makes no attempt to hide from anticheats.
 */
public final class SilentAuraModule extends TargetModule {
    public final Setting.Num cps = add(new Setting.Num("CPS", 10, 1, 20, 1, ""));

    private EntityLivingBase target;
    private float budget;
    private boolean swapped;
    private boolean spoof;
    private float realYaw;
    private float realPitch;
    private float yaw;
    private float pitch;
    private float prevYaw;
    private float prevPitch;

    private boolean renderSwapped;
    private final float[] saved = new float[6];

    public SilentAuraModule() {
        super("SilentAura", "Attacks nearby targets without moving your camera", false, 3.0, 2.0, 4.5, 0.1);
    }

    private boolean canRun() {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP p = mc.thePlayer;
        return p != null && mc.theWorld != null && mc.currentScreen == null && !p.isDead
                && !p.isSpectator() && !p.isUsingItem() && !p.isPlayerSleeping()
                && !(Miuki.scaffold != null && Miuki.scaffold.isEnabled());
    }

    /** Distance from the eyes to the closest point of the hitbox. */
    private static double distance(Vec3 eye, Entity e) {
        AxisAlignedBB b = e.getEntityBoundingBox();
        Vec3 c = new Vec3(MathHelper.clamp_double(eye.xCoord, b.minX, b.maxX),
                MathHelper.clamp_double(eye.yCoord, b.minY, b.maxY),
                MathHelper.clamp_double(eye.zCoord, b.minZ, b.maxZ));
        return eye.distanceTo(c);
    }

    private EntityLivingBase findTarget() {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP p = mc.thePlayer;
        Vec3 eye = p.getPositionEyes(1.0F);
        EntityLivingBase best = null;
        double bestDistance = range.value;
        for (Entity e : mc.theWorld.loadedEntityList) {
            if (e == p || !accepts(e) || !p.canEntityBeSeen(e)
                    || e instanceof EntityPlayer && ((EntityPlayer) e).isSpectator()) {
                continue;
            }
            double d = distance(eye, e);
            if (d <= bestDistance) {
                best = (EntityLivingBase) e;
                bestDistance = d;
            }
        }
        return best;
    }

    public void onWalkPre() {
        swapped = false;
        target = canRun() ? findTarget() : null;
        if (target == null) {
            spoof = false;
            return;
        }
        EntityPlayerSP p = Minecraft.getMinecraft().thePlayer;
        realYaw = p.rotationYaw;
        realPitch = p.rotationPitch;

        double dx = target.posX - p.posX;
        double dz = target.posZ - p.posZ;
        double dy = target.posY + target.getEyeHeight() * 0.8 - (p.posY + p.getEyeHeight());
        float wantedYaw = (float) (Math.toDegrees(Math.atan2(dz, dx)) - 90.0);
        float last = spoof ? yaw : realYaw;
        prevYaw = last;
        prevPitch = spoof ? pitch : realPitch;
        yaw = last + MathHelper.wrapAngleTo180_float(wantedYaw - last);
        pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));

        p.rotationYaw = yaw;
        p.rotationPitch = pitch;
        swapped = true;
        spoof = true;
    }

    /** The rotation packet is out: attack, then give the camera back. */
    public void onWalkPost() {
        if (!swapped) {
            return;
        }
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayerSP p = mc.thePlayer;
        try {
            budget = Math.min(1.0F, budget + cps.get() / 20.0F);
            if (budget >= 1.0F && target != null) {
                budget -= 1.0F;
                p.swingItem();
                mc.playerController.attackEntity(p, target);
            }
        } finally {
            p.rotationYaw = realYaw;
            p.rotationPitch = realPitch;
            swapped = false;
        }
    }

    /** Draw the local model with the server rotation, so it faces the target in F5. */
    public void onRenderEntityPre(Object entity) {
        onRenderEntityPost();
        EntityPlayerSP p = Minecraft.getMinecraft().thePlayer;
        if (!isEnabled() || !spoof || entity != p) {
            return;
        }
        saved[0] = p.renderYawOffset;
        saved[1] = p.prevRenderYawOffset;
        saved[2] = p.rotationYawHead;
        saved[3] = p.prevRotationYawHead;
        saved[4] = p.rotationPitch;
        saved[5] = p.prevRotationPitch;
        p.prevRenderYawOffset = p.prevRotationYawHead = prevYaw;
        p.renderYawOffset = p.rotationYawHead = yaw;
        p.prevRotationPitch = prevPitch;
        p.rotationPitch = pitch;
        renderSwapped = true;
    }

    public void onRenderEntityPost() {
        EntityPlayerSP p = Minecraft.getMinecraft().thePlayer;
        if (!renderSwapped || p == null) {
            renderSwapped = false;
            return;
        }
        renderSwapped = false;
        p.renderYawOffset = saved[0];
        p.prevRenderYawOffset = saved[1];
        p.rotationYawHead = saved[2];
        p.prevRotationYawHead = saved[3];
        p.rotationPitch = saved[4];
        p.prevRotationPitch = saved[5];
    }

    @Override
    public void onDisable() {
        onRenderEntityPost();
        target = null;
        spoof = false;
        budget = 0.0F;
    }
}
