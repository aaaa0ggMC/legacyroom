package com.aaaa0ggmc.legacyroom.client.render.entity;

import com.aaaa0ggmc.legacyroom.entity.EntityPoolSeat;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import javax.annotation.Nullable;

@SideOnly(Side.CLIENT)
public class RenderPoolSeat extends Render<EntityPoolSeat> {

    public RenderPoolSeat(RenderManager renderManager) {
        super(renderManager);
        this.shadowSize = 0.0F;
    }

    @Override
    public void doRender(EntityPoolSeat entity, double x, double y, double z, float entityYaw, float partialTicks) {
        // Invisible seat anchor — intentionally renders nothing
    }

    @Nullable
    @Override
    protected ResourceLocation getEntityTexture(EntityPoolSeat entity) {
        return null;
    }
}
