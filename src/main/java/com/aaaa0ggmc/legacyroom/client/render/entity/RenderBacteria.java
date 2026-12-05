package com.aaaa0ggmc.legacyroom.client.render.entity;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.client.model.ModelBacteria;
import com.aaaa0ggmc.legacyroom.entity.EntityBacteria;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderBacteria extends RenderLiving<EntityBacteria> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(LegacyRoomMod.MODID, "textures/entities/bacteria.png");

    public RenderBacteria(RenderManager manager) {
        super(manager, new ModelBacteria(), 0.35f);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityBacteria entity) {
        return TEXTURE;
    }
}
