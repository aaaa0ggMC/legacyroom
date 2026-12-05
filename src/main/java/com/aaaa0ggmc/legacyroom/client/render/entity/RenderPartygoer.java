package com.aaaa0ggmc.legacyroom.client.render.entity;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.client.model.ModelPartygoer;
import com.aaaa0ggmc.legacyroom.entity.EntityPartygoer;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderPartygoer extends RenderLiving<EntityPartygoer> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(LegacyRoomMod.MODID, "textures/entities/partygoer.png");

    public RenderPartygoer(RenderManager manager) {
        super(manager, new ModelPartygoer(), 0.4f);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityPartygoer entity) {
        return TEXTURE;
    }
}
