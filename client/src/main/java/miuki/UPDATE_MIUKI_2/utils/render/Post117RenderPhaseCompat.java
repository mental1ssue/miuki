package miuki.su.utils.render;

import miuki.su.wrapper.impl.EntityRenderer;
import miuki.su.wrapper.impl.ForgeVersion;
import miuki.su.wrapper.impl.Minecraft;
import miuki.su.wrapper.impl.FogType;

public class Post117RenderPhaseCompat {

    public static void applyRenderPhaseCompat() {
        if (ForgeVersion.MC_1_21_6.v()) {
            return;
        }
        EntityRenderer entityRenderer = Minecraft.m$src$Lgg_vape_wrapper_impl_EntityRenderer_$13begmf();
        entityRenderer.V().P(entityRenderer.getFogRenderer().getBuffer(FogType.noneOrSky()));
    }
}

