package com.aaaa0ggmc.legacyroom.client.render.entity;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.client.model.ModelAnimation;
import com.aaaa0ggmc.legacyroom.entity.EntityAnimation;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderAnimation extends RenderLiving<EntityAnimation> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(LegacyRoomMod.MODID, "textures/entities/animation.png");

    public RenderAnimation(RenderManager manager) {
        super(manager, new ModelAnimation(), 0.35f);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityAnimation entity) {
        return TEXTURE;
    }
}
