package com.aaaa0ggmc.legacyroom.client.render.entity;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.client.model.ModelFaceling;
import com.aaaa0ggmc.legacyroom.entity.EntityFaceling;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderFaceling extends RenderLiving<EntityFaceling> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(LegacyRoomMod.MODID, "textures/entities/faceling.png");

    public RenderFaceling(RenderManager manager) {
        super(manager, new ModelFaceling(), 0.35f);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityFaceling entity) {
        return TEXTURE;
    }
}
