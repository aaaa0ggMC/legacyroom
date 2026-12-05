package com.aaaa0ggmc.legacyroom.client.render.entity;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.client.model.ModelHydroWraith;
import com.aaaa0ggmc.legacyroom.entity.EntityHydroWraith;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderHydroWraith extends RenderLiving<EntityHydroWraith> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(LegacyRoomMod.MODID, "textures/entities/hydro_wraith.png");

    public RenderHydroWraith(RenderManager manager) {
        super(manager, new ModelHydroWraith(), 0.35f);
    }

    @Override
    public void doRender(EntityHydroWraith entity, double x, double y, double z, float entityYaw, float partialTicks) {
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 0.72f);
        super.doRender(entity, x, y, z, entityYaw, partialTicks);
        GlStateManager.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManager.disableBlend();
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityHydroWraith entity) {
        return TEXTURE;
    }
}
