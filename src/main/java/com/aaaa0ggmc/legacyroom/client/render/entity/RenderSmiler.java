package com.aaaa0ggmc.legacyroom.client.render.entity;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.client.model.ModelSmiler;
import com.aaaa0ggmc.legacyroom.entity.EntitySmiler;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderSmiler extends RenderLiving<EntitySmiler> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(LegacyRoomMod.MODID, "textures/entities/smiler.png");

    public RenderSmiler(RenderManager manager) {
        super(manager, new ModelSmiler(), 0.4f);
        this.addLayer(new LayerSmilerGlow(this));
    }

    @Override
    protected ResourceLocation getEntityTexture(EntitySmiler entity) {
        return TEXTURE;
    }
}
