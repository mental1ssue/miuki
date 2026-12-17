package miuki.su.module.render;

import miuki.su.event.EventHandler;
import miuki.su.event.impl.EventPacketReceive;
import miuki.su.event.impl.EventPreTick;
import miuki.su.event.impl.EventRender3D;
import miuki.su.mapping.MappedClasses;
import miuki.su.module.Category;
import miuki.su.module.Mod;
import miuki.su.utils.render.OpenGlBackendHolder;
import miuki.su.utils.render.RenderUtil;
import miuki.su.wrapper.impl.AxisAlignedBB;
import miuki.su.wrapper.impl.BlockPos;
import miuki.su.wrapper.impl.Entity;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.Packet;
import miuki.su.wrapper.impl.RenderManager;
import miuki.su.wrapper.impl.SPacketBlockChange;
import miuki.su.wrapper.impl.Vec3i;
import java.awt.Color;
import java.util.concurrent.ConcurrentHashMap;
import org.lwjgl.opengl.GL11;

public class PropHunt
extends Mod {
    private final ConcurrentHashMap<Object, Integer> trackedBlockAges = new ConcurrentHashMap();

    public PropHunt() {
        super("PropHunt", 0, 15962879, Category.WORLD, "Renders where all the hidden props are.");
    }


    @EventHandler
    public void onPacketReceive(EventPacketReceive event) {
        Packet packet = event.getPacket();
        if (!packet.isInstance(MappedClasses.DD)) {
            return;
        }
        SPacketBlockChange blockChange = new SPacketBlockChange(packet.getObject());
        BlockPos position = blockChange.getBlockPosition();
        boolean withinWorldBounds = position.getX() >= -30000000 && position.getZ() >= -30000000 && position.getX() < 30000000 && position.getZ() < 30000000 && position.getY() >= 0 && position.getY() < 256;
        if (withinWorldBounds && !this.trackedBlockAges.containsKey(position.getObject()) && this.trackedBlockAges.size() < 1024) {
            this.trackedBlockAges.put(position.getObject(), 0);
        }
    }

    @EventHandler
    public void onRender3D(EventRender3D event) {
        Minecraft.m$src$Lgg_vape_wrapper_impl_EntityRenderer_$13begmf().B(1.0);
        RenderUtil.d();
        boolean blendEnabled = OpenGlBackendHolder.backend.isCapabilityEnabled(3042);
        if (!blendEnabled) {
            OpenGlBackendHolder.backend.enableCapability(3042);
        }
        GL11.glBlendFunc((int)770, (int)771);
        OpenGlBackendHolder.backend.setLineWidth(1.5f);
        OpenGlBackendHolder.backend.disableCapability(3553);
        OpenGlBackendHolder.backend.enableCapability(2848);
        OpenGlBackendHolder.backend.disableCapability(2929);
        OpenGlBackendHolder.backend.setDepthMask(false);
        double cameraX = RenderManager.getInterpolatedRenderPosX();
        double cameraY = RenderManager.getInterpolatedRenderPosY();
        double cameraZ = RenderManager.getInterpolatedRenderPosZ();
        for (Object entityHandle : Minecraft.theWorld().z()) {
            Entity entity = new Entity(entityHandle);
            if (!entity.isInstance(MappedClasses.F2)) continue;
            double previousX = entity.M();
            double previousY = entity.W();
            double previousZ = entity.m$src$D$fwnne5();
            double renderX = previousX + (entity.z() - previousX) * (double)event.getTicks();
            double renderY = previousY + (entity.N() - previousY) * (double)event.getTicks();
            double renderZ = previousZ + (entity.h() - previousZ) * (double)event.getTicks();
            float expansion = entity.b();
            AxisAlignedBB baseBounds = entity.R$src$Lgg_vape_wrapper_impl_AxisAlignedBB_$r19dfl();
            AxisAlignedBB expandedBounds = baseBounds.expand(expansion, expansion, expansion);
            Color fillColor = new Color(0x23FFFFFF, true);
            RenderUtil.u(renderX - (expandedBounds.getMinX() - expandedBounds.getMaxX()) / 2.0, renderY + (expandedBounds.getMinY() - entity.N()), renderZ - (expandedBounds.getMinZ() - expandedBounds.getMaxZ()) / 2.0, expandedBounds.getMinZ() - expandedBounds.getMaxZ(), expandedBounds.getMaxY() - expandedBounds.getMinY(), expandedBounds.getMinX() - expandedBounds.getMaxX(), 0.1, Color.WHITE, fillColor, cameraX, cameraY, cameraZ);
        }
        for (Object positionHandle : this.trackedBlockAges.keySet()) {
            Vec3i position = new BlockPos(positionHandle);
            double x = position.getX();
            double y = position.getY();
            double z = position.getZ();
            Color fillColor = new Color(603914752, true);
            RenderUtil.u(x, y, z, 1.0, 1.0, 1.0, 0.1, Color.RED, fillColor, cameraX, cameraY, cameraZ);
        }
        OpenGlBackendHolder.backend.setDepthMask(true);
        OpenGlBackendHolder.backend.enableCapability(2929);
        OpenGlBackendHolder.backend.enableCapability(3553);
        OpenGlBackendHolder.backend.disableCapability(2848);
        if (!blendEnabled) {
            OpenGlBackendHolder.backend.disableCapability(3042);
        }
        RenderUtil.Y();
        Minecraft.m$src$Lgg_vape_wrapper_impl_EntityRenderer_$13begmf().O(1.0);
    }

    @EventHandler
    public void onTick(EventPreTick event) {
        for (Object positionHandle : this.trackedBlockAges.keySet()) {
            Integer age = this.trackedBlockAges.get(positionHandle);
            if (age >= 200) {
                this.trackedBlockAges.remove(positionHandle);
                continue;
            }
            this.trackedBlockAges.put(positionHandle, age + 1);
        }
    }
}
