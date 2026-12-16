package miuki.module;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.entity.Entity;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import java.nio.FloatBuffer;

/**
 * World to screen projection. The matrices are captured once per frame at the end of the world pass
 * (see Miuki.onRender3D) and used later by the 2D overlay, so labels and lines drawn with Gfx
 * line up with the world exactly, including view bobbing.
 *
 * Coordinates handed to {@link #project} are relative to the camera origin used by the world pass
 * (the render view entity's interpolated feet position), the same space EspModule draws in.
 */
public final class Projection {
    private static final FloatBuffer MODEL = BufferUtils.createFloatBuffer(16);
    private static final FloatBuffer PROJ = BufferUtils.createFloatBuffer(16);
    private static final float[] m = new float[16];
    private static final float[] p = new float[16];

    public static boolean valid;
    public static double camX;
    public static double camY;
    public static double camZ;
    public static float partial;
    /** GUI-scaled screen size, the unit Gfx draws in. */
    public static float width;
    public static float height;

    private Projection() {
    }

    public static void capture(float pt) {
        valid = false;
        Minecraft mc = Minecraft.getMinecraft();
        Entity view = mc.getRenderViewEntity();
        if (view == null) {
            view = mc.thePlayer;
        }
        if (view == null) {
            return;
        }
        camX = view.lastTickPosX + (view.posX - view.lastTickPosX) * pt;
        camY = view.lastTickPosY + (view.posY - view.lastTickPosY) * pt;
        camZ = view.lastTickPosZ + (view.posZ - view.lastTickPosZ) * pt;
        MODEL.clear();
        PROJ.clear();
        GL11.glGetFloat(GL11.GL_MODELVIEW_MATRIX, MODEL);
        GL11.glGetFloat(GL11.GL_PROJECTION_MATRIX, PROJ);
        MODEL.get(m);
        PROJ.get(p);
        ScaledResolution sr = new ScaledResolution(mc);
        width = (float) sr.getScaledWidth_double();
        height = (float) sr.getScaledHeight_double();
        partial = pt;
        valid = true;
    }

    public static void invalidate() {
        valid = false;
    }

    /** Interpolated position of an entity relative to the camera origin, written to out[0..2]. */
    public static void relative(Entity e, float pt, double[] out) {
        out[0] = e.lastTickPosX + (e.posX - e.lastTickPosX) * pt - camX;
        out[1] = e.lastTickPosY + (e.posY - e.lastTickPosY) * pt - camY;
        out[2] = e.lastTickPosZ + (e.posZ - e.lastTickPosZ) * pt - camZ;
    }

    /**
     * Projects a camera relative point. out[2] is 1 when the point is in front of the camera and
     * out[0], out[1] are its position in GUI pixels. When it is behind the camera, out[2] is 0 and
     * out[0], out[1] are instead a screen direction (x right, y down) pointing towards it.
     */
    public static void project(double x, double y, double z, float[] out) {
        double vx = m[0] * x + m[4] * y + m[8] * z + m[12];
        double vy = m[1] * x + m[5] * y + m[9] * z + m[13];
        double vz = m[2] * x + m[6] * y + m[10] * z + m[14];
        double vw = m[3] * x + m[7] * y + m[11] * z + m[15];
        double cx = p[0] * vx + p[4] * vy + p[8] * vz + p[12] * vw;
        double cy = p[1] * vx + p[5] * vy + p[9] * vz + p[13] * vw;
        double cw = p[3] * vx + p[7] * vy + p[11] * vz + p[15] * vw;
        if (cw > 0.01) {
            double nx = cx / cw;
            double ny = cy / cw;
            out[0] = (float) ((nx * 0.5 + 0.5) * width);
            out[1] = (float) ((1.0 - (ny * 0.5 + 0.5)) * height);
            out[2] = 1f;
        } else {
            out[0] = (float) vx;
            out[1] = (float) -vy;
            out[2] = 0f;
        }
    }
}
