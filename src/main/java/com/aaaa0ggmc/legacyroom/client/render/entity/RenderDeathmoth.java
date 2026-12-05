package com.aaaa0ggmc.legacyroom.client.render.entity;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.client.model.ModelDeathmoth;
import com.aaaa0ggmc.legacyroom.entity.EntityDeathmoth;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderDeathmoth extends RenderLiving<EntityDeathmoth> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(LegacyRoomMod.MODID, "textures/entities/deathmoth.png");

    public RenderDeathmoth(RenderManager manager) {
        super(manager, new ModelDeathmoth(), 0.5f);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityDeathmoth entity) {
        return TEXTURE;
    }
}
