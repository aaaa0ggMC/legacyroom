package com.aaaa0ggmc.legacyroom.client.render.entity;

import com.aaaa0ggmc.legacyroom.LegacyRoomMod;
import com.aaaa0ggmc.legacyroom.client.model.ModelHound;
import com.aaaa0ggmc.legacyroom.entity.EntityHound;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;

public class RenderHound extends RenderLiving<EntityHound> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(LegacyRoomMod.MODID, "textures/entities/hound.png");

    public RenderHound(RenderManager manager) {
        super(manager, new ModelHound(), 0.45f);
    }

    @Override
    protected ResourceLocation getEntityTexture(EntityHound entity) {
        return TEXTURE;
    }
}
